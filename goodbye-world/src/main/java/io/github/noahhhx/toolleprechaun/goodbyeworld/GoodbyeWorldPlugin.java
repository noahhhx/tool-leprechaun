package io.github.noahhhx.toolleprechaun.goodbyeworld;

import io.github.noahhhx.toolleprechaun.common.ChatMessages;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(name = "Goodbye World")
public class GoodbyeWorldPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Override
	protected void shutDown()
	{
		clientThread.invokeLater(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				ChatMessages.game(client, "Goodbye, world!");
			}
		});
	}
}
