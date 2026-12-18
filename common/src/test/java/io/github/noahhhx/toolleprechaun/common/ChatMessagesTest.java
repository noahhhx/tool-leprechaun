package io.github.noahhhx.toolleprechaun.common;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import org.junit.jupiter.api.Test;

class ChatMessagesTest
{
	@Test
	void gamePostsAGameMessage()
	{
		Client client = mock(Client.class);

		ChatMessages.game(client, "Hello");

		verify(client).addChatMessage(ChatMessageType.GAMEMESSAGE, "", "Hello", null);
	}
}
