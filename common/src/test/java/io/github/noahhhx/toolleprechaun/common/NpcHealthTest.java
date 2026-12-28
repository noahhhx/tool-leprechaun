package io.github.noahhhx.toolleprechaun.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class NpcHealthTest
{
	@Test
	void invalidInputIsUnknown()
	{
		assertEquals(NpcHealth.UNKNOWN, NpcHealth.estimate(-1, 30, 100));
		assertEquals(NpcHealth.UNKNOWN, NpcHealth.estimate(10, 0, 100));
		assertEquals(NpcHealth.UNKNOWN, NpcHealth.estimate(10, 30, 0));
	}

	@Test
	void emptyBarIsZero()
	{
		assertEquals(0, NpcHealth.estimate(0, 30, 100));
	}

	@Test
	void fullBarIsMaxHp()
	{
		assertEquals(100, NpcHealth.estimate(30, 30, 100));
	}

	@Test
	void halfBarIsAboutHalf()
	{
		final int hp = NpcHealth.estimate(15, 30, 300);
		assertEquals(150, hp, 6);
	}

	@Test
	void singlePixelScaleIsHalfWay()
	{
		assertEquals(26, NpcHealth.estimate(1, 1, 50));
	}
}
