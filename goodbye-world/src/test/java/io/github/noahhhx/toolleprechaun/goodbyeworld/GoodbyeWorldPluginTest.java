package io.github.noahhhx.toolleprechaun.goodbyeworld;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class GoodbyeWorldPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(GoodbyeWorldPlugin.class);
		RuneLite.main(args);
	}
}
