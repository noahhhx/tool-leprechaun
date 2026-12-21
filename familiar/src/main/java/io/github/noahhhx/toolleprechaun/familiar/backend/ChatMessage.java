package io.github.noahhhx.toolleprechaun.familiar.backend;

import lombok.Value;

/** One visible turn of a conversation: what the user typed or what the agent replied. */
@Value
public class ChatMessage
{
	public enum Role
	{
		USER,
		AGENT
	}

	Role role;
	String text;
}
