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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.AnimationID;

/** An Inferno monster being tracked: where it is in its attack cycle, and what it can reach. */
class InfernoNpc
{
	/** What a monster can do to a tile this tick. */
	enum Reach
	{
		CAN_ATTACK,
		CAN_MOVE_TO_ATTACK,
		SAFE
	}

	private static final int MAX_PATH_STEPS = 30;
	private static final int NO_ANIMATION = -1;

	@Getter(AccessLevel.PACKAGE)
	private final NPC npc;
	@Getter(AccessLevel.PACKAGE)
	private final MonsterType type;
	@Getter(AccessLevel.PACKAGE)
	private Attack nextAttack;
	@Getter(AccessLevel.PACKAGE)
	@Setter(AccessLevel.PACKAGE)
	private int ticksTillNextAttack;
	@Getter(AccessLevel.PACKAGE)
	private int idleTicks;
	private int lastAnimation = NO_ANIMATION;
	private boolean lastCanAttack;
	private final Map<WorldPoint, Reach> reachCache = new HashMap<>();

	InfernoNpc(NPC npc, MonsterType type)
	{
		this.npc = npc;
		this.type = type;
		this.nextAttack = type.getDefaultAttack();
	}

	void updateNextAttack(Attack nextAttack, int ticksTillNextAttack)
	{
		this.idleTicks = 0;
		this.nextAttack = nextAttack;
		this.ticksTillNextAttack = ticksTillNextAttack;
	}

	/** Whether this monster hits or can walk to a place where it hits {@code target}, as of this tick. */
	Reach reach(WorldView wv, WorldPoint target, Set<WorldPoint> obstacles)
	{
		if (canAttack(wv, target))
		{
			return Reach.CAN_ATTACK;
		}
		return canMoveToAttack(wv, target, obstacles) ? Reach.CAN_MOVE_TO_ATTACK : Reach.SAFE;
	}

	boolean canAttack(WorldView wv, WorldPoint target)
	{
		final Reach cached = reachCache.get(target);
		if (cached != null)
		{
			return cached == Reach.CAN_ATTACK;
		}

		final WorldArea area = npc.getWorldArea();
		final boolean canAttack = target.toWorldArea().hasLineOfSightTo(wv, area) && type.inRange(area, target);
		if (canAttack)
		{
			reachCache.put(target, Reach.CAN_ATTACK);
		}
		return canAttack;
	}

	private boolean canMoveToAttack(WorldView wv, WorldPoint target, Set<WorldPoint> obstacles)
	{
		final Reach cached = reachCache.get(target);
		if (cached != null)
		{
			return cached != Reach.SAFE;
		}

		// A monster does not block itself.
		final List<WorldPoint> ownTiles = npc.getWorldArea().toWorldPointList();
		final Predicate<WorldPoint> passable = tile -> !obstacles.contains(tile) || ownTiles.contains(tile);
		final WorldArea targetArea = target.toWorldArea();
		WorldArea current = npc.getWorldArea();

		for (int step = 0; step < MAX_PATH_STEPS; step++)
		{
			final WorldArea predicted = NpcPathing.nextStep(wv, current, targetArea, passable);

			// The monster is on top of the target or heading out of the scene.
			if (predicted == null)
			{
				reachCache.put(target, Reach.CAN_MOVE_TO_ATTACK);
				return true;
			}

			if (predicted == current)
			{
				reachCache.put(target, Reach.SAFE);
				return false;
			}

			if (targetArea.hasLineOfSightTo(wv, predicted) && type.inRange(predicted, target))
			{
				reachCache.put(target, Reach.CAN_MOVE_TO_ATTACK);
				return true;
			}

			current = predicted;
		}

		// Walking never got there, so assume it will not.
		reachCache.put(target, Reach.SAFE);
		return false;
	}

	private boolean couldAttackPrevTick(WorldView wv, WorldPoint lastPlayerLocation)
	{
		return lastPlayerLocation.toWorldArea().hasLineOfSightTo(wv, npc.getWorldArea());
	}

