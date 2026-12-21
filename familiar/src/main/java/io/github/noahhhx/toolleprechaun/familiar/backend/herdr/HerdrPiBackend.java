package io.github.noahhhx.toolleprechaun.familiar.backend.herdr;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentBackend;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendContext;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.ChatMessage;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandResult;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandRunner;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionRequest;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import io.github.noahhhx.toolleprechaun.familiar.PathUtil;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Stream;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HerdrPiBackend implements AgentBackend
{
	static final String SESSION_LABEL = "familiar.session=1";
	static final String PI_SESSION_LABEL = "familiar.pi-session";
	private static final int MAX_NAME = 32;
	private static final int SLUG_WORDS = 4;
	private static final int ADOPT_POLLS = 50;
	private static final long ADOPT_POLL_MS = 100;
	private static final long SEND_TIMEOUT_SECONDS = 75;

	private final BackendContext context;
	private final Map<String, Path> transcripts = new ConcurrentHashMap<>();

	public HerdrPiBackend(BackendContext context)
	{
		this.context = context;
	}

	@Override
	public AgentSession start(SessionRequest request) throws BackendException
	{
		String name = deriveName(request.getName(), request.getPrompt(), randomSuffix());
		String cwd = request.getCwd().toString();
		String piSession = UUID.randomUUID().toString();
		Space space = ensureSpace(cwd);

		List<String> argv = new ArrayList<>(Arrays.asList(context.getConfig().hcPath(), "run", "--json", "--bg",
			"--no-parent", "--outlive-parent", "--name", name, "--cwd", cwd, "--label", SESSION_LABEL,
			"--label", PI_SESSION_LABEL + "=" + piSession));
		if (space != null)
		{
			argv.add("--label");
			argv.add("herdr.space=" + space.id);
		}
		argv.add("--");
		argv.add(context.getConfig().agentCommand());
		argv.addAll(splitArgs(context.getConfig().agentArgs()));
		argv.add("--name");
		argv.add(name);
		argv.add("--session-id");
		argv.add(piSession);
		if (request.getInstructions() != null)
		{
			argv.add("--append-system-prompt");
			argv.add(request.getInstructions());
		}
		argv.add("--");
		argv.add(request.getPrompt().startsWith("@") ? " " + request.getPrompt() : request.getPrompt());

		JsonObject out;
		try
		{
			out = parseObject(runChecked(argv));
		}
		catch (BackendException e)
		{
			if (space != null && space.placeholderTab != null)
			{
				closeTab(space.placeholderTab);
			}
			throw e;
		}
		String address = string(out, "address");
		// Closing the placeholder before Herdr adopts the terminal empties the space and drops its name.
		if (space != null && space.placeholderTab != null && awaitAdoption(address))
		{
			closeTab(space.placeholderTab);
		}
		return new AgentSession(address, name, cwd, SessionStatus.STARTING);
	}

	@Override
	public List<AgentSession> list() throws BackendException
	{
		JsonObject root = parseObject(runChecked(Arrays.asList(context.getConfig().hcPath(), "ls", "--json", "--all",
			"--label", SESSION_LABEL)));
		List<AgentSession> sessions = new ArrayList<>();
		JsonElement terminals = root.get("terminals");
		if (terminals == null || !terminals.isJsonArray())
		{
			return sessions;
		}
		for (JsonElement element : terminals.getAsJsonArray())
		{
			if (!element.isJsonObject())
			{
				continue;
			}
			JsonObject t = element.getAsJsonObject();
			String address = string(t, "address");
			if (address == null)
			{
				continue;
			}
			SessionStatus status = "finished".equals(string(t, "state"))
				? SessionStatus.EXITED : SessionStatus.parse(string(t, "status"));
			sessions.add(new AgentSession(address, string(t, "name"), string(t, "cwd"), status));
		}
		return sessions;
	}

	@Override
	public void send(String id, String message) throws BackendException
	{
		CommandResult result = exec(Arrays.asList(context.getConfig().hcPath(), "send", "--json", id, "--", message), SEND_TIMEOUT_SECONDS);
		if (result.getExitCode() != 0)
		{
			throw new BackendException(failureMessage(result));
		}
	}

	@Override
	public List<ChatMessage> transcript(String id) throws BackendException
	{
		Path file = transcripts.get(id);
		if (file == null)
		{
			file = findTranscript(id);
			if (file == null)
			{
				return new ArrayList<>();
			}
			transcripts.put(id, file);
		}
		try
		{
			return PiTranscript.parse(Files.readAllLines(file, StandardCharsets.UTF_8), context.getGson());
		}
		catch (IOException e)
		{
			transcripts.remove(id);
			throw new BackendException("Could not read transcript: " + e.getMessage(), e);
		}
	}

	/** pi names each session file {@code <timestamp>_<id>.jsonl} inside a folder per working directory. */
	private Path findTranscript(String id) throws BackendException
	{
		JsonElement labels = parseObject(runChecked(Arrays.asList(context.getConfig().hcPath(), "get", "--json", id)))
			.get("labels");
		String piSession = labels != null && labels.isJsonObject() ? string(labels.getAsJsonObject(), PI_SESSION_LABEL) : null;
		if (piSession == null)
		{
			return null;
		}
		String suffix = "_" + piSession + ".jsonl";
		Path root = Paths.get(PathUtil.expandHome(context.getConfig().piSessionsDir()));
		try (Stream<Path> files = Files.find(root, 2, (p, a) -> p.getFileName().toString().endsWith(suffix)))
		{
			return files.findFirst().orElse(null);
		}
		catch (IOException | UncheckedIOException e)
		{
			return null;
		}
	}

	@Override
	public void reveal(String id) throws BackendException
	{
		runChecked(Arrays.asList(context.getConfig().herdrAppPath(), "do", "agent.focus", "--terminal", id));
	}

	@Override
	public void stop(String id) throws BackendException
	{
		transcripts.remove(id);
		CommandResult kill = exec(Arrays.asList(context.getConfig().hcPath(), "kill", id));
		if (kill.getExitCode() != 0 && !isFinished(id))
		{
			throw new BackendException(failureMessage(kill));
		}
		CommandResult rm = exec(Arrays.asList(context.getConfig().hcPath(), "rm", id));
		if (rm.getExitCode() != 0 && !rm.getStdout().contains("not_found") && !rm.getStderr().contains("not_found"))
		{
			throw new BackendException(failureMessage(rm));
		}
	}

	private boolean isFinished(String id) throws BackendException
	{
		for (AgentSession session : list())
		{
			if (session.getId().equals(id))
			{
				return session.getStatus() == SessionStatus.EXITED;
			}
		}
		return false;
	}

	static String deriveName(String requested, String prompt, String suffix)
	{
		String base = slug(requested == null || requested.trim().isEmpty() ? firstWords(prompt) : requested);
		if (base.isEmpty())
		{
			base = "session";
		}
		int room = MAX_NAME - suffix.length() - 1;
		if (base.length() > room)
		{
			base = base.substring(0, room);
		}
		return base + "-" + suffix;
	}

	private static String firstWords(String prompt)
	{
		String[] words = prompt.trim().split("\\s+");
		return String.join("-", Arrays.copyOf(words, Math.min(words.length, SLUG_WORDS)));
	}

	private static String slug(String text)
	{
		String s = text.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]+", "-").replaceAll("-{2,}", "-");
		return s.replaceAll("^-+|-+$", "");
	}

	private static String randomSuffix()
	{
		return String.format("%04x", ThreadLocalRandom.current().nextInt(0x10000));
	}

	private static List<String> splitArgs(String args)
	{
		if (args == null || args.trim().isEmpty())
		{
			return new ArrayList<>();
		}
		return new ArrayList<>(Arrays.asList(args.trim().split("\\s+")));
	}

	private Space ensureSpace(String cwd)
	{
		String spaceName = context.getConfig().herdrSpace();
		try
		{
			CommandResult ls = exec(Arrays.asList(context.getConfig().herdrAppPath(), "ls"));
			if (ls.getExitCode() != 0)
			{
				log.debug("herdr-app ls failed: {}", ls.getStderr());
				return null;
			}
			JsonElement spaces = parseObject(ls.getStdout()).get("spaces");
			if (spaces != null && spaces.isJsonArray())
			{
				for (JsonElement s : spaces.getAsJsonArray())
				{
					if (s.isJsonObject() && spaceName.equals(string(s.getAsJsonObject(), "name")))
					{
						return new Space(string(s.getAsJsonObject(), "id"), null);
					}
				}
			}
			CommandResult created = exec(Arrays.asList(context.getConfig().herdrAppPath(), "do", "space.new",
				"--name", spaceName, "--folder", cwd, "--focus", "false"));
			if (created.getExitCode() != 0)
			{
				log.debug("herdr-app space.new failed: {}", created.getStderr());
				return null;
			}
			JsonObject o = parseObject(created.getStdout());
			String id = string(o, "space");
			return id == null ? null : new Space(id, string(o, "tab"));
		}
		catch (BackendException e)
		{
			log.debug("Herdr space unavailable: {}", e.getMessage());
			return null;
		}
	}

	private boolean awaitAdoption(String address)
	{
		String needle = "\"terminal\":\"" + address + "\"";
		try
		{
			for (int i = 0; i < ADOPT_POLLS; i++)
			{
				CommandResult ls = exec(Arrays.asList(context.getConfig().herdrAppPath(), "ls"));
				if (ls.getExitCode() == 0 && ls.getStdout().replaceAll("\\s", "").contains(needle))
				{
					return true;
				}
				Thread.sleep(ADOPT_POLL_MS);
			}
		}
		catch (BackendException e)
		{
			log.debug("Could not confirm Herdr adopted {}: {}", address, e.getMessage());
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
		}
		return false;
	}

	private void closeTab(String tab)
	{
		try
		{
			CommandResult r = exec(Arrays.asList(context.getConfig().herdrAppPath(), "do", "tab.close",
				"--id", tab, "--confirmed", "true"));
			if (r.getExitCode() != 0)
			{
				log.debug("herdr-app tab.close failed: {}", r.getStderr());
			}
		}
		catch (BackendException e)
		{
			log.debug("Could not close placeholder tab: {}", e.getMessage());
		}
	}

	private CommandResult exec(List<String> argv) throws BackendException
	{
		return exec(argv, CommandRunner.DEFAULT_TIMEOUT_SECONDS);
	}

	private CommandResult exec(List<String> argv, long timeoutSeconds) throws BackendException
	{
		try
		{
			return context.getRunner().run(argv, timeoutSeconds);
		}
		catch (IOException e)
		{
			throw new BackendException("Could not run " + argv.get(0) + ": " + e.getMessage(), e);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new BackendException("Interrupted running " + argv.get(0), e);
		}
	}

	private String runChecked(List<String> argv) throws BackendException
	{
		CommandResult result = exec(argv);
		if (result.getExitCode() != 0)
		{
			throw new BackendException(failureMessage(result));
		}
		return result.getStdout();
	}

	private String failureMessage(CommandResult result)
	{
		for (String text : new String[]{result.getStdout(), result.getStderr()})
		{
			try
			{
				JsonObject error = parseObject(text).getAsJsonObject("error");
				String message = error == null ? null : string(error, "message");
				if (message != null)
				{
					return message;
				}
			}
			catch (BackendException | ClassCastException ignored)
			{
				// not JSON, fall through to raw text
			}
		}
		String raw = result.getStderr().trim().isEmpty() ? result.getStdout().trim() : result.getStderr().trim();
		return raw.isEmpty() ? "Command failed with exit code " + result.getExitCode() : raw;
	}

	private JsonObject parseObject(String json) throws BackendException
	{
		try
		{
			JsonObject o = context.getGson().fromJson(json, JsonObject.class);
			if (o == null)
			{
				throw new BackendException("Empty response from backend");
			}
			return o;
		}
		catch (JsonSyntaxException e)
		{
			throw new BackendException("Unexpected backend output: " + e.getMessage(), e);
		}
	}

	private static String string(JsonObject o, String key)
	{
		JsonElement e = o.get(key);
		return e == null || !e.isJsonPrimitive() ? null : e.getAsString();
	}

	private static final class Space
	{
		private final String id;
		private final String placeholderTab;

		private Space(String id, String placeholderTab)
		{
			this.id = id;
			this.placeholderTab = placeholderTab;
		}
	}
}
