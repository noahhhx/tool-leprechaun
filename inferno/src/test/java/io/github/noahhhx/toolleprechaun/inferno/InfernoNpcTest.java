package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Prayer;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InfernoNpcTest
{
	private final TestWorld world = new TestWorld();
	private final Client client = mock(Client.class);
	private final WorldPoint player = TestWorld.tile(10, 10);

	@BeforeEach
	void setUp()
	{
		final Player localPlayer = mock(Player.class);
		when(localPlayer.getWorldLocation()).thenReturn(player);
		when(client.getLocalPlayer()).thenReturn(localPlayer);
		when(client.getTopLevelWorldView()).thenReturn(world.view);
	}

	private void tick(InfernoNpc npc)
	{
		npc.gameTick(client, player, false, 0);
	}

	private void assertCycle(Attack attack, int ticks, InfernoNpc npc)
	{
		assertEquals(attack, npc.getNextAttack());
		assertEquals(ticks, npc.getTicksTillNextAttack());
	}

	@Test
	void jadPredictsFromItsAnimationThenCountsDown()
	{
		final FakeNpc jad = new FakeNpc(NpcID.INFERNO_JAD, 30, 10, 3);
		final InfernoNpc tracked = new InfernoNpc(jad.npc, MonsterType.JAD);

		tick(tracked);
		assertCycle(Attack.UNKNOWN, 0, tracked);

		jad.animate(AnimationID.JALTOKJAD_ATTACK_MAGIC);
		tick(tracked);
		assertCycle(Attack.MAGIC, 3, tracked);
		tick(tracked);
		assertCycle(Attack.MAGIC, 2, tracked);
		tick(tracked);
		assertCycle(Attack.MAGIC, 1, tracked);
	}

	@Test
	void jadFallsBackToItsEightTickCycleWhenTheAttackLands()
	{
		final FakeNpc jad = new FakeNpc(NpcID.INFERNO_JAD, 30, 10, 3);
		final InfernoNpc tracked = new InfernoNpc(jad.npc, MonsterType.JAD);

		jad.animate(AnimationID.JALTOKJAD_ATTACK_RANGED);
		for (int i = 0; i < 4; i++)
		{
			tick(tracked);
		}
		assertCycle(Attack.UNKNOWN, 8, tracked);
	}

	@Test
	void jadAnimationThatLingersDoesNotRestartTheCycle()
	{
		final FakeNpc jad = new FakeNpc(NpcID.INFERNO_JAD, 30, 10, 3);
		final InfernoNpc tracked = new InfernoNpc(jad.npc, MonsterType.JAD);

		jad.animate(AnimationID.JALTOKJAD_ATTACK_MAGIC);
		for (int i = 0; i < 5; i++)
		{
			tick(tracked);
		}
		assertCycle(Attack.UNKNOWN, 7, tracked);
	}

	@Test
	void jadStartsANewCycleWhenItChangesAttack()
	{
		final FakeNpc jad = new FakeNpc(NpcID.INFERNO_JAD, 30, 10, 3);
		final InfernoNpc tracked = new InfernoNpc(jad.npc, MonsterType.JAD);

		jad.animate(AnimationID.JALTOKJAD_ATTACK_MAGIC);
		tick(tracked);
		tick(tracked);
		jad.animate(AnimationID.JALTOKJAD_ATTACK_RANGED);
		tick(tracked);
		assertCycle(Attack.RANGED, 3, tracked);
	}

	@Test
	void jadIgnoresAnimationsThatAreNotAttacks()
	{
		final FakeNpc jad = new FakeNpc(NpcID.INFERNO_JAD, 30, 10, 3);
		final InfernoNpc tracked = new InfernoNpc(jad.npc, MonsterType.JAD);

		jad.animate(AnimationID.JALIMKOT_ATTACK);
		tick(tracked);
		assertCycle(Attack.UNKNOWN, 0, tracked);
	}

	private void pray(Prayer prayer)
	{
		when(client.getVarbitValue(prayer.getVarbit())).thenReturn(1);
	}

	@Test
	void blobAttacksWithMagicWhenYouPrayRanged()
	{
		pray(Prayer.PROTECT_FROM_MISSILES);
		final InfernoNpc blob = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_SPLITTER, 20, 10, 3).npc, MonsterType.BLOB);
		tick(blob);
		assertCycle(Attack.MAGIC, 3, blob);
	}

	@Test
	void blobAttacksWithRangedWhenYouPrayMagic()
	{
		pray(Prayer.PROTECT_FROM_MAGIC);
		final InfernoNpc blob = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_SPLITTER, 20, 10, 3).npc, MonsterType.BLOB);
		tick(blob);
		assertCycle(Attack.RANGED, 3, blob);
	}

	@Test
	void blobIsUnpredictableWhenYouPrayNeither()
	{
		final InfernoNpc blob = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_SPLITTER, 20, 10, 3).npc, MonsterType.BLOB);
		tick(blob);
		assertCycle(Attack.UNKNOWN, 3, blob);
	}

	@Test
	void blobTooFarAwayDoesNotDetectPrayer()
	{
		pray(Prayer.PROTECT_FROM_MISSILES);
		final InfernoNpc blob = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_SPLITTER, 60, 10, 3).npc, MonsterType.BLOB);
		tick(blob);
		assertCycle(Attack.UNKNOWN, 3, blob);
	}

	@Test
	void blobWithoutLineOfSightDoesNotStartACycle()
	{
		for (int x = 0; x < TestWorld.SIZE; x++)
		{
			world.flags[x][10] |= net.runelite.api.CollisionDataFlag.BLOCK_LINE_OF_SIGHT_FULL;
		}
		final InfernoNpc blob = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_SPLITTER, 20, 14, 3).npc, MonsterType.BLOB);
		tick(blob);
		assertCycle(Attack.UNKNOWN, 0, blob);
	}

	@Test
	void zukStartsATenTickCycleOnItsAttackAnimation()
	{
		final FakeNpc zuk = new FakeNpc(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7);
		final InfernoNpc tracked = new InfernoNpc(zuk.npc, MonsterType.ZUK);

		tick(tracked);
		assertCycle(Attack.UNKNOWN, 0, tracked);

		zuk.animate(AnimationID.ZUK_ATTACK);
		tick(tracked);
		assertCycle(Attack.UNKNOWN, 10, tracked);
	}

	@Test
	void zukInTheFinalPhaseWaitsForTheHealersBeforeStartingItsSevenTickCycle()
	{
		final FakeNpc zuk = new FakeNpc(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7);
		final InfernoNpc tracked = new InfernoNpc(zuk.npc, MonsterType.ZUK);

		zuk.animate(AnimationID.ZUK_ATTACK);
		tracked.gameTick(client, player, true, 3);
		assertCycle(Attack.UNKNOWN, 0, tracked);
		tracked.gameTick(client, player, true, 4);
		assertCycle(Attack.UNKNOWN, 7, tracked);
	}

	@Test
	void meleeMonsterStartsItsCycleOnTheAttackAnimationAndRestartsWhenDigging()
	{
		final FakeNpc melee = new FakeNpc(NpcID.INFERNO_CREATURE_MELEE, 20, 10, 4);
		final InfernoNpc tracked = new InfernoNpc(melee.npc, MonsterType.MELEE);

		melee.animate(AnimationID.JALIMKOT_ATTACK);
		tick(tracked);
		assertCycle(Attack.MELEE, 4, tracked);

		melee.animate(AnimationID.JALIMKOT_DIGDOWN);
		for (int i = 0; i < 4; i++)
		{
			tick(tracked);
		}
		assertCycle(Attack.MELEE, 12, tracked);
	}

	@Test
	void batNeedsToBeAbleToReachYouAndIgnoresItsReadyAnimation()
	{
		final FakeNpc bat = new FakeNpc(NpcID.INFERNO_CREATURE_HARPIE, 12, 10, 2);
		final InfernoNpc tracked = new InfernoNpc(bat.npc, MonsterType.BAT);

		bat.animate(AnimationID.JALMEJRAH_READY);
		tick(tracked);
		assertCycle(Attack.RANGED, 0, tracked);

		bat.animate(AnimationID.JALMEJRAH_ATTACK);
		tick(tracked);
		assertCycle(Attack.RANGED, 3, tracked);

		final FakeNpc farBat = new FakeNpc(NpcID.INFERNO_CREATURE_HARPIE, 30, 10, 2);
		final InfernoNpc farTracked = new InfernoNpc(farBat.npc, MonsterType.BAT);
		farBat.animate(AnimationID.JALMEJRAH_ATTACK);
		tick(farTracked);
		assertCycle(Attack.RANGED, 0, farTracked);
	}

	@Test
	void idleTicksCountUpAndAnAttackResetsThem()
	{
		final FakeNpc melee = new FakeNpc(NpcID.INFERNO_CREATURE_MELEE, 20, 10, 1);
		final InfernoNpc tracked = new InfernoNpc(melee.npc, MonsterType.MELEE);

		tick(tracked);
		tick(tracked);
		assertEquals(2, tracked.getIdleTicks());

		melee.animate(AnimationID.JALIMKOT_ATTACK);
		tick(tracked);
		assertEquals(0, tracked.getIdleTicks());
	}

	private InfernoNpc meleeAt(int sceneX, int sceneY)
	{
		return new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_MELEE, sceneX, sceneY, 1).npc, MonsterType.MELEE);
	}

	@Test
	void adjacentMeleeMonsterCanAttack()
	{
		assertEquals(InfernoNpc.Reach.CAN_ATTACK, meleeAt(11, 10).reach(world.view, player, Collections.emptySet()));
	}

	@Test
	void meleeMonsterThatCanWalkToYouCanMoveToAttack()
	{
		assertEquals(InfernoNpc.Reach.CAN_MOVE_TO_ATTACK, meleeAt(14, 10).reach(world.view, player, Collections.emptySet()));
	}

	@Test
	void meleeMonsterBehindAnObstacleIsSafe()
	{
		final Set<WorldPoint> obstacles = new HashSet<>();
		obstacles.add(TestWorld.tile(13, 10));
		assertEquals(InfernoNpc.Reach.SAFE, meleeAt(14, 10).reach(world.view, player, obstacles));
	}

	@Test
	void meleeMonsterBehindAWallIsSafe()
	{
		world.block(13, 10);
		assertEquals(InfernoNpc.Reach.SAFE, meleeAt(14, 10).reach(world.view, player, Collections.emptySet()));
	}

	@Test
	void rangedMonsterInRangeCanAttackFromAfar()
	{
		final InfernoNpc ranger = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_RANGER, 25, 10, 3).npc, MonsterType.RANGER);
		assertEquals(InfernoNpc.Reach.CAN_ATTACK, ranger.reach(world.view, player, Collections.emptySet()));
	}

	@Test
	void monsterWithoutLineOfSightMustMoveToAttack()
	{
		for (int x = 0; x < TestWorld.SIZE; x++)
		{
			world.flags[x][12] |= net.runelite.api.CollisionDataFlag.BLOCK_LINE_OF_SIGHT_FULL;
		}
		final InfernoNpc ranger = new InfernoNpc(new FakeNpc(NpcID.INFERNO_CREATURE_RANGER, 25, 14, 1).npc, MonsterType.RANGER);
		assertEquals(InfernoNpc.Reach.CAN_MOVE_TO_ATTACK, ranger.reach(world.view, player, Collections.emptySet()));
	}

	@Test
	void reachIsRecomputedEachTick()
	{
		final FakeNpc melee = new FakeNpc(NpcID.INFERNO_CREATURE_MELEE, 14, 10, 1);
		final InfernoNpc tracked = new InfernoNpc(melee.npc, MonsterType.MELEE);

		assertEquals(InfernoNpc.Reach.CAN_MOVE_TO_ATTACK, tracked.reach(world.view, player, Collections.emptySet()));
		melee.moveTo(11, 10);
		tick(tracked);
		assertEquals(InfernoNpc.Reach.CAN_ATTACK, tracked.reach(world.view, player, Collections.emptySet()));
	}
}
