package io.github.noahhhx.toolleprechaun.familiar;

import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.SessionStatus;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatusTracker
{
	private final Map<String, SessionStatus> previous = new HashMap<>();

	/** Returns sessions that moved from WORKING into a status that needs attention since the last call. */
	public List<AgentSession> update(List<AgentSession> sessions)
	{
		List<AgentSession> finished = new ArrayList<>();
		Map<String, SessionStatus> current = new HashMap<>();
		for (AgentSession session : sessions)
		{
			current.put(session.getId(), session.getStatus());
			if (previous.get(session.getId()) == SessionStatus.WORKING && session.getStatus().needsAttention())
			{
				finished.add(session);
			}
		}
		previous.clear();
		previous.putAll(current);
		return finished;
	}
}
