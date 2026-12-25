package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.function.Predicate;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.Test;

class NpcPathingTest
{
	private final TestWorld world = new TestWorld();

	private WorldArea step(WorldArea from, WorldArea target)
	{
		return NpcPathing.nextStep(world.view, from, target, tile -> true);
	}

	private static void assertAt(int sceneX, int sceneY, WorldArea area)
	{
		assertEquals(TestWorld.tile(sceneX, sceneY), new WorldPoint(area.getX(), area.getY(), area.getPlane()));
	}

	@Test
	void walksStraightTowardTheTarget()
	{
		assertAt(11, 10, step(TestWorld.area(10, 10, 1), TestWorld.area(15, 10, 1)));
		assertAt(10, 9, step(TestWorld.area(10, 10, 1), TestWorld.area(10, 5, 1)));
	}

	@Test
	void walksDiagonallyWhenBothAxesDiffer()
	{
		assertAt(11, 11, step(TestWorld.area(10, 10, 1), TestWorld.area(15, 15, 1)));
		assertAt(9, 11, step(TestWorld.area(10, 10, 1), TestWorld.area(5, 15, 1)));
	}

	@Test
	void slidesAlongTheXAxisWhenTheDiagonalIsBlocked()
	{
		world.block(11, 11);
		assertAt(11, 10, step(TestWorld.area(10, 10, 1), TestWorld.area(15, 15, 1)));
	}

	@Test
	void slidesAlongTheYAxisWhenBothDiagonalAndXAreBlocked()
	{
		world.block(11, 11);
		world.block(11, 10);
		assertAt(10, 11, step(TestWorld.area(10, 10, 1), TestWorld.area(15, 15, 1)));
	}

	@Test
	void staysPutWhenFullyBlocked()
	{
		world.block(11, 10);
		world.block(11, 11);
		world.block(10, 11);
		final WorldArea from = TestWorld.area(10, 10, 1);
		assertSame(from, step(from, TestWorld.area(15, 15, 1)));
	}

	@Test
	void stopsAtMeleeDistance()
	{
		final WorldArea from = TestWorld.area(14, 10, 1);
		assertSame(from, step(from, TestWorld.area(15, 10, 1)));
		final WorldArea above = TestWorld.area(10, 11, 1);
		assertSame(above, step(above, TestWorld.area(10, 10, 1)));
	}

	@Test
	void diagonalToTheTargetOnlyStepsAlongX()
	{
		assertAt(15, 14, step(TestWorld.area(14, 14, 1), TestWorld.area(15, 15, 1)));
	}

	@Test
	void diagonalToTheTargetStaysWhenXIsBlocked()
	{
		world.block(15, 14);
		final WorldArea from = TestWorld.area(14, 14, 1);
		assertSame(from, step(from, TestWorld.area(15, 15, 1)));
	}

	@Test
	void largeMonstersStopAtMeleeDistanceOfTheirEdge()
	{
		// 3x3 at 10..12; the target is directly east of its edge.
		final WorldArea from = TestWorld.area(10, 10, 3);
		assertSame(from, step(from, TestWorld.area(13, 11, 1)));
	}

	@Test
	void callerCanMakeTilesImpassable()
	{
		final WorldArea from = TestWorld.area(10, 10, 1);
		final Predicate<WorldPoint> noEntry = tile -> !tile.equals(TestWorld.tile(11, 10));
		assertSame(from, NpcPathing.nextStep(world.view, from, TestWorld.area(15, 10, 1), noEntry));
	}

	@Test
	void unpredictableWhenOnTopOfTheTarget()
	{
		assertNull(step(TestWorld.area(10, 10, 1), TestWorld.area(10, 10, 1)));
	}

	@Test
	void unpredictableWhenTheTargetIsOutsideTheScene()
	{
		assertNull(step(TestWorld.area(10, 10, 1), TestWorld.area(200, 10, 1)));
		assertNull(step(TestWorld.area(10, 10, 1), TestWorld.area(10, -30, 1)));
	}

	@Test
	void unpredictableWhenTheMonsterIsOutsideTheScene()
	{
		assertNull(step(TestWorld.area(-5, 10, 1), TestWorld.area(15, 10, 1)));
	}

	@Test
	void eachAxisIsCheckedAgainstItsOwnSceneSize()
	{
		// A long way along one axis says nothing about the other axis being near the scene edge.
		assertAt(100, 6, step(TestWorld.area(100, 5, 1), TestWorld.area(100, 50, 1)));
		assertAt(59, 5, step(TestWorld.area(60, 5, 1), TestWorld.area(10, 5, 1)));
	}
}
