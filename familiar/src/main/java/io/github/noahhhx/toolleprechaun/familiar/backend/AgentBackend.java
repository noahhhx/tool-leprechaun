package io.github.noahhhx.toolleprechaun.familiar.backend;

import java.util.List;

/** All methods block; call them off the EDT. */
public interface AgentBackend
{
	AgentSession start(SessionRequest request) throws BackendException;

	List<AgentSession> list() throws BackendException;

	void send(String id, String message) throws BackendException;

	String read(String id, int lines) throws BackendException;

	void reveal(String id) throws BackendException;

	void stop(String id) throws BackendException;
}
