/*
 * Copyright (c) 2020, Dutta64 <https://github.com/dutta64>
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

import java.util.function.LongSupplier;

/** Counts down to the next set of Zuk's spawns. Paused while Zuk's health is in the healer window. */
final class SpawnTimer
{
	/** 3 minutes 30 seconds */
	static final long SPAWN_DURATION = 210;
	/** 1 minute 45 seconds */
	static final long SPAWN_DURATION_INCREMENT = 105;

	private static final int PAUSE_HP = 600;
	private static final int RESUME_HP = 480;

	private final LongSupplier epochSeconds;

	private long timeRemaining = SPAWN_DURATION;
	private long startTime;
	private boolean running;

	SpawnTimer(LongSupplier epochSeconds)
	{
		this.epochSeconds = epochSeconds;
	}

	boolean isRunning()
	{
		return running;
	}

	void run()
	{
		startTime = epochSeconds.getAsLong();
		running = true;
	}

	void reset()
	{
		running = false;
		timeRemaining = SPAWN_DURATION;
	}

	void pause()
	{
		if (!running)
		{
			return;
		}

		running = false;
		timeRemaining = Math.max(0, timeRemaining - (epochSeconds.getAsLong() - startTime)) + SPAWN_DURATION_INCREMENT;
	}

	long secondsRemaining()
	{
		return running ? Math.max(0, timeRemaining - (epochSeconds.getAsLong() - startTime)) : timeRemaining;
	}

	/** Pauses when Zuk is between 480 and 600 health, and runs again below 480. */
	void onZukHealth(int hp)
	{
		if (running)
		{
			if (hp >= RESUME_HP && hp < PAUSE_HP)
			{
				pause();
			}
		}
		else if (hp < RESUME_HP)
		{
			run();
		}
	}
}
