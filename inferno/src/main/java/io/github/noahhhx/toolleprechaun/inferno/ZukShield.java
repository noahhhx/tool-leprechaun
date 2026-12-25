/*
 * Copyright (c) 2019, Jacky <liangj97@gmail.com>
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
package io.github.noahhhx.toolleprechaun.inferno;

import java.util.OptionalInt;

/**
 * Follows the shield that slides back and forth in front of Zuk, from its x coordinate each tick,
 * and predicts where it will be when Zuk next attacks. A new tracker is needed for each Zuk.
 */
final class ZukShield
{
	private static final int NO_COORD = -1;
	private static final int TICKS_IN_CORNER = 4;
	/** Zuk's attack cycle before the final phase. */
	private static final int TICKS_BETWEEN_ATTACKS = 10;

	private boolean hasLast;
	private int lastX;
	private int lastDelta;
	private int lastNonZeroDelta;
	private int positiveX = NO_COORD;
	private int negativeX = NO_COORD;
	private int ticksLeftInCorner = -1;
	private boolean moved;
	private boolean syncPending;

	/** Call once a tick with the shield's current x. */
	void update(int x)
	{
		if (hasLast)
		{
			final int delta = x - lastX;

			if (delta != 0 && !moved)
			{
				moved = true;
				syncPending = true;
			}

			if (delta != 0)
			{
				lastNonZeroDelta = delta;
			}

			// It has just started to move out of a corner.
			if (lastDelta == 0 && delta != 0)
			{
				ticksLeftInCorner = TICKS_IN_CORNER;
			}

			// It stood still, so it is in a corner.
			if (delta == 0)
			{
				if (lastNonZeroDelta > 0)
				{
					positiveX = x;
				}
				else if (lastNonZeroDelta < 0)
				{
					negativeX = x;
				}

				if (ticksLeftInCorner > 0)
				{
					ticksLeftInCorner--;
				}
			}

			lastDelta = delta;
		}

		lastX = x;
		hasLast = true;
	}

	/** True once, on the tick after the shield first moved, when Zuk's attack timer can be set. */
	boolean pollFirstMove()
	{
		final boolean pending = syncPending;
		syncPending = false;
		return pending;
	}

	/**
	 * The x the shield will have when Zuk attacks in {@code ticksTillZukAttack} ticks, once both
	 * corners are known. Empty before that, and in the final phase while Zuk has no timer.
	 */
	OptionalInt predictX(int currentX, int ticksTillZukAttack, boolean finalPhase)
	{
		if (positiveX == NO_COORD || negativeX == NO_COORD)
		{
			return OptionalInt.empty();
		}

		int ticks = finalPhase ? ticksTillZukAttack : ticksTillZukAttack - 1;
		if (ticks < 1)
		{
			if (finalPhase)
			{
				return OptionalInt.empty();
			}
			ticks = TICKS_BETWEEN_ATTACKS;
		}

		int next = currentX;
		if (lastNonZeroDelta > 0)
		{
			next += ticks;
			if (next > positiveX)
			{
				// Past the corner: the shield waits there, then comes back.
				next -= ticksLeftInCorner;
				next = next <= positiveX ? positiveX : 2 * positiveX - next;
			}
		}
		else
		{
			next -= ticks;
			if (next < negativeX)
			{
				next += ticksLeftInCorner;
				next = next >= negativeX ? negativeX : 2 * negativeX - next;
			}
		}
		return OptionalInt.of(next);
	}
}
