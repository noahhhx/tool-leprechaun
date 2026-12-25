package io.github.noahhhx.toolleprechaun.inferno;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class InfernoPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(InfernoPlugin.class);
		RuneLite.main(args);
	}
}
