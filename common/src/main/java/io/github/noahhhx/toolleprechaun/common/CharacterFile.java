package io.github.noahhhx.toolleprechaun.common;

import java.nio.file.Path;
import net.runelite.client.RuneLite;

/**
 * Where the Character Info plugin writes its JSON snapshot of the logged-in character.
 * The file is the plugin's public interface: other plugins and outside tools read it.
 */
public final class CharacterFile
{
	private CharacterFile()
	{
	}

	public static Path path()
	{
		return RuneLite.RUNELITE_DIR.toPath().resolve("tool-leprechaun").resolve("character.json");
	}
}
