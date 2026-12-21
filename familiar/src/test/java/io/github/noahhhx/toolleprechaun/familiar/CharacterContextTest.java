package io.github.noahhhx.toolleprechaun.familiar;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

class CharacterContextTest
{
	@Test
	void pointsAtTheFileAndExplainsCaveats()
	{
		String text = CharacterContext.instructions(Paths.get("/home/x/.runelite/tool-leprechaun/character.json"));
		assertTrue(text.contains("/home/x/.runelite/tool-leprechaun/character.json"));
		assertTrue(text.contains("bank.seenAt"));
		assertTrue(text.contains("updatedAt"));
		assertTrue(text.contains("loggedIn"));
		assertTrue(text.contains("xpToNextLevel"));
		assertTrue(text.contains("enable the Character Info plugin"));
	}
}
