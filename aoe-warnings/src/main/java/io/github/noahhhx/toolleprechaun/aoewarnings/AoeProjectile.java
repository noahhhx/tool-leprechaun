/*
 * Copyright (c) 2018, Adam <Adam@sigterm.info>
 * Modified by farhan1666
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

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.gameval.SpotanimID;

public enum AoeProjectile
{
	LIZARDMAN_SHAMAN(SpotanimID.LIZARDSHAMAN_SPIT_ACID, 5, true, WarningSource.SHAMANS, Zone.ANYWHERE),
	CRAZY_ARCHAEOLOGIST(SpotanimID.CRAZY_ARCHAEOLOGIST_BOOK_SPECIAL, 3, true, WarningSource.ARCHAEOLOGIST, Zone.ANYWHERE),
	ICE_DEMON_RANGED(SpotanimID.RAIDS_ICEDEMON_ICEBALL_TRAVEL, 3, true, WarningSource.ICE_DEMON, Zone.ANYWHERE),
	ICE_DEMON_ICE_BARRAGE(SpotanimID.ICE_BURST_TRAVEL, 3, true, WarningSource.ICE_DEMON, Zone.RAIDS),
	VASA_AWAKEN(SpotanimID.RAIDS_VASANISTIRIO_MAGIC_TRAVEL, 3, true, WarningSource.VASA, Zone.ANYWHERE),
	VASA_RANGED(SpotanimID.RAIDS_VASANISTIRIO_RANGE_TRAVEL, 3, false, WarningSource.VASA, Zone.ANYWHERE),
	TEKTON_METEOR(SpotanimID.WILD_FALLOFF_METEOR_FLYING, 3, true, WarningSource.TEKTON, Zone.RAIDS),

	VORKATH_BOMB(SpotanimID.VORKATH_AREA_TRAVEL, 3, true, WarningSource.VORKATH_BOMBS, Zone.ANYWHERE),
	VORKATH_POISON_POOL(SpotanimID.VORKATH_ACID_TRAVEL, 1, false, WarningSource.VORKATH_POOLS, Zone.ANYWHERE),
	VORKATH_SPAWN(SpotanimID.VORKATH_SPAWN_TRAVEL, 1, false, WarningSource.VORKATH_SPAWN, Zone.ANYWHERE),
	VORKATH_TICK_FIRE(SpotanimID.VORKATH_AREA_SMALL_TRAVEL, 1, false, WarningSource.VORKATH_FIRES, Zone.ANYWHERE),

	GALVEK_MINE(SpotanimID.GALVEK_FIRE_PROJ, 3, true, WarningSource.GALVEK, Zone.ANYWHERE),
	GALVEK_BOMB(SpotanimID.GALVEK_AREA_TRAVEL, 3, true, WarningSource.GALVEK, Zone.ANYWHERE),

	DAWN_FREEZE(SpotanimID.GARGBOSS_STUN_RANGED_PROJECTILE, 3, true, WarningSource.GARGOYLE_BOSS, Zone.GROTESQUE_GUARDIANS),
	DUSK_CEILING(SpotanimID.GG_FALLING_PROJECTILE, 3, true, WarningSource.GARGOYLE_BOSS, Zone.GROTESQUE_GUARDIANS),
	VERZIK_P1_ROCKS(SpotanimID.GG_FALLING_PROJECTILE, 1, true, WarningSource.VERZIK, Zone.VERZIK),
	VERZIK_PURPLE_SPAWN(SpotanimID.VERZIK_PHASE2_SPAWN_ARMOUREDTANK_PROJ, 3, true, WarningSource.VERZIK, Zone.ANYWHERE),

	CHAOS_FANATIC(SpotanimID.CHAOSELEMENTAL_SPOTANIM_MADNESS_TRAVEL, 1, true, WarningSource.CHAOS_FANATIC, Zone.ANYWHERE),
	CORPOREAL_BEAST(SpotanimID.CORP_SPIRIT_BEAST_MID_PROJ, 1, true, WarningSource.CORP, Zone.ANYWHERE),
	CORPOREAL_BEAST_DARK_CORE(SpotanimID.DARK_CORE_JUMP, 3, true, WarningSource.CORP, Zone.ANYWHERE),

	OLM_FALLING_CRYSTAL(SpotanimID.OLM_CRYSTALROCK_FALLING, 3, true, WarningSource.OLM, Zone.ANYWHERE),
	OLM_BURNING(SpotanimID.OLM_BURNWITHME_TRAVEL, 1, false, WarningSource.OLM, Zone.ANYWHERE),
	OLM_FALLING_CRYSTAL_TRAIL(SpotanimID.OLM_CRYSTAL_BOMB_TRAVEL, 1, false, WarningSource.OLM, Zone.ANYWHERE),
	OLM_ACID_TRAIL(SpotanimID.OLM_ACID_SPIT, 1, false, WarningSource.OLM, Zone.ANYWHERE),
	OLM_FIRE_LINE(SpotanimID.OLM_FIREWALL_TRAVEL, 1, false, WarningSource.OLM, Zone.ANYWHERE),

	XARPUS_POISON(SpotanimID.TOB_XARPUS_ACIDSPIT, 1, true, WarningSource.XARPUS, Zone.ANYWHERE),
	ADDY_DRAG_POISON(SpotanimID.ADAMANT_DRAGON_POISONBALL, 1, true, WarningSource.ADDY_DRAGS, Zone.ANYWHERE),
	DRAKE_BREATH(SpotanimID.DRAKE_BURN_PROJ, 1, true, WarningSource.DRAKES, Zone.ANYWHERE),
	CERB_FIRE(SpotanimID.CERBERUS_SPECIAL_ATTACK_FLAME, 2, true, WarningSource.CERBERUS, Zone.ANYWHERE),
	DEMONIC_GORILLA_BOULDER(SpotanimID.MYARM_ROCK_ROC_TRAVEL, 1, true, WarningSource.DEMONIC_GORILLA, Zone.ANYWHERE),

	HYDRA_POISON(SpotanimID.HYDRABOSS_POOLS_PROJ, 3, true, WarningSource.HYDRA, Zone.ANYWHERE),
	ZEBAK_ACID(SpotanimID.ZEBAK_VOMIT_PROJECTILE0, 1, true, WarningSource.ZEBAK, Zone.ANYWHERE),
	ZEBAK_JUGS(SpotanimID.ZEBAK_WATERJUG_TRAVEL, 1, true, Mark.HELPFUL, WarningSource.ZEBAK, Zone.ANYWHERE),
	ZEBAK_COVER_ROCKS(SpotanimID.ZEBAK_SAFESPOT_TRAVEL, 1, true, Mark.HELPFUL, WarningSource.ZEBAK, Zone.ANYWHERE),
	BABA_COFFIN_BLAST(SpotanimID.TOA_BABA_SKULL_PROJ, 1, false, WarningSource.BABA, Zone.ANYWHERE),
	ZALCANO_FIRE(SpotanimID.ZALCANO_FIRE_ATTACK, 3, true, WarningSource.ZALCANO, Zone.ANYWHERE),
	MAD_ANGEL_BALL_OF_LIGHT(SpotanimID.VFX_MAD_ANGEL_ATTACK_BOMB_THROW_PROJECTILE, 1, true, Mark.HELPFUL, WarningSource.MAD_ANGEL, Zone.ANYWHERE),
	BORK_FIRE_BOMB(SpotanimID.VFX_SMORK_NAPALM_FIRE_PROJANIM01, 3, true, WarningSource.FRACTURED_ARCHIVE, Zone.ANYWHERE),
	DREADNOTH_BLOOD_1(SpotanimID.VFX_DREADNOTH_RANGED_PROJ02, 1, true, WarningSource.FRACTURED_ARCHIVE, Zone.ANYWHERE),
	DREADNOTH_BLOOD_2(SpotanimID.VFX_DREADNOTH_RANGED_PROJ01, 1, true, WarningSource.FRACTURED_ARCHIVE, Zone.ANYWHERE),
	MOIA_INFECT(SpotanimID.MOIA_INFECT_ATTACK_PROJANIM, 1, true, WarningSource.FRACTURED_ARCHIVE, Zone.ANYWHERE),

	// Unconfirmed: weak or no evidence for the ID or size, check in game with the ID logger
	BABA_ROLLING_BOULDER(SpotanimID.TOA_BABA_BALLS_TRAVEL, 1, false, WarningSource.BABA, Zone.ANYWHERE),
	HYDRA_LIGHTNING(SpotanimID.HYDRABOSS_LIGHTNING_TRAVEL, 1, false, WarningSource.HYDRA, Zone.ANYWHERE),
	HYDRA_FIRE(SpotanimID.HYDRABOSS_FIRE_TRAVEL, 1, false, WarningSource.HYDRA, Zone.ANYWHERE),
	ARAXXOR_ACID(SpotanimID.ARAXXOR_POOLS_PROJ, 1, true, WarningSource.ARAXXOR, Zone.ANYWHERE),
	AMOXLIATL_ICE_BLOCK(SpotanimID.VFX_AMOXLIATL_ICE_BLOCK_PROJECTILE_01, 1, true, Mark.HELPFUL, WarningSource.AMOXLIATL, Zone.ANYWHERE),
	MAGGOT_KING_BIG_CARRION(SpotanimID.MAGGOT_KING_BLOOD_PROJECTILE_BIG, 3, true, WarningSource.MAGGOT_KING, Zone.ANYWHERE),
	MAGGOT_KING_SMALL_CARRION(SpotanimID.MAGGOT_KING_BLOOD_PROJECTILE_SMALL, 1, true, WarningSource.MAGGOT_KING, Zone.ANYWHERE),
	MAGGOT_KING_POISON_SPIT(SpotanimID.MAGGOT_KING_POISON_PROJECTILE, 3, true, WarningSource.MAGGOT_KING, Zone.ANYWHERE),
	YAMA_METEOR_1(SpotanimID.VFX_YAMA_METEOR_PROJECTILE_01, 5, true, WarningSource.YAMA, Zone.ANYWHERE),
	YAMA_METEOR_2(SpotanimID.VFX_YAMA_METEOR_PROJECTILE_02, 5, true, WarningSource.YAMA, Zone.ANYWHERE),
	YAMA_METEOR_3(SpotanimID.VFX_YAMA_METEOR_PROJECTILE_03, 5, true, WarningSource.YAMA, Zone.ANYWHERE);

	private static final Set<Integer> IDS = Arrays.stream(values()).map(p -> p.id).collect(Collectors.toUnmodifiableSet());

	private final int id;
	private final int size;
	private final boolean timer;
	private final Mark mark;
	private final WarningSource source;
	private final Zone zone;

	AoeProjectile(int id, int size, boolean timer, WarningSource source, Zone zone)
	{
		this(id, size, timer, Mark.DANGER, source, zone);
	}

	AoeProjectile(int id, int size, boolean timer, Mark mark, WarningSource source, Zone zone)
	{
		this.id = id;
		this.size = size;
		this.timer = timer;
		this.mark = mark;
		this.source = source;
		this.zone = zone;
	}

	public int getId()
	{
		return id;
	}

	public Zone getZone()
	{
		return zone;
	}

	public int getSize()
	{
		return size;
	}

	public boolean hasTimer()
	{
		return timer;
	}

	public Mark getMark()
	{
		return mark;
	}

	public WarningSource getSource()
	{
		return source;
	}

	/** Dreadnoth throws the same projectiles at the floor and at players; only the floor ones can be dodged. */
	public boolean isGroundOnly()
	{
		return this == DREADNOTH_BLOOD_1 || this == DREADNOTH_BLOOD_2;
	}

	public static boolean isKnown(int id)
	{
		return IDS.contains(id);
	}

	public static Optional<AoeProjectile> find(int id, int[] mapRegions, boolean inRaid)
	{
		for (AoeProjectile projectile : values())
		{
			if (projectile.id == id && projectile.zone.accepts(mapRegions, inRaid))
			{
				return Optional.of(projectile);
			}
		}
		return Optional.empty();
	}
}
