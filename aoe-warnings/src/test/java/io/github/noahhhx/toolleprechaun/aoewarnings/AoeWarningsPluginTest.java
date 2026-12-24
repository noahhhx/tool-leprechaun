package io.github.noahhhx.toolleprechaun.aoewarnings;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class AoeWarningsPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(AoeWarningsPlugin.class);
		RuneLite.main(args);
	}
}
