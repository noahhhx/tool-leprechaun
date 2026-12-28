/*
 * Copyright (c) 2019, Lucas <https://github.com/lucwousin>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import net.runelite.api.gameval.AnimationID;

/** Counts the ticks until the vents next fire. */
final class VentCountdown
{
	static final int UNKNOWN = -1;
	/** Passed to {@link #tick} when there are no vents to look at. */
	static final int NO_VENTS = Integer.MIN_VALUE;

	/** Ticks from the Hydra's first appearance to the vents' first firing. */
	private static final int FIRST_TICKS = 11;
	/** Ticks from a vent's geyser starting to the one after it. */
	private static final int INTERVAL_TICKS = 8;
	/** Ticks from the vents lighting to firing. */
	private static final int TRIGGER_TICKS = 2;

	private int ticks = UNKNOWN;
	private int lastAnimation = UNKNOWN;

	/** The ticks left, or {@link #UNKNOWN}. */
	int getTicks()
	{
		return ticks;
	}

	boolean isKnown()
	{
		return ticks != UNKNOWN;
	}

	/** The Hydra has just appeared at the start of the fight; if the count is not known, it starts now. */
	void startFirst()
	{
		if (ticks == UNKNOWN)
		{
			ticks = FIRST_TICKS;
		}
	}

	/**
	 * @param ventAnimation the animation of any one vent, as they all change together, or {@link #NO_VENTS}
	 */
	void tick(int ventAnimation)
	{
		if (ticks > 0)
		{
			ticks--;
			if (ticks == 0)
			{
				ticks = INTERVAL_TICKS;
			}
		}

		if (ventAnimation != NO_VENTS)
		{
			if (ventAnimation == AnimationID.HYDRA_GEYSER && lastAnimation == AnimationID.HYDRA_GEYSER_OFF)
			{
				ticks = TRIGGER_TICKS;
			}
			lastAnimation = ventAnimation;
		}
	}

	void reset()
	{
		ticks = UNKNOWN;
		lastAnimation = UNKNOWN;
	}
}
