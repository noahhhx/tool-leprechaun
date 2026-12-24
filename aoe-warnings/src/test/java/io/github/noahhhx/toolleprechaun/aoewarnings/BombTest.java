package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import net.runelite.api.GameObject;
import org.junit.jupiter.api.Test;

class BombTest
{
	@Test
	void colourFollowsClosestAxisDistance()
	{
		assertEquals(BombColours.LETHAL, BombColours.forDistance(0, 0));
		assertEquals(BombColours.DANGER, BombColours.forDistance(1, -1));
		assertEquals(BombColours.WARNING, BombColours.forDistance(-2, 1));
		assertEquals(BombColours.CAUTION, BombColours.forDistance(0, 3));
		assertEquals(BombColours.SAFE, BombColours.forDistance(4, 0));
	}

	@Test
	void severityPeaksAtTheCentre()
	{
		assertEquals(4, BombColours.severity(0, 0));
		assertEquals(3, BombColours.severity(1, -1));
		assertEquals(2, BombColours.severity(2, 0));
		assertEquals(1, BombColours.severity(-3, 3));
	}

	@Test
	void overlappingBombsHeatUp()
	{
		assertEquals(BombColours.SAFE, BombColours.forTotalSeverity(1));
		assertEquals(BombColours.CAUTION, BombColours.forTotalSeverity(2));
		assertEquals(BombColours.WARNING, BombColours.forTotalSeverity(3));
		assertEquals(BombColours.DANGER, BombColours.forTotalSeverity(4));
		assertEquals(BombColours.LETHAL, BombColours.forTotalSeverity(5));
		assertEquals(BombColours.LETHAL, BombColours.forTotalSeverity(9));
	}

	@Test
	void countdownRunsSmoothlyAndStopsAtZero()
	{
		CrystalBomb bomb = new CrystalBomb(mock(GameObject.class), 100);
		assertEquals(4.8, bomb.secondsLeft(100, 0), 1e-9);
		assertEquals(4.5, bomb.secondsLeft(100, 300), 1e-9);
		assertEquals(3.6, bomb.secondsLeft(101, 600), 1e-9);
		assertEquals(0, bomb.secondsLeft(120, 0), 1e-9);
	}
}
