package io.github.noahhhx.toolleprechaun.helloworld;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class HelloWorldPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(HelloWorldPlugin.class);
		RuneLite.main(args);
	}
}
