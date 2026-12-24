package io.github.noahhhx.toolleprechaun.aoewarnings;

import lombok.Getter;
import lombok.Setter;
import net.runelite.api.Projectile;
import net.runelite.api.coords.LocalPoint;

@Getter
class ActiveProjectile
{
	private static final int CYCLES_PER_TICK = 30;
	private static final int MS_PER_CYCLE = 20;

	private final Projectile projectile;
	private final AoeProjectile type;
	@Setter
	private LocalPoint target;
	private final int startCycle;
	private final int endCycle;
	private final int landingTick;

	ActiveProjectile(Projectile projectile, AoeProjectile type, LocalPoint target, int gameCycle,
		int remainingCycles, int delayMs, int tickCount)
	{
		this.projectile = projectile;
		this.type = type;
		this.target = target;
		this.startCycle = gameCycle;
		this.endCycle = gameCycle + remainingCycles + delayMs / MS_PER_CYCLE;
		this.landingTick = tickCount + remainingCycles / CYCLES_PER_TICK;
	}

	boolean expired(int gameCycle)
	{
		return gameCycle > endCycle;
	}

	/** 1 when first seen, 0 at the end of the delay. */
	double fade(int gameCycle)
	{
		int lifetime = endCycle - startCycle;
		if (lifetime <= 0)
		{
			return 0;
		}
		double fade = 1 - (gameCycle - startCycle) / (double) lifetime;
		return Math.max(0, Math.min(1, fade));
	}
}
