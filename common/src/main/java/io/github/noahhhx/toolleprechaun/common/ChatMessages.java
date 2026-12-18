package io.github.noahhhx.toolleprechaun.common;

import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;

public final class ChatMessages
{
	private ChatMessages()
	{
	}

	public static void game(Client client, String message)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", message, null);
	}
}
