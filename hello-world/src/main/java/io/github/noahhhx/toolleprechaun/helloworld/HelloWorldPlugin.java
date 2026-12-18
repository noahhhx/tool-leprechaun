package io.github.noahhhx.toolleprechaun.helloworld;

import io.github.noahhhx.toolleprechaun.common.ChatMessages;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(name = "Hello World")
public class HelloWorldPlugin extends Plugin
{
	@Inject
	private Client client;

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			ChatMessages.game(client, "Hello, world!");
		}
	}
}
