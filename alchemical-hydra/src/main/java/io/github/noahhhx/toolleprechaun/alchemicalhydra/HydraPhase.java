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
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.SpriteID;

/** What differs between the Hydra's four phases. */
enum HydraPhase
{
	POISON(3, AnimationID.HYDRA_STAGE_2_SPAWN, SpotanimID.HYDRABOSS_POOLS_PROJ, HydraPhase.NONE,
		825, HydraPhase.SPRITE_POISON, new WorldPoint(1371, 10263, 0), Color.GREEN, Color.RED),
	LIGHTNING(3, AnimationID.HYDRA_STAGE_3_SPAWN, HydraPhase.NONE, AnimationID.HYDRA_STAGE_2_ATTACK_SPECIAL,
		550, HydraPhase.SPRITE_LIGHTNING, new WorldPoint(1371, 10272, 0), Color.CYAN, Color.GREEN),
	FLAME(3, AnimationID.HYDRA_STAGE_3_DEATH, HydraPhase.NONE, AnimationID.HYDRA_STAGE_3_ATTACK_SPECIAL,
		275, HydraPhase.SPRITE_FLAME, new WorldPoint(1362, 10272, 0), Color.RED, Color.CYAN),
	ENRAGED(1, AnimationID.HYDRA_DEATH, SpotanimID.HYDRABOSS_POOLS_PROJ, HydraPhase.NONE,
		0, HydraPhase.SPRITE_POISON, null, null, null);

	/** Marks a projectile or animation the phase does not have. */
	static final int NONE = -1;

	// Spell sprites with only numbers for names.
	/** The poison spell sprite. */
	static final int SPRITE_POISON = SpriteID._2XStandardSpellsOn._42;
	/** The lightning (Lunar) spell sprite. */
	static final int SPRITE_LIGHTNING = SpriteID._2XLunarSpellsOn._7;
	/** The flame spell sprite. */
	static final int SPRITE_FLAME = SpriteID._2XStandardSpellsOn._68;
	/** The entangle sprite behind the stun icon. */
	static final int SPRITE_STUN = SpriteID._2XStandardSpellsOn._56;

	private final int attacksPerSwitch;
	private final int phaseEndAnimation;
	private final int specialProjectileId;
	private final int specialAnimationId;
	private final int hpThreshold;
	private final int spriteId;
	private final WorldPoint fountainPoint;
	private final Color phaseColor;
	private final Color fountainColor;
	private final Color fountainDimColor;
	private final Color fountainFillColor;

	HydraPhase(int attacksPerSwitch, int phaseEndAnimation, int specialProjectileId, int specialAnimationId,
		int hpThreshold, int spriteId, WorldPoint fountainPoint, Color phaseColor, Color fountainColor)
	{
		this.attacksPerSwitch = attacksPerSwitch;
		this.phaseEndAnimation = phaseEndAnimation;
		this.specialProjectileId = specialProjectileId;
		this.specialAnimationId = specialAnimationId;
		this.hpThreshold = hpThreshold;
		this.spriteId = spriteId;
		this.fountainPoint = fountainPoint;
		this.phaseColor = phaseColor;
		this.fountainColor = fountainColor;
		this.fountainDimColor = fountainColor == null ? null : fountainColor.darker();
		this.fountainFillColor = fountainColor == null ? null
			: new Color(fountainColor.getRed(), fountainColor.getGreen(), fountainColor.getBlue(), 30);
	}

	int getAttacksPerSwitch()
	{
		return attacksPerSwitch;
	}

	/** The animation the Hydra plays as this phase ends. */
	int getPhaseEndAnimation()
	{
		return phaseEndAnimation;
	}

	int getSpecialProjectileId()
	{
		return specialProjectileId;
	}

	int getSpecialAnimationId()
	{
		return specialAnimationId;
	}

	/** The health at which the phase ends. */
	int getHpThreshold()
	{
		return hpThreshold;
	}

	int getSpriteId()
	{
		return spriteId;
	}

	/** The fountain tile in the template room; null in the last phase. */
	WorldPoint getFountainPoint()
	{
		return fountainPoint;
	}

	Color getPhaseColor()
	{
		return phaseColor;
	}

	Color getFountainColor()
	{
		return fountainColor;
	}

	Color getFountainDimColor()
	{
		return fountainDimColor;
	}

	Color getFountainFillColor()
	{
		return fountainFillColor;
	}

	/** The phase after this one, or null after the last. */
	HydraPhase next()
	{
		final HydraPhase[] phases = values();
		return ordinal() + 1 < phases.length ? phases[ordinal() + 1] : null;
	}
}
