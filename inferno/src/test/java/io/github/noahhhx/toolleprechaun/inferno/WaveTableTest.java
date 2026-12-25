package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class WaveTableTest
{
	@Test
	void everyWaveFromOneToSixtyNineHasNamedMonsters()
	{
		for (int wave = 1; wave <= WaveTable.LAST_WAVE; wave++)
		{
			final int[] monsters = WaveTable.monsters(wave);
			assertNotNull(monsters, "wave " + wave);
			assertTrue(monsters.length > 0, "wave " + wave);
			for (int level : monsters)
			{
				assertNotNull(WaveTable.name(level, false), "wave " + wave + " level " + level);
				assertNotNull(WaveTable.name(level, true), "wave " + wave + " level " + level);
			}
		}
	}

	@Test
	void thereIsNoWaveOutsideTheInferno()
	{
		assertNull(WaveTable.monsters(0));
		assertNull(WaveTable.monsters(-1));
		assertNull(WaveTable.monsters(WaveTable.LAST_WAVE + 1));
	}

	@Test
	void theFirstWaveIsThreeNibblersAndABat()
	{
		assertArrayEquals(new int[]{32, 32, 32, 85}, WaveTable.monsters(1));
	}

	@Test
	void jadWavesAndZuk()
	{
		assertArrayEquals(new int[]{900}, WaveTable.monsters(67));
		assertArrayEquals(new int[]{900, 900, 900}, WaveTable.monsters(68));
		assertArrayEquals(new int[]{1400}, WaveTable.monsters(69));
	}

	@Test
	void namesCanBeSimpleOrComplex()
	{
		assertEquals("Bat", WaveTable.name(85, false));
		assertEquals("Jal-MejRah", WaveTable.name(85, true));
		assertEquals("TzKal-Zuk", WaveTable.name(1400, true));
	}
}
