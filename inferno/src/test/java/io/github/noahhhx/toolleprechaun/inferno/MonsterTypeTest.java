package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import net.runelite.api.gameval.NpcID;
import org.junit.jupiter.api.Test;

class MonsterTypeTest
{
	@Test
	void everyInfernoNpcIdMapsToItsType()
	{
		assertEquals(MonsterType.NIBBLER, MonsterType.fromNpcId(NpcID.INFERNO_NIBBLER));
		assertEquals(MonsterType.BAT, MonsterType.fromNpcId(NpcID.INFERNO_CREATURE_HARPIE));
		assertEquals(MonsterType.BLOB, MonsterType.fromNpcId(NpcID.INFERNO_CREATURE_SPLITTER));
		assertEquals(MonsterType.MELEE, MonsterType.fromNpcId(NpcID.INFERNO_CREATURE_MELEE));
		assertEquals(MonsterType.RANGER, MonsterType.fromNpcId(NpcID.INFERNO_CREATURE_RANGER));
		assertEquals(MonsterType.RANGER, MonsterType.fromNpcId(NpcID.INFERNO_RANGER_FINALWAVE));
		assertEquals(MonsterType.MAGE, MonsterType.fromNpcId(NpcID.INFERNO_CREATURE_MAGER));
		assertEquals(MonsterType.MAGE, MonsterType.fromNpcId(NpcID.INFERNO_MAGER_FINALWAVE));
		assertEquals(MonsterType.JAD, MonsterType.fromNpcId(NpcID.INFERNO_JAD));
		assertEquals(MonsterType.JAD, MonsterType.fromNpcId(NpcID.INFERNO_JAD_FINALWAVE));
		assertEquals(MonsterType.JAD, MonsterType.fromNpcId(NpcID.JAD_CHALLENGE_JAD));
		assertEquals(MonsterType.ZUK, MonsterType.fromNpcId(NpcID.INFERNO_TZKALZUK_PLACEHOLDER));
		assertEquals(MonsterType.HEALER_ZUK, MonsterType.fromNpcId(NpcID.INFERNO_ZUK_HEALER));
	}

	@Test
	void jadHealersIncludeTheJadChallengeOne()
	{
		assertEquals(MonsterType.HEALER_JAD, MonsterType.fromNpcId(NpcID.INFERNO_JAD_HEALER));
		assertEquals(MonsterType.HEALER_JAD, MonsterType.fromNpcId(NpcID.INFERNO_JAD_HEALER_FINALWAVE));
		assertEquals(MonsterType.HEALER_JAD, MonsterType.fromNpcId(NpcID.JAD_CHALLENGE_HEALER));
	}

	@Test
	void theZukShieldAndOtherNpcsAreNotMonsters()
	{
		assertNull(MonsterType.fromNpcId(NpcID.INFERNO_MOVING_SAFESPOT));
		assertNull(MonsterType.fromNpcId(NpcID.TZHAAR_FIGHTCAVE_SWARM_BOSS_CLERIC));
		assertNull(MonsterType.fromNpcId(-1));
	}

	@Test
	void settingsFollowTheMonster()
	{
		final InfernoConfig config = mock(InfernoConfig.class);
		when(config.prayerBat()).thenReturn(true);
		when(config.ticksOnNpcMeleer()).thenReturn(true);
		when(config.safespotsRanger()).thenReturn(true);
		when(config.indicateNpcPositionBlob()).thenReturn(true);

		assertTrue(MonsterType.BAT.prayerHelper(config));
		assertFalse(MonsterType.BLOB.prayerHelper(config));
		assertTrue(MonsterType.MELEE.ticksOnNpc(config));
		assertFalse(MonsterType.MAGE.ticksOnNpc(config));
		assertTrue(MonsterType.RANGER.safespots(config));
		assertFalse(MonsterType.NIBBLER.safespots(config));
		assertTrue(MonsterType.BLOB.mainTile(config));
		assertFalse(MonsterType.JAD.mainTile(config));
	}

	@Test
	void meleeMonstersNeedToBeNextToYouAndTheRestAreInRange()
	{
		final net.runelite.api.coords.WorldPoint target = TestWorld.tile(10, 10);
		assertTrue(MonsterType.MELEE.inRange(TestWorld.area(11, 10, 1), target));
		assertFalse(MonsterType.MELEE.inRange(TestWorld.area(12, 10, 1), target));
		assertFalse(MonsterType.MELEE.inRange(TestWorld.area(11, 11, 1), target));
		assertTrue(MonsterType.BAT.inRange(TestWorld.area(14, 10, 1), target));
		assertFalse(MonsterType.BAT.inRange(TestWorld.area(15, 10, 1), target));
	}
}
