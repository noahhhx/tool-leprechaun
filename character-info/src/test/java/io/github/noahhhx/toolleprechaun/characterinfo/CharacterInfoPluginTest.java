package io.github.noahhhx.toolleprechaun.characterinfo;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class CharacterInfoPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(CharacterInfoPlugin.class);
		RuneLite.main(args);
	}
}
