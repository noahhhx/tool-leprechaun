package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class SpawnTimerTest
{
	private final AtomicLong now = new AtomicLong(1_000);
	private final SpawnTimer timer = new SpawnTimer(now::get);

	@Test
	void startsFullAndStopped()
	{
		assertFalse(timer.isRunning());
		assertEquals(SpawnTimer.SPAWN_DURATION, timer.secondsRemaining());
	}

	@Test
	void countsDownWhileRunning()
	{
		timer.run();
		now.addAndGet(50);
		assertTrue(timer.isRunning());
		assertEquals(SpawnTimer.SPAWN_DURATION - 50, timer.secondsRemaining());
	}

	@Test
	void doesNotGoBelowZero()
	{
		timer.run();
		now.addAndGet(SpawnTimer.SPAWN_DURATION + 40);
		assertEquals(0, timer.secondsRemaining());
	}

	@Test
	void pausingKeepsTheTimeAndAddsTheIncrement()
	{
		timer.run();
		now.addAndGet(60);
		timer.pause();
		assertFalse(timer.isRunning());
		assertEquals(SpawnTimer.SPAWN_DURATION - 60 + SpawnTimer.SPAWN_DURATION_INCREMENT, timer.secondsRemaining());

		now.addAndGet(500);
		assertEquals(SpawnTimer.SPAWN_DURATION - 60 + SpawnTimer.SPAWN_DURATION_INCREMENT, timer.secondsRemaining());
	}

	@Test
	void pausingAStoppedTimerDoesNothing()
	{
		timer.pause();
		assertEquals(SpawnTimer.SPAWN_DURATION, timer.secondsRemaining());
	}

	@Test
	void runningAgainContinuesFromThePause()
	{
		timer.run();
		now.addAndGet(60);
		timer.pause();
		timer.run();
		now.addAndGet(10);
		assertEquals(SpawnTimer.SPAWN_DURATION - 60 + SpawnTimer.SPAWN_DURATION_INCREMENT - 10, timer.secondsRemaining());
	}

	@Test
	void resetGoesBackToFullAndStops()
	{
		timer.run();
		now.addAndGet(100);
		timer.reset();
		assertFalse(timer.isRunning());
		assertEquals(SpawnTimer.SPAWN_DURATION, timer.secondsRemaining());
	}

	@Test
	void zukHealthPausesTheTimerBetween480And600AndRunsItBelow()
	{
		timer.onZukHealth(700);
		assertFalse(timer.isRunning());

		timer.onZukHealth(479);
		assertTrue(timer.isRunning());

		timer.onZukHealth(480);
		assertFalse(timer.isRunning());

		timer.onZukHealth(600);
		assertFalse(timer.isRunning());
		timer.onZukHealth(300);
		assertTrue(timer.isRunning());
	}

	@Test
	void zukHealthAbove600KeepsARunningTimerGoing()
	{
		timer.run();
		timer.onZukHealth(650);
		assertTrue(timer.isRunning());
	}
}
