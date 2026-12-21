package io.github.noahhhx.toolleprechaun.familiar.backend.herdr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import io.github.noahhhx.toolleprechaun.familiar.FamiliarConfig;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendContext;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandResult;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandRunner;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionRequest;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import io.github.noahhhx.toolleprechaun.familiar.backend.ChatMessage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HerdrPiBackendTest
{
	private static final String RUN_OK = "{\"address\":\"t8y\",\"name\":\"x\",\"cwd\":\"/w\",\"state\":\"live\"}";

	private static class FakeRunner implements CommandRunner
	{
		final List<List<String>> calls = new ArrayList<>();
		final List<Long> timeouts = new ArrayList<>();
		final Function<List<String>, CommandResult> handler;

		FakeRunner(Function<List<String>, CommandResult> handler)
		{
			this.handler = handler;
		}

		@Override
		public CommandResult run(List<String> argv, long timeoutSeconds) throws IOException
		{
			calls.add(argv);
			timeouts.add(timeoutSeconds);
			return handler.apply(argv);
		}
	}

	private static CommandResult ok(String stdout)
	{
		return new CommandResult(0, stdout, "");
	}

	private static HerdrPiBackend backend(FakeRunner runner)
	{
		return backend(runner, Paths.get("/nonexistent"));
	}

	private static HerdrPiBackend backend(FakeRunner runner, Path sessions)
	{
		FamiliarConfig config = new FamiliarConfig()
		{
			@Override
			public String agentArgs()
			{
				return "--foo bar";
			}

			@Override
			public String piSessionsDir()
			{
				return sessions.toString();
			}
		};
		return new HerdrPiBackend(new BackendContext(config, new Gson(), runner));
	}

	private static SessionRequest request()
	{
		return new SessionRequest("fix the login bug", null, Paths.get("/w"), null);
	}

	@Test
	void listParsesStatuses() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> ok("{\"terminals\":["
			+ "{\"address\":\"t1\",\"name\":\"a\",\"cwd\":\"/w\",\"status\":\"working\",\"state\":\"live\"},"
			+ "{\"address\":\"t2\",\"name\":\"b\",\"cwd\":\"/w\",\"state\":\"live\"},"
			+ "{\"address\":\"t3\",\"name\":\"c\",\"cwd\":\"/w\",\"status\":\"done\"}]}"));
		List<AgentSession> sessions = backend(runner).list();
		assertEquals(3, sessions.size());
		assertEquals(SessionStatus.WORKING, sessions.get(0).getStatus());
		assertEquals(SessionStatus.UNKNOWN, sessions.get(1).getStatus());
		assertEquals(SessionStatus.DONE, sessions.get(2).getStatus());
		assertEquals("t3", sessions.get(2).getId());
		assertTrue(runner.calls.get(0).contains("familiar.session=1"));
		assertTrue(runner.calls.get(0).contains("--all"));
	}

	@Test
	void finishedTerminalsAreExited() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> ok("{\"terminals\":["
			+ "{\"address\":\"t1\",\"name\":\"a\",\"status\":\"done\",\"state\":\"finished\"}]}"));
		AgentSession session = backend(runner).list().get(0);
		assertEquals(SessionStatus.EXITED, session.getStatus());
		assertTrue(session.getStatus().needsAttention());
	}

	@Test
	void stopIgnoresKillFailureOfFinishedTerminalAndRemoves() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.contains("kill"))
			{
				return new CommandResult(1, "", "not running");
			}
			if (argv.contains("ls"))
			{
				return ok("{\"terminals\":[{\"address\":\"t1\",\"state\":\"finished\"}]}");
			}
			return ok("{}");
		});
		backend(runner).stop("t1");
		assertEquals(List.of("hc", "rm", "t1"), runner.calls.get(runner.calls.size() - 1));
	}

	@Test
	void stopFailsWhenLiveKillFails()
	{
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.contains("kill"))
			{
				return new CommandResult(1, "", "boom");
			}
			return ok("{\"terminals\":[{\"address\":\"t1\",\"state\":\"live\"}]}");
		});
		assertThrows(BackendException.class, () -> backend(runner).stop("t1"));
		assertFalse(runner.calls.stream().anyMatch(c -> c.contains("rm")));
	}

	@Test
	void stopIgnoresRmNotFound() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> argv.contains("rm")
			? new CommandResult(1, "{\"error\":{\"kind\":\"not_found\",\"message\":\"gone\"}}", "")
			: ok("{}"));
		backend(runner).stop("t1");
	}

	@Test
	void promptStartingWithAtGetsLeadingSpace() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> argv.get(0).equals("herdr-app")
			? new CommandResult(1, "", "") : ok(RUN_OK));
		backend(runner).start(new SessionRequest("@notes.md summarise", null, Paths.get("/w"), null));
		List<String> run = runner.calls.get(runner.calls.size() - 1);
		assertEquals(" @notes.md summarise", run.get(run.size() - 1));
	}

	@Test
	void instructionsBecomeAppendSystemPromptBeforeTheSeparator() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> argv.get(0).equals("herdr-app")
			? new CommandResult(1, "", "") : ok(RUN_OK));
		backend(runner).start(new SessionRequest("hi", null, Paths.get("/w"), "be nice"));
		List<String> run = runner.calls.get(runner.calls.size() - 1);
		int flag = run.indexOf("--append-system-prompt");
		assertEquals("be nice", run.get(flag + 1));
		assertTrue(flag < run.lastIndexOf("--"));
		assertEquals("hi", run.get(run.size() - 1));
	}

	@Test
	void noAppendSystemPromptWithoutInstructions() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> argv.get(0).equals("herdr-app")
			? new CommandResult(1, "", "") : ok(RUN_OK));
		backend(runner).start(request());
		assertFalse(runner.calls.get(runner.calls.size() - 1).contains("--append-system-prompt"));
	}

	@Test
	void transcriptReadsThePiSessionNamedByTheTerminalLabel(@TempDir Path sessions) throws Exception
	{
		Path dir = Files.createDirectory(sessions.resolve("--w--"));
		Files.write(dir.resolve("2026-01-01T00-00-00-000Z_abc-123.jsonl"), List.of(
			"{\"type\":\"session\",\"id\":\"abc-123\"}",
			"{\"type\":\"message\",\"id\":\"m1\",\"parentId\":null,\"message\":{\"role\":\"user\",\"content\":[{\"type\":\"text\",\"text\":\"hi\"}]}}",
			"{\"type\":\"message\",\"id\":\"m2\",\"parentId\":\"m1\",\"message\":{\"role\":\"assistant\",\"content\":[{\"type\":\"text\",\"text\":\"hello\"}]}}"));
		FakeRunner runner = new FakeRunner(argv -> ok("{\"address\":\"t1\",\"labels\":{\"familiar.pi-session\":\"abc-123\"}}"));
		List<ChatMessage> messages = backend(runner, sessions).transcript("t1");
		assertEquals(List.of(new ChatMessage(ChatMessage.Role.USER, "hi"), new ChatMessage(ChatMessage.Role.AGENT, "hello")), messages);
		assertEquals(List.of("hc", "get", "--json", "t1"), runner.calls.get(0));
	}

	@Test
	void transcriptIsEmptyForTerminalsWithoutAPiSession() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> ok("{\"address\":\"t1\",\"labels\":{}}"));
		assertTrue(backend(runner).transcript("t1").isEmpty());
	}

	@Test
	void sendUsesLongTimeout() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> ok("{}"));
		backend(runner).send("t1", "hi");
		assertEquals(75L, runner.timeouts.get(0));
	}

	@Test
	void failedRunClosesNewPlaceholderTab()
	{
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.contains("space.new"))
			{
				return ok("{\"space\":\"sp9\",\"tab\":\"tb9\"}");
			}
			if (argv.get(0).equals("herdr-app") && argv.contains("ls"))
			{
				return ok("{\"spaces\":[]}");
			}
			if (argv.get(0).equals("hc"))
			{
				return new CommandResult(2, "", "bad");
			}
			return ok("{}");
		});
		assertThrows(BackendException.class, () -> backend(runner).start(request()));
		assertEquals(List.of("herdr-app", "do", "tab.close", "--id", "tb9", "--confirmed", "true"),
			runner.calls.get(runner.calls.size() - 1));
	}

	@Test
	void startRunsHcWithLabelsAndPromptLast() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.get(0).equals("herdr-app"))
			{
				return ok("{\"spaces\":[{\"id\":\"sp1\",\"name\":\"familiar\",\"tabs\":[]}]}");
			}
			return ok(RUN_OK);
		});
		AgentSession session = backend(runner).start(request());
		assertEquals("t8y", session.getId());
		List<String> run = runner.calls.get(runner.calls.size() - 1);
		assertEquals("hc", run.get(0));
		assertEquals("run", run.get(1));
		assertTrue(run.contains("--no-parent"));
		assertTrue(run.contains("--outlive-parent"));
		assertTrue(run.contains("familiar.session=1"));
		assertTrue(run.contains("herdr.space=sp1"));
		assertTrue(run.containsAll(List.of("pi", "--foo", "bar")));
		String piSession = run.get(run.indexOf("--session-id") + 1);
		assertTrue(run.contains("familiar.pi-session=" + piSession));
		assertEquals("--", run.get(run.size() - 2));
		assertEquals("fix the login bug", run.get(run.size() - 1));
	}

	@Test
	void sendPassesFlagLikeRepliesAsText() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv -> ok("{}"));
		backend(runner).send("t1", "-v please");
		List<String> send = runner.calls.get(0);
		assertEquals(List.of("--", "-v please"), send.subList(send.size() - 2, send.size()));
	}

	@Test
	void newSpaceClosesPlaceholderOnlyAfterAdoption() throws Exception
	{
		int[] lsAfterRun = {0};
		boolean[] ran = {false};
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.get(0).equals("hc"))
			{
				ran[0] = true;
				return ok(RUN_OK);
			}
			if (argv.contains("space.new"))
			{
				return ok("{\"space\":\"sp9\",\"tab\":\"tb9\",\"terminal\":\"t1\"}");
			}
			if (argv.contains("ls") && ran[0] && ++lsAfterRun[0] >= 2)
			{
				return ok("{\"spaces\":[{\"id\":\"sp9\",\"tabs\":[{\"terminals\":[{\"terminal\": \"t8y\"}]}]}]}");
			}
			return ok("{\"spaces\":[]}");
		});
		backend(runner).start(request());
		List<String> last = runner.calls.get(runner.calls.size() - 1);
		assertEquals(List.of("herdr-app", "do", "tab.close", "--id", "tb9", "--confirmed", "true"), last);
		assertEquals(2, lsAfterRun[0]);
		assertTrue(runner.calls.stream().anyMatch(c -> c.contains("herdr.space=sp9")));
	}

	@Test
	void startSucceedsWhenHerdrAppFails() throws Exception
	{
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.get(0).equals("herdr-app"))
			{
				return new CommandResult(1, "", "window not running");
			}
			return ok(RUN_OK);
		});
		AgentSession session = backend(runner).start(request());
		assertEquals("t8y", session.getId());
		List<String> run = runner.calls.get(runner.calls.size() - 1);
		assertFalse(run.stream().anyMatch(a -> a.startsWith("herdr.space=")));
	}

	@Test
	void startSurfacesHcError()
	{
		FakeRunner runner = new FakeRunner(argv ->
		{
			if (argv.get(0).equals("herdr-app"))
			{
				return new CommandResult(1, "", "");
			}
			return new CommandResult(2, "{\"error\":{\"kind\":\"not_found\",\"message\":\"no such cwd\"}}", "");
		});
		BackendException e = assertThrows(BackendException.class, () -> backend(runner).start(request()));
		assertEquals("no such cwd", e.getMessage());
	}

	@Test
	void derivedNamesAreValid()
	{
		String pattern = "[a-z0-9_-]{1,32}";
		assertTrue(HerdrPiBackend.deriveName(null, "Fix the LOGIN Bug!", "ab12").matches(pattern));
		assertTrue(HerdrPiBackend.deriveName("My Cool Name", "x", "ab12").matches(pattern));
		assertTrue(HerdrPiBackend.deriveName(null, "!!!", "ab12").matches(pattern));
		String longName = HerdrPiBackend.deriveName(null, "supercalifragilisticexpialidocious antidisestablishmentarianism", "ab12");
		assertTrue(longName.matches(pattern));
		assertTrue(longName.endsWith("-ab12"));
		assertEquals("fix-the-login-bug-ab12", HerdrPiBackend.deriveName(null, "Fix the LOGIN Bug!", "ab12"));
	}
}
