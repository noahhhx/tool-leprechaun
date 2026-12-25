package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class ZukShieldTest
{
	private static final int LEFT = 10;
	private static final int RIGHT = 20;

	private static void stay(ZukShield shield, int x, int ticks)
	{
		for (int i = 0; i < ticks; i++)
		{
			shield.update(x);
		}
	}

	/** One tile a tick, from just past {@code from} to {@code to}. */
	private static void walk(ZukShield shield, int from, int to)
	{
		final int step = Integer.signum(to - from);
		for (int x = from + step; x != to + step; x += step)
		{
			shield.update(x);
		}
	}

	/** Has been right and back to the left corner, so both are known. Ends waiting in the left corner. */
	private static ZukShield afterOneLap()
	{
		final ZukShield shield = new ZukShield();
		stay(shield, LEFT, 2);
		walk(shield, LEFT, RIGHT);
		stay(shield, RIGHT, 2);
		walk(shield, RIGHT, LEFT);
		stay(shield, LEFT, 2);
		return shield;
	}

	@Test
	void predictsNothingUntilBothCornersAreKnown()
	{
		final ZukShield shield = new ZukShield();
		stay(shield, LEFT, 2);
		walk(shield, LEFT, RIGHT);
		stay(shield, RIGHT, 2);
		walk(shield, RIGHT, RIGHT - 3);
		assertEquals(OptionalInt.empty(), shield.predictX(RIGHT - 3, 10, false));
	}

	@Test
	void reportsTheFirstMoveOnce()
	{
		final ZukShield shield = new ZukShield();
		stay(shield, LEFT, 2);
		assertFalse(shield.pollFirstMove());
		shield.update(LEFT + 1);
		assertTrue(shield.pollFirstMove());
		assertFalse(shield.pollFirstMove());
		shield.update(LEFT + 2);
		assertFalse(shield.pollFirstMove());
	}

	@Test
	void predictsMovingTowardThePositiveCorner()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, LEFT + 2);
		// Zuk attacks in 5 ticks, which for a Zuk not yet in the final phase is 4 tiles from now.
		assertEquals(OptionalInt.of(LEFT + 2 + 4), shield.predictX(LEFT + 2, 5, false));
	}

	@Test
	void predictsMovingTowardTheNegativeCorner()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, RIGHT);
		stay(shield, RIGHT, 1);
		walk(shield, RIGHT, RIGHT - 3);
		assertEquals(OptionalInt.of(RIGHT - 3 - 5), shield.predictX(RIGHT - 3, 6, false));
	}

	@Test
	void predictionWaitsInTheCornerThenComesBack()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, RIGHT - 2);
		// Two ticks to the corner at 20, four waiting there, then two tiles back: 8 ticks in all.
		assertEquals(OptionalInt.of(RIGHT - 2), shield.predictX(RIGHT - 2, 9, false));
	}

	@Test
	void predictionEndsInTheCornerWhenTheWaitCoversTheRest()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, RIGHT - 2);
		// Two ticks to the corner at 20, then three of the four waiting ticks.
		assertEquals(OptionalInt.of(RIGHT), shield.predictX(RIGHT - 2, 6, false));
	}

	@Test
	void predictionFromInsideTheCorner()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, RIGHT);
		stay(shield, RIGHT, 2);
		// Two waiting ticks are left in the corner, then three tiles back toward the left.
		assertEquals(OptionalInt.of(RIGHT - 3), shield.predictX(RIGHT, 6, false));
	}

	@Test
	void finalPhaseHasNoPredictionWhileZukHasNoTimer()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, LEFT + 2);
		assertEquals(OptionalInt.empty(), shield.predictX(LEFT + 2, 0, true));
		assertEquals(OptionalInt.empty(), shield.predictX(LEFT + 2, -1, true));
		assertEquals(OptionalInt.of(LEFT + 2 + 3), shield.predictX(LEFT + 2, 3, true));
	}

	@Test
	void beforeTheFinalPhaseAZukThatIsDueLooksAFullCycleAhead()
	{
		final ZukShield shield = afterOneLap();
		walk(shield, LEFT, LEFT + 2);
		assertEquals(shield.predictX(LEFT + 2, 11, false), shield.predictX(LEFT + 2, 1, false));
		assertEquals(shield.predictX(LEFT + 2, 11, false), shield.predictX(LEFT + 2, 0, false));
	}

	@Test
	void aNewShieldKnowsNothingOfTheLastOne()
	{
		afterOneLap();
		assertEquals(OptionalInt.empty(), new ZukShield().predictX(15, 5, false));
	}
}