	/** Advances the attack cycle by one game tick. */
	void gameTick(Client client, WorldPoint lastPlayerLocation, boolean finalPhase, int ticksSinceFinalPhase)
	{
		final WorldView wv = client.getTopLevelWorldView();
		final WorldPoint playerLocation = client.getLocalPlayer().getWorldLocation();
		final int animation = npc.getAnimation();

		reachCache.clear();
		idleTicks++;

		if (ticksTillNextAttack > 0)
		{
			ticksTillNextAttack--;
		}

		if (type == MonsterType.JAD && animation != NO_ANIMATION && animation != lastAnimation)
		{
			final Attack attack = Attack.fromJadAnimation(animation);
			if (attack != Attack.UNKNOWN)
			{
				updateNextAttack(attack, type.getTicksAfterAnimation());
			}
		}

		if (ticksTillNextAttack <= 0)
		{
			startNextCycle(wv, playerLocation, lastPlayerLocation, animation, finalPhase, ticksSinceFinalPhase);
		}

		if (type == MonsterType.BLOB && ticksTillNextAttack == 3
			&& playerLocation.distanceTo(npc.getWorldArea()) <= MonsterType.BLOB.getRange())
		{
			// The blob attacks with whichever of ranged and magic is not being prayed.
			Attack blobAttack = Attack.UNKNOWN;
			if (Attack.RANGED.isPrayerActive(client))
			{
				blobAttack = Attack.MAGIC;
			}
			else if (Attack.MAGIC.isPrayerActive(client))
			{
				blobAttack = Attack.RANGED;
			}

			nextAttack = blobAttack;
		}

		// Jad's animation lasts until after its attack lands, so it must not restart the cycle.
		lastAnimation = animation;
		// Blobs start their cycle when you step out of a safespot.
		lastCanAttack = canAttack(wv, playerLocation);
	}

	private void startNextCycle(WorldView wv, WorldPoint playerLocation, WorldPoint lastPlayerLocation,
		int animation, boolean finalPhase, int ticksSinceFinalPhase)
	{
		switch (type)
		{
			case ZUK:
				if (animation == AnimationID.ZUK_ATTACK)
				{
					if (!finalPhase)
					{
						updateNextAttack(type.getDefaultAttack(), 10);
					}
					// In the final phase the cycle is only set once the healers have been out for a few ticks.
					else if (ticksSinceFinalPhase > 3)
					{
						updateNextAttack(type.getDefaultAttack(), 7);
					}
				}
				break;
			case JAD:
				// Jad's cycle goes on after its animation and attack, with nothing to show for it.
				if (nextAttack != Attack.UNKNOWN)
				{
					updateNextAttack(type.getDefaultAttack(), 8);
				}
				break;
			case BLOB:
				// If it could hit where you stood last tick, its cycle has started.
				if (!lastCanAttack && couldAttackPrevTick(wv, lastPlayerLocation))
				{
					updateNextAttack(Attack.UNKNOWN, 3);
				}
				// With no animation on leaving a safespot, the blob is detecting prayer.
				else if (!lastCanAttack && canAttack(wv, playerLocation))
				{
					updateNextAttack(Attack.UNKNOWN, 4);
				}
				else if (animation != NO_ANIMATION)
				{
					updateNextAttack(type.getDefaultAttack(), type.getTicksAfterAnimation());
				}
				break;
			case BAT:
				// Bats suffer from the defence animation bug, so they must be in range and line of
				// sight, and the stand animation does not count.
				if (canAttack(wv, playerLocation)
					&& animation != AnimationID.JALMEJRAH_READY && animation != NO_ANIMATION)
				{
					updateNextAttack(type.getDefaultAttack(), type.getTicksAfterAnimation());
				}
				break;
			case MELEE:
			case RANGER:
			case MAGE:
				// Only the attack animations count, as the others can show on defence.
				if (animation == AnimationID.JALIMKOT_ATTACK
					|| animation == AnimationID.JALXIL_ATTACK_RANGED || animation == AnimationID.JALXIL_ATTACK_MELEE
					|| animation == AnimationID.JALAKXIL_ATTACK_MAGIC || animation == AnimationID.JALAKXIL_ATTACK_MELEE)
				{
					updateNextAttack(type.getDefaultAttack(), type.getTicksAfterAnimation());
				}
				else if (animation == AnimationID.JALIMKOT_DIGDOWN)
				{
					updateNextAttack(type.getDefaultAttack(), 12);
				}
				else if (animation == AnimationID.JALAKXIL_RESURRECT)
				{
					updateNextAttack(type.getDefaultAttack(), 8);
				}
				break;
			default:
				if (animation != NO_ANIMATION)
				{
					updateNextAttack(type.getDefaultAttack(), type.getTicksAfterAnimation());
				}
				break;
		}
	}
}
