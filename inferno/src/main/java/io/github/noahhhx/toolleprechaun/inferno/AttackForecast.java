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

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import lombok.Value;

/**
 * The prayers needed on each upcoming tick, and the one to pray next.
 * <p>
 * A blob picks its attack when it sees you pray, three ticks before it fires, so its forecast
 * entry sits on that detection tick and depends on what the other monsters do around it. That
 * is why blobs are placed after everything else.
 */
final class AttackForecast
{
	private static final int BLOB_DETECTION_TICKS_BEFORE_ATTACK = 3;
	/** A blob needs this many ticks left for its detection tick to still be ahead. */
	private static final int BLOB_MIN_TICKS_FOR_DETECTION = 4;

	@Value
	static class Incoming
	{
		MonsterType type;
		Attack attack;
		int ticksTillAttack;
	}

	/** Tick, then attack, to the priority of the most urgent monster behind it. */
	private final Map<Integer, Map<Attack, Integer>> byTick = new TreeMap<>();

	static AttackForecast of(Collection<Incoming> incoming, boolean blobDetectionTick)
	{
		final AttackForecast forecast = new AttackForecast();
		final List<Incoming> blobs = new ArrayList<>();

		for (Incoming attacker : incoming)
		{
			if (attacker.ticksTillAttack <= 0)
			{
				continue;
			}

			if (blobDetectionTick && isDetecting(attacker))
			{
				blobs.add(attacker);
			}
			else if (attacker.attack != Attack.UNKNOWN)
			{
				forecast.add(attacker.ticksTillAttack, attacker.attack, attacker.type.getPriority());
			}
		}

		for (Incoming blob : blobs)
		{
			forecast.addBlobDetection(blob.ticksTillAttack);
		}

		return forecast;
	}

	private static boolean isDetecting(Incoming attacker)
	{
		return attacker.type == MonsterType.BLOB && attacker.ticksTillAttack >= BLOB_MIN_TICKS_FOR_DETECTION;
	}

	private void addBlobDetection(int attackTick)
	{
		final int detectionTick = attackTick - BLOB_DETECTION_TICKS_BEFORE_ATTACK;
		final int priority = MonsterType.BLOB.getPriority();
		final Map<Attack, Integer> onDetection = attacksAt(detectionTick);

		// Share the prayer that is already needed on the detection tick.
		if (onDetection.containsKey(Attack.MAGIC))
		{
			add(detectionTick, Attack.MAGIC, priority);
		}
		else if (onDetection.containsKey(Attack.RANGED))
		{
			add(detectionTick, Attack.RANGED, priority);
		}
		// Otherwise pray the one the blob should not use, so that the prayer already needed on its
		// attack tick (or the tick before the detection tick) is the one it attacks with.
		else if (needs(attackTick, Attack.MAGIC) || needs(detectionTick - 1, Attack.MAGIC))
		{
			add(detectionTick, Attack.RANGED, priority);
		}
		else
		{
			add(detectionTick, Attack.MAGIC, priority);
		}
	}

	private boolean needs(int tick, Attack attack)
	{
		return attacksAt(tick).containsKey(attack);
	}

	private Map<Attack, Integer> attacksAt(int tick)
	{
		return byTick.getOrDefault(tick, Collections.emptyMap());
	}

	/** Keeps the lowest priority number, the most urgent monster, per tick and attack. */
	private void add(int tick, Attack attack, int priority)
	{
		byTick.computeIfAbsent(tick, t -> new EnumMap<>(Attack.class)).merge(attack, priority, Math::min);
	}

	/** Ticks that have an attack, soonest first, mapped to the attacks on them. */
	Map<Integer, Map<Attack, Integer>> getByTick()
	{
		return Collections.unmodifiableMap(byTick);
	}

	/** The attack to pray against on {@code tick}: the one from the most urgent monster. */
	Attack bestAttackAt(int tick)
	{
		Attack best = null;
		int bestPriority = Integer.MAX_VALUE;
		for (Map.Entry<Attack, Integer> entry : attacksAt(tick).entrySet())
		{
			if (entry.getValue() < bestPriority)
			{
				best = entry.getKey();
				bestPriority = entry.getValue();
			}
		}
		return best;
	}

	/** The attack to pray against next, or {@code null} when none is coming. */
	Attack closestAttack()
	{
		for (Map.Entry<Integer, Map<Attack, Integer>> tick : byTick.entrySet())
		{
			if (!tick.getValue().isEmpty())
			{
				return bestAttackAt(tick.getKey());
			}
		}
		return null;
	}
}
