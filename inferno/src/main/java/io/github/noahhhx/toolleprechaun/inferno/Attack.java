/*
 * Copyright (c) 2017, Devin French <https://github.com/devinfrench>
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
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpriteID;

@Getter(AccessLevel.PACKAGE)
enum Attack
{
	MELEE(Prayer.PROTECT_FROM_MELEE, Color.ORANGE, Color.RED,
		InterfaceID.Prayerbook.PRAYER19, SpriteID.Prayeron.PROTECT_FROM_MELEE),
	RANGED(Prayer.PROTECT_FROM_MISSILES, Color.GREEN, new Color(0, 128, 0),
		InterfaceID.Prayerbook.PRAYER18, SpriteID.Prayeron.PROTECT_FROM_MISSILES),
	MAGIC(Prayer.PROTECT_FROM_MAGIC, Color.CYAN, Color.BLUE,
		InterfaceID.Prayerbook.PRAYER17, SpriteID.Prayeron.PROTECT_FROM_MAGIC),
	UNKNOWN(null, Color.WHITE, Color.GRAY, -1, -1);

	private final Prayer prayer;
	private final Color normalColor;
	private final Color criticalColor;
	private final int prayerWidgetId;
	private final int prayerSpriteId;

	Attack(Prayer prayer, Color normalColor, Color criticalColor, int prayerWidgetId, int prayerSpriteId)
	{
		this.prayer = prayer;
		this.normalColor = normalColor;
		this.criticalColor = criticalColor;
		this.prayerWidgetId = prayerWidgetId;
		this.prayerSpriteId = prayerSpriteId;
	}

	/** Client#isPrayerActive is deprecated for mishandling the deadeye and mystic boosts, which do not matter here. */
	boolean isPrayerActive(Client client)
	{
		return prayer != null && client.getVarbitValue(prayer.getVarbit()) != 0;
	}

	/** Jad is the only monster whose attack style shows in its animation. */
	static Attack fromJadAnimation(int animationId)
	{
		switch (animationId)
		{
			case AnimationID.JALTOKJAD_ATTACK_MAGIC:
				return MAGIC;
			case AnimationID.JALTOKJAD_ATTACK_RANGED:
				return RANGED;
			default:
				return UNKNOWN;
		}
	}
}
