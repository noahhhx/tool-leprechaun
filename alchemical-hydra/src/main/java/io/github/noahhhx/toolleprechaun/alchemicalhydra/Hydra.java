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

/**
 * Follows one Hydra fight: the phase, which style it attacks with next, when it switches, and when
 * its special comes. It takes values rather than game objects, so it needs no client.
 */
final class Hydra
{
	static final int MAX_HP = 1100;

	private static final int FIRST_SPECIAL = 3;
	private static final int SPECIAL_INTERVAL = 9;
	private static final int NO_TICK = -1;

	/** What an animation did to the fight. */
	enum Outcome
	{
		NONE,
		PHASE_CHANGED,
		DIED
	}

	private HydraPhase phase = HydraPhase.POISON;
	private AttackStyle nextAttack = AttackStyle.MAGIC;
	private AttackStyle lastAttack = AttackStyle.MAGIC;
	private boolean immunity = true;
	private int nextSpecial = FIRST_SPECIAL;
	private int attackCount;
	private int nextSwitch = phase.getAttacksPerSwitch();
	private int lastAttackTick = NO_TICK;

	HydraPhase getPhase()
	{
		return phase;
	}

	AttackStyle getNextAttack()
	{
		return nextAttack;
	}

	/** Whether the Hydra still has its defences up, before the chemicals neutralise them. */
	boolean isImmunity()
	{
		return immunity;
	}

	void setImmunity(boolean immunity)
	{
		this.immunity = immunity;
	}

	/** Attacks left before the Hydra switches style; 1 means the next attack is the last of the style. */
	int getNextSwitch()
	{
		return nextSwitch;
	}

	int getAttackCount()
	{
		return attackCount;
	}

	/** Attacks until the special: 0 means the next attack is the special. */
	int getNextSpecialRelative()
	{
		return nextSpecial - attackCount;
	}

	/** Health left before the phase ends, given the Hydra's current health; 0 if that is not known. */
	int hpUntilPhaseChange(int hp)
	{
		return Math.max(0, hp - phase.getHpThreshold());
	}

	/**
	 * @param hydraIdle whether the Hydra is not attacking anyone; in the flame phase that is the special
	 */
	boolean isSpecialAttack(boolean hydraIdle)
	{
		if (phase == HydraPhase.FLAME)
		{
			return getNextSpecialRelative() == 0 || hydraIdle;
		}
		return getNextSpecialRelative() == 0;
	}

	/**
	 * Counts an attack. Both styles' projectiles can show on the same tick, and only the first counts.
	 *
	 * @param tick the game tick the projectile appeared on
	 */
	void onAttack(AttackStyle style, int tick)
	{
		if (tick == lastAttackTick)
		{
			return;
		}
		lastAttackTick = tick;

		if (style != nextAttack)
		{
			if (style == lastAttack)
			{
				// Not what was expected, but the last attack was counted twice, so this one is not new.
				return;
			}

			// Not what was expected: the Hydra switched earlier than we thought.
			switchStyles();
			nextSwitch = phase.getAttacksPerSwitch() - 1;
		}
		else
		{
			nextSwitch--;
		}

		lastAttack = nextAttack;
		attackCount++;

		if (nextSwitch <= 0)
		{
			switchStyles();
			nextSwitch = phase.getAttacksPerSwitch();
		}
	}

	/** The poison special's projectile appeared. */
	void onSpecialProjectile()
	{
		if (attackCount >= nextSpecial)
		{
			nextSpecial += SPECIAL_INTERVAL;
		}
	}

	/** Reacts to an animation the Hydra started. */
	Outcome onAnimation(int animationId)
	{
		if (animationId == phase.getPhaseEndAnimation())
		{
			final HydraPhase next = phase.next();
			if (next == null)
			{
				return Outcome.DIED;
			}
			changePhase(next);
			return Outcome.PHASE_CHANGED;
		}

		if (phase.getSpecialAnimationId() != HydraPhase.NONE && animationId == phase.getSpecialAnimationId())
		{
			nextSpecial += SPECIAL_INTERVAL;
		}
		return Outcome.NONE;
	}

	private void changePhase(HydraPhase newPhase)
	{
		phase = newPhase;
		nextSpecial = FIRST_SPECIAL;
		attackCount = 0;
		immunity = true;

		// The attacks until the next switch carry over, except into the last phase, which switches every attack.
		if (newPhase == HydraPhase.ENRAGED)
		{
			immunity = false;
			switchStyles();
			nextSwitch = phase.getAttacksPerSwitch();
		}
	}

	private void switchStyles()
	{
		nextAttack = lastAttack.other();
	}
}
