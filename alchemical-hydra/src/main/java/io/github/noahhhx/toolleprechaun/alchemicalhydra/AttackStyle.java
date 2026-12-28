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

import java.awt.Color;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.SpriteID;

/** The two styles the Hydra attacks with, and the prayer that stops each. */
enum AttackStyle
{
	MAGIC(SpotanimID.HYDRABOSS_MAGIC_PROJ, Prayer.PROTECT_FROM_MAGIC,
		SpriteID.Prayeron.PROTECT_FROM_MAGIC, InterfaceID.Prayerbook.PRAYER17, Color.CYAN),
	RANGED(SpotanimID.HYDRABOSS_RANGED_PROJ, Prayer.PROTECT_FROM_MISSILES,
		SpriteID.Prayeron.PROTECT_FROM_MISSILES, InterfaceID.Prayerbook.PRAYER18, Color.GREEN);

	private final int projectileId;
	private final Prayer prayer;
	private final int spriteId;
	private final int prayerWidgetId;
	private final Color highlightColor;

	AttackStyle(int projectileId, Prayer prayer, int spriteId, int prayerWidgetId, Color highlightColor)
	{
		this.projectileId = projectileId;
		this.prayer = prayer;
		this.spriteId = spriteId;
		this.prayerWidgetId = prayerWidgetId;
		this.highlightColor = highlightColor;
	}

	int getProjectileId()
	{
		return projectileId;
	}

	Prayer getPrayer()
	{
		return prayer;
	}

	int getSpriteId()
	{
		return spriteId;
	}

	int getPrayerWidgetId()
	{
		return prayerWidgetId;
	}

	Color getHighlightColor()
	{
		return highlightColor;
	}

	AttackStyle other()
	{
		return this == MAGIC ? RANGED : MAGIC;
	}

	/** The style a projectile belongs to, or null if it is not one of the Hydra's two attacks. */
	static AttackStyle fromProjectile(int projectileId)
	{
		for (AttackStyle style : values())
		{
			if (style.projectileId == projectileId)
			{
				return style;
			}
		}
		return null;
	}
}
