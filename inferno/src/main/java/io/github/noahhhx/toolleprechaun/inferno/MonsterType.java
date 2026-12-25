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
import java.util.Map;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.NpcID;

enum MonsterType
{
	NIBBLER(Attack.MELEE, 4, 99, 100, off(), off(), off(), off(),
		NpcID.INFERNO_NIBBLER),
	BAT(Attack.RANGED, 3, 4, 7,
		InfernoConfig::prayerBat, InfernoConfig::ticksOnNpcBat,
		InfernoConfig::safespotsBat, InfernoConfig::indicateNpcPositionBat,
		NpcID.INFERNO_CREATURE_HARPIE),
	BLOB(Attack.UNKNOWN, 6, 15, 4,
		InfernoConfig::prayerBlob, InfernoConfig::ticksOnNpcBlob,
		InfernoConfig::safespotsBlob, InfernoConfig::indicateNpcPositionBlob,
		NpcID.INFERNO_CREATURE_SPLITTER),
	MELEE(Attack.MELEE, 4, 1, 3,
		InfernoConfig::prayerMeleer, InfernoConfig::ticksOnNpcMeleer,
		InfernoConfig::safespotsMeleer, InfernoConfig::indicateNpcPositionMeleer,
		NpcID.INFERNO_CREATURE_MELEE),
	RANGER(Attack.RANGED, 4, 98, 2,
		InfernoConfig::prayerRanger, InfernoConfig::ticksOnNpcRanger,
		InfernoConfig::safespotsRanger, InfernoConfig::indicateNpcPositionRanger,
		NpcID.INFERNO_CREATURE_RANGER, NpcID.INFERNO_RANGER_FINALWAVE),
	MAGE(Attack.MAGIC, 4, 98, 1,
		InfernoConfig::prayerMage, InfernoConfig::ticksOnNpcMage,
		InfernoConfig::safespotsMage, InfernoConfig::indicateNpcPositionMage,
		NpcID.INFERNO_CREATURE_MAGER, NpcID.INFERNO_MAGER_FINALWAVE),
	JAD(Attack.UNKNOWN, 3, 99, 0,
		InfernoConfig::prayerJad, InfernoConfig::ticksOnNpcJad,
		InfernoConfig::safespotsJad, off(),
		NpcID.INFERNO_JAD, NpcID.INFERNO_JAD_FINALWAVE, NpcID.JAD_CHALLENGE_JAD),
	HEALER_JAD(Attack.MELEE, 4, 1, 6,
		InfernoConfig::prayerHealerJad, InfernoConfig::ticksOnNpcHealerJad,
		InfernoConfig::safespotsHealerJad, off(),
		NpcID.INFERNO_JAD_HEALER, NpcID.INFERNO_JAD_HEALER_FINALWAVE, NpcID.JAD_CHALLENGE_HEALER),
	ZUK(Attack.UNKNOWN, 10, 99, 99, off(), InfernoConfig::ticksOnNpcZuk, off(), off(),
		NpcID.INFERNO_TZKALZUK_PLACEHOLDER),
	HEALER_ZUK(Attack.UNKNOWN, -1, 99, 100, off(), off(), off(), off(),
		NpcID.INFERNO_ZUK_HEALER);

	private static final Map<Integer, MonsterType> BY_NPC_ID = new HashMap<>();

	static
	{
		for (MonsterType type : values())
		{
			for (int npcId : type.npcIds)
			{
				BY_NPC_ID.put(npcId, type);
			}
		}
	}

	@Getter(AccessLevel.PACKAGE)
	private final Attack defaultAttack;
	@Getter(AccessLevel.PACKAGE)
	private final int ticksAfterAnimation;
	@Getter(AccessLevel.PACKAGE)
	private final int range;
	/** Lower is more urgent when two attacks land on the same tick. */
	@Getter(AccessLevel.PACKAGE)
	private final int priority;
	private final Predicate<InfernoConfig> prayerHelper;
	private final Predicate<InfernoConfig> ticksOnNpc;
	private final Predicate<InfernoConfig> safespots;
	private final Predicate<InfernoConfig> mainTile;
	private final int[] npcIds;

	MonsterType(Attack defaultAttack, int ticksAfterAnimation, int range, int priority,
		Predicate<InfernoConfig> prayerHelper, Predicate<InfernoConfig> ticksOnNpc,
		Predicate<InfernoConfig> safespots, Predicate<InfernoConfig> mainTile, int... npcIds)
	{
		this.defaultAttack = defaultAttack;
		this.ticksAfterAnimation = ticksAfterAnimation;
		this.range = range;
		this.priority = priority;
		this.prayerHelper = prayerHelper;
		this.ticksOnNpc = ticksOnNpc;
		this.safespots = safespots;
		this.mainTile = mainTile;
		this.npcIds = npcIds;
	}

	private static Predicate<InfernoConfig> off()
	{
		return config -> false;
	}

	static MonsterType fromNpcId(int npcId)
	{
		return BY_NPC_ID.get(npcId);
	}

	boolean prayerHelper(InfernoConfig config)
	{
		return prayerHelper.test(config);
	}

	boolean ticksOnNpc(InfernoConfig config)
	{
		return ticksOnNpc.test(config);
	}

	boolean safespots(InfernoConfig config)
	{
		return safespots.test(config);
	}

	boolean mainTile(InfernoConfig config)
	{
		return mainTile.test(config);
	}

	/** Whether this monster could hit {@code target} from where it stands, ignoring line of sight. */
	boolean inRange(WorldArea from, WorldPoint target)
	{
		return defaultAttack == Attack.MELEE
			? from.isInMeleeDistance(target)
			: from.distanceTo(target) <= range;
	}
}
