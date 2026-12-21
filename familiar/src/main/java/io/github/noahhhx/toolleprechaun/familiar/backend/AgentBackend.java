package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.util.List;

/** All methods block; call them off the EDT. */
public interface AgentBackend
{
	AgentSession start(SessionRequest request) throws BackendException;

	List<AgentSession> list() throws BackendException;

	void send(String id, String message) throws BackendException;

	/** The conversation so far, oldest first; empty until the agent has recorded anything. */
	List<ChatMessage> transcript(String id) throws BackendException;

	void reveal(String id) throws BackendException;

	void stop(String id) throws BackendException;
}
