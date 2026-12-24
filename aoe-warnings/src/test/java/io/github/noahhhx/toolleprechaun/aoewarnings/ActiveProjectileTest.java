package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ActiveProjectileTest
{
	private static ActiveProjectile projectile(int gameCycle, int remainingCycles, int delayMs)
	{
		return new ActiveProjectile(null, AoeProjectile.DUSK_CEILING, null, gameCycle, remainingCycles, delayMs, 10);
	}

	@Test
	void fadesFromOneToZeroOverFlightAndDelay()
	{
		// 60 cycles of flight plus 300 ms (15 cycles) of delay
		ActiveProjectile projectile = projectile(1000, 60, 300);
		assertEquals(1, projectile.fade(1000), 1e-9);
		assertEquals(0.5, projectile.fade(1037), 0.01);
		assertEquals(0, projectile.fade(1075), 1e-9);
		assertEquals(0, projectile.fade(2000), 1e-9);
		assertEquals(1, projectile.fade(900), 1e-9);
	}

	@Test
	void expiresAfterFlightAndDelay()
	{
		ActiveProjectile projectile = projectile(1000, 60, 300);
		assertFalse(projectile.expired(1075));
		assertTrue(projectile.expired(1076));
	}

	@Test
	void zeroLifetimeIsSafe()
	{
		ActiveProjectile projectile = projectile(1000, 0, 0);
		assertEquals(0, projectile.fade(1000), 1e-9);
		assertFalse(projectile.expired(1000));
		assertTrue(projectile.expired(1001));
	}

	@Test
	void landsAfterWholeTicksOfFlight()
	{
		assertEquals(12, projectile(1000, 65, 0).getLandingTick());
	}
}
