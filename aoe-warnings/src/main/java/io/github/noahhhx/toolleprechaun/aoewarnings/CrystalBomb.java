/*
 * Copyright (c) 2018, PallasDieKatze (Pallas Cat)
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
package io.github.noahhhx.toolleprechaun.aoewarnings;

import lombok.Getter;
import net.runelite.api.GameObject;

@Getter
class CrystalBomb
{
	private static final int DETONATE_TICKS = 8;
	private static final double TICK_SECONDS = 0.6;

	private final GameObject gameObject;
	private final int startTick;

	CrystalBomb(GameObject gameObject, int startTick)
	{
		this.gameObject = gameObject;
		this.startTick = startTick;
	}

	/** Seconds until detonation, counting down smoothly between game ticks. */
	double secondsLeft(int tickCount, long millisSinceTick)
	{
		double sinceTick = Math.max(0, Math.min(TICK_SECONDS * 1000, millisSinceTick)) / 1000.0;
		double left = (DETONATE_TICKS - (tickCount - startTick)) * TICK_SECONDS - sinceTick;
		return Math.max(0, left);
	}
}
