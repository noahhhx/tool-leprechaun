package io.github.noahhhx.toolleprechaun.inferno;

import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.coords.LocalPoint;

/** Where a blob died, counting down to the mini-blobs that spawn there. */
class BlobDeathSpot
{
	static final int DEATH_TICKS = 3;
	private static final int FILL_START_ALPHA = 255;
	private static final double TICK_MILLIS = 600.0;

	@Getter(AccessLevel.PACKAGE)
	private final LocalPoint location;

	@Getter(AccessLevel.PACKAGE)
	private int ticksUntilDone = DEATH_TICKS;

	private final long deathTime;

	BlobDeathSpot(LocalPoint location, long nowMillis)
	{
		this.location = location;
		this.deathTime = nowMillis;
	}

	void decrementTick()
	{
		if (ticksUntilDone > 0)
		{
			ticksUntilDone--;
		}
	}

	boolean isDone()
	{
		return ticksUntilDone == 0;
	}

	/** The tile's outline fades out over the countdown. */
	int fillAlpha(long nowMillis)
	{
		final double progress = (nowMillis - deathTime) / ((DEATH_TICKS - 1) * TICK_MILLIS);
		return Math.min(Math.max((int) ((1 - progress) * FILL_START_ALPHA), 0), 255);
	}
}
