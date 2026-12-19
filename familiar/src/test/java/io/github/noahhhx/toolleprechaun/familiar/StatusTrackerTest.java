package io.github.noahhhx.toolleprechaun.familiar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class StatusTrackerTest
{
	private static List<AgentSession> with(SessionStatus status)
	{
		return Collections.singletonList(new AgentSession("t1", "job", "/tmp", status));
	}

	@Test
	void reportsWorkingToDoneOnce()
	{
		StatusTracker tracker = new StatusTracker();
		assertTrue(tracker.update(with(SessionStatus.WORKING)).isEmpty());
		assertEquals(1, tracker.update(with(SessionStatus.DONE)).size());
		assertTrue(tracker.update(with(SessionStatus.DONE)).isEmpty());
	}

	@Test
	void ignoresFirstSighting()
	{
		assertTrue(new StatusTracker().update(with(SessionStatus.DONE)).isEmpty());
	}
}
