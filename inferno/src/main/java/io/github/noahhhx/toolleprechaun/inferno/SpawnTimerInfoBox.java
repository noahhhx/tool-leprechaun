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

import java.awt.Color;
import java.awt.image.BufferedImage;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.ui.overlay.infobox.InfoBox;
import net.runelite.client.ui.overlay.infobox.InfoBoxPriority;

class SpawnTimerInfoBox extends InfoBox
{
	/** 2 minutes before the next respawn */
	private static final long WARNING_SECONDS = 120;
	/** 30 seconds before the next respawn */
	private static final long DANGER_SECONDS = 30;

	private final SpawnTimer timer;

	SpawnTimerInfoBox(BufferedImage image, Plugin plugin, SpawnTimer timer)
	{
		super(image, plugin);
		this.timer = timer;
		setPriority(InfoBoxPriority.HIGH);
	}

	@Override
	public String getText()
	{
		final long seconds = timer.secondsRemaining();
		return String.format("%02d:%02d", seconds / 60, seconds % 60);
	}

	@Override
	public Color getTextColor()
	{
		final long seconds = timer.secondsRemaining();
		if (seconds <= DANGER_SECONDS)
		{
			return Color.RED;
		}
		return seconds <= WARNING_SECONDS ? Color.ORANGE : Color.GREEN;
	}

	@Override
	public boolean render()
	{
		return true;
	}

	@Override
	public boolean cull()
	{
		return false;
	}
}
