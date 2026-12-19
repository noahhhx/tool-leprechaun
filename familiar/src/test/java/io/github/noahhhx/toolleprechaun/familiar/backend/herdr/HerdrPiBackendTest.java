package io.github.noahhhx.toolleprechaun.familiar.backend.herdr;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendContext;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandResult;
import io.github.noahhhx.toolleprechaun.familiar.backend.CommandRunner;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionRequest;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class HerdrPiBackendTest
{
	private static final String RUN_OK = "{\"address\":\"t8y\",\"name\":\"x\",\"cwd\":\"/w\",\"state\":\"live\"}";

	private static class FakeRunner implements CommandRunner
	{
		final List<List<String>> calls = new ArrayList<>();
		final Function<List<String>, CommandResult> handler;

		FakeRunner(Function<List<String>, CommandResult> handler)
		{
			this.handler = handler;
		}

		@Override
		public CommandResult run(List<String> argv) throws IOException
		{
			calls.add(argv);
			return handler.apply(argv);
		}
	}

	private static CommandResult ok(String stdout)
	{
		return new CommandResult(0, stdout, "");
	}

	private static HerdrPiBackend backend(FakeRunner runner)
	{
		return new HerdrPiBackend(new BackendContext("hc", "herdr-app", "familiar", "pi", "--foo bar",
			new Gson(), runner));
	}

	private static SessionRequest request()
	{
		return new SessionRequest("fix the login bug", null, Paths.get("/w"));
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
