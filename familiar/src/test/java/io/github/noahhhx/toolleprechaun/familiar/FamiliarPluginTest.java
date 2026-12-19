package io.github.noahhhx.toolleprechaun.familiar;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class FamiliarPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(FamiliarPlugin.class);
		RuneLite.main(args);
	}
}
