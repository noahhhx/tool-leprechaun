package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;

class IdLoggerTest
{
	// Region 12611 is 49 * 256 + 67 -> x 3136..3199, y 4288..4351 (outside instances)
	private static final WorldPoint POINT = new WorldPoint(3140, 4290, 0);

	@Test
	void formatsAKnownProjectile()
	{
		assertEquals("projectile id=1644 known=true tick=42 region=12611 x=4 y=2 remaining=60 actor=false",
			IdLogger.format("projectile", 1644, true, 42, POINT, "remaining=60 actor=false"));
	}

	@Test
	void formatsAnUnknownGraphic()
	{
		assertEquals("graphic id=9999 known=false tick=7 region=12611 x=4 y=2 startIn=-3",
			IdLogger.format("graphic", 9999, false, 7, POINT, "startIn=-3"));
	}

	@Test
	void formatsWithoutDetail()
	{
		assertEquals("npc id=5 known=false tick=1 region=12611 x=4 y=2",
			IdLogger.format("npc", 5, false, 1, POINT, ""));
	}
}
