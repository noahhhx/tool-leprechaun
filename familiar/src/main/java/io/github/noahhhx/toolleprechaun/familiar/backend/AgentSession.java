package io.github.noahhhx.toolleprechaun.familiar.backend;

import lombok.Value;

@Value
public class AgentSession
{
	String id;
	String name;
	String cwd;
	SessionStatus status;
}
