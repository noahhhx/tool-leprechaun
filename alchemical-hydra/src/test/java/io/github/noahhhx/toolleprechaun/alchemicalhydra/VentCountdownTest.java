package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.runelite.api.gameval.AnimationID;
import org.junit.jupiter.api.Test;

class VentCountdownTest
{
	private final VentCountdown countdown = new VentCountdown();

	@Test
	void isUnknownUntilStarted()
	{
		countdown.tick(VentCountdown.NO_VENTS);

		assertFalse(countdown.isKnown());
		assertEquals(VentCountdown.UNKNOWN, countdown.getTicks());
	}

	@Test
	void theFirstCountdownIsElevenAndRepeatsEveryEight()
	{
		countdown.startFirst();
		assertEquals(11, countdown.getTicks());

		for (int i = 0; i < 10; i++)
		{
			countdown.tick(VentCountdown.NO_VENTS);
		}
		assertEquals(1, countdown.getTicks());

		countdown.tick(VentCountdown.NO_VENTS);
		assertEquals(8, countdown.getTicks());
	}

	@Test
	void startingAgainDoesNotRestartAKnownCount()
	{
		countdown.startFirst();
		countdown.tick(VentCountdown.NO_VENTS);
		countdown.startFirst();

		assertEquals(10, countdown.getTicks());
	}

	@Test
	void ventsTurningOnSetTwoTicks()
	{
		countdown.tick(AnimationID.HYDRA_GEYSER_OFF);
		assertFalse(countdown.isKnown());

		countdown.tick(AnimationID.HYDRA_GEYSER);
		assertTrue(countdown.isKnown());
		assertEquals(2, countdown.getTicks());

		countdown.tick(AnimationID.HYDRA_GEYSER);
		assertEquals(1, countdown.getTicks());
	}

	@Test
	void ventsAlreadyOnWhenFirstSeenDoNotSetTheCount()
	{
		countdown.tick(AnimationID.HYDRA_GEYSER);

		assertFalse(countdown.isKnown());
	}

	@Test
	void resetForgetsTheCount()
	{
		countdown.startFirst();
		countdown.reset();

		assertFalse(countdown.isKnown());
	}
}
