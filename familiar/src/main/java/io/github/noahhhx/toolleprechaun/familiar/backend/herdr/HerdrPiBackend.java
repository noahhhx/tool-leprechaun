package io.github.noahhhx.toolleprechaun.familiar.backend.herdr;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentBackend;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendContext;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandResult;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionRequest;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class HerdrPiBackend implements AgentBackend
{
	static final String SESSION_LABEL = "familiar.session=1";
	private static final int MAX_NAME = 32;
	private static final int SLUG_WORDS = 4;
	private static final int ADOPT_POLLS = 50;
	private static final long ADOPT_POLL_MS = 100;

	private final BackendContext context;

	public HerdrPiBackend(BackendContext context)
	{
		this.context = context;
	}

	@Override
	public AgentSession start(SessionRequest request) throws BackendException
	{
		String name = deriveName(request.getName(), request.getPrompt(), randomSuffix());
		String cwd = request.getCwd().toString();
		Space space = ensureSpace(cwd);

		List<String> argv = new ArrayList<>(Arrays.asList(context.getHcPath(), "run", "--json", "--bg",
			"--no-parent", "--outlive-parent", "--name", name, "--cwd", cwd, "--label", SESSION_LABEL));
		if (space != null)
		{
			argv.add("--label");
			argv.add("herdr.space=" + space.id);
		}
		argv.add("--");
		argv.add(context.getAgentCommand());
		argv.addAll(splitArgs(context.getAgentArgs()));
		argv.add("--name");
		argv.add(name);
		argv.add("--");
		argv.add(request.getPrompt());

		JsonObject out = parseObject(runChecked(argv));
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
		JsonObject root = parseObject(runChecked(Arrays.asList(context.getHcPath(), "ls", "--json",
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
			sessions.add(new AgentSession(address, string(t, "name"), string(t, "cwd"),
				SessionStatus.parse(string(t, "status"))));
		}
		return sessions;
	}

	@Override
	public void send(String id, String message) throws BackendException
	{
		runChecked(Arrays.asList(context.getHcPath(), "send", "--json", id, "--", message));
	}

	@Override
	public String read(String id, int lines) throws BackendException
	{
		return runChecked(Arrays.asList(context.getHcPath(), "read", id, "--lines", Integer.toString(lines)));
	}

	@Override
	public void reveal(String id) throws BackendException
	{
		runChecked(Arrays.asList(context.getHerdrAppPath(), "do", "agent.focus", "--terminal", id));
	}

	@Override
	public void stop(String id) throws BackendException
	{
		runChecked(Arrays.asList(context.getHcPath(), "kill", id));
		CommandResult rm = exec(Arrays.asList(context.getHcPath(), "rm", id));
		if (rm.getExitCode() != 0 && !rm.getStdout().contains("not_found") && !rm.getStderr().contains("not_found"))
		{
			throw new BackendException(failureMessage(rm));
		}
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
		String spaceName = context.getHerdrSpace();
		try
		{
			CommandResult ls = exec(Arrays.asList(context.getHerdrAppPath(), "ls"));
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
			CommandResult created = exec(Arrays.asList(context.getHerdrAppPath(), "do", "space.new",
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
				CommandResult ls = exec(Arrays.asList(context.getHerdrAppPath(), "ls"));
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
			CommandResult r = exec(Arrays.asList(context.getHerdrAppPath(), "do", "tab.close",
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
		try
		{
			return context.getRunner().run(argv);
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
