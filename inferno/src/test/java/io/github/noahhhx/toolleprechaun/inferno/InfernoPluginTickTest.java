package io.github.noahhhx.toolleprechaun.inferno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.NPCManager;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/** Drives the plugin's event handlers the way the client would, with a scripted scene. */
class InfernoPluginTickTest
{
	private final TestWorld world = new TestWorld();
	private final List<NPC> sceneNpcs = new ArrayList<>();
	private final WorldPoint player = TestWorld.tile(10, 10);

	@Mock
	private Client client;
	@Mock
	private ClientThread clientThread;
	@Mock
	private NPCManager npcManager;
	@Mock
	private OverlayManager overlayManager;
	@Mock
	private InfoBoxManager infoBoxManager;
	@Mock
	private ItemManager itemManager;
	@Mock(answer = Answers.CALLS_REAL_METHODS)
	private InfernoConfig config;
	@InjectMocks
	private InfernoPlugin plugin;

	@BeforeEach
	void setUp()
	{
		MockitoAnnotations.openMocks(this);

		final Player localPlayer = mock(Player.class);
		when(localPlayer.getWorldLocation()).thenReturn(player);
		when(client.getLocalPlayer()).thenReturn(localPlayer);
		when(client.getTopLevelWorldView()).thenReturn(world.view);
		when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
		when(world.view.getMapRegions()).thenReturn(new int[]{InfernoPlugin.INFERNO_REGION});
		world.setNpcs(sceneNpcs);

		doAnswer(invocation ->
		{
			((Runnable) invocation.getArgument(0)).run();
			return null;
		}).when(clientThread).invoke(any(Runnable.class));
	}

	private void gameState(GameState state)
	{
		final GameStateChanged event = new GameStateChanged();
		event.setGameState(state);
		plugin.onGameStateChanged(event);
	}

	private FakeNpc spawn(int npcId, int sceneX, int sceneY, int size)
	{
		final FakeNpc npc = new FakeNpc(npcId, sceneX, sceneY, size);
		sceneNpcs.add(npc.npc);
		plugin.onNpcSpawned(new NpcSpawned(npc.npc));
		return npc;
	}

	private void despawn(FakeNpc npc)
	{
		sceneNpcs.remove(npc.npc);
		plugin.onNpcDespawned(new NpcDespawned(npc.npc));
	}

	private void tick()
	{
		plugin.onGameTick(new GameTick());
	}

	private void chat(String message)
	{
		final ChatMessage event = new ChatMessage();
		event.setType(ChatMessageType.GAMEMESSAGE);
		event.setMessage(message);
		plugin.onChatMessage(event);
	}

	@Test
	void doesNothingOutsideTheInferno()
	{
		when(world.view.getMapRegions()).thenReturn(new int[]{12850});
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		tick();

		assertFalse(plugin.isInInferno());
		assertTrue(plugin.getInfernoNpcs().isEmpty());
	}

	@Test
	void entersAtWaveOneAndFollowsTheWaveMessages()
	{
		when(world.view.getMapRegions()).thenReturn(new int[]{12850});
		gameState(GameState.LOGGED_IN);
		when(world.view.getMapRegions()).thenReturn(new int[]{InfernoPlugin.INFERNO_REGION});
		gameState(GameState.LOGGED_IN);
		assertTrue(plugin.isInInferno());
		assertEquals(1, plugin.getCurrentWaveNumber());
		assertEquals(2, plugin.getNextWaveNumber());

		chat("Wave: 12");
		assertEquals(12, plugin.getCurrentWaveNumber());

		chat("Wave: <col=ff0000>13</col>");
		assertEquals(13, plugin.getCurrentWaveNumber());

		chat("Nothing to do with waves");
		assertEquals(13, plugin.getCurrentWaveNumber());
	}

	@Test
	void loggingBackInMidRunDoesNotClaimWaveOne()
	{
		gameState(GameState.LOGGED_IN);
		chat("Wave: 45");
		gameState(GameState.LOGIN_SCREEN);
		gameState(GameState.LOGGED_IN);

		assertTrue(plugin.isInInferno());
		assertEquals(InfernoPlugin.NO_WAVE, plugin.getCurrentWaveNumber());
	}

	@Test
	void switchedOnOutsideThenWalkingInStartsAtWaveOne()
	{
		when(world.view.getMapRegions()).thenReturn(new int[]{12850});
		plugin.startUp();
		when(world.view.getMapRegions()).thenReturn(new int[]{InfernoPlugin.INFERNO_REGION});
		gameState(GameState.LOGGED_IN);

		assertEquals(1, plugin.getCurrentWaveNumber());
	}

	@Test
	void onlyAMageSpawningDuringZukStartsTheSpawnTimer()
	{
		doReturn(true).when(config).spawnTimerInfobox();
		sceneNpcs.add(new FakeNpc(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7).npc);
		sceneNpcs.add(new FakeNpc(NpcID.INFERNO_MAGER_FINALWAVE, 20, 10, 4).npc);

		plugin.startUp();
		assertFalse(plugin.getSpawnTimer().isRunning(), "the mage was already there");

		spawn(NpcID.INFERNO_MAGER_FINALWAVE, 20, 20, 4);
		assertTrue(plugin.getSpawnTimer().isRunning());
	}

	@Test
	void aBlobSharesTheRangersPrayerEvenWhenItSpawnedFirst()
	{
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_SPLITTER, 10, 14, 3);
		spawn(NpcID.INFERNO_CREATURE_RANGER, 14, 10, 1);
		tick();

		assertEquals(TileSafety.RANGED, plugin.getSafeSpots().get(TestWorld.tile(10, 10)));
	}

	@Test
	void zuksTimerIsSetTheTickAfterTheShieldFirstMoves()
	{
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7);
		final FakeNpc shield = spawn(NpcID.INFERNO_MOVING_SAFESPOT, 40, 40, 1);
		tick();
		shield.moveTo(41, 40);
		tick();
		assertEquals(0, plugin.getInfernoNpcs().get(0).getTicksTillNextAttack());
		tick();
		assertEquals(12, plugin.getInfernoNpcs().get(0).getTicksTillNextAttack());
	}

	@Test
	void prayerForecastIsComputedInEveryPrayerDisplayMode()
	{
		for (PrayerDisplayMode mode : PrayerDisplayMode.values())
		{
			doReturn(mode).when(config).prayerDisplayMode();
			gameState(GameState.LOGIN_SCREEN);
			gameState(GameState.LOGGED_IN);
			sceneNpcs.clear();

			final FakeNpc mage = spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
			mage.animate(AnimationID.JALAKXIL_ATTACK_MAGIC);
			tick();

			assertEquals(Attack.MAGIC, plugin.getForecast().closestAttack(), mode.name());
		}
	}

	@Test
	void safespotsAreWorkedOutFromWhereMonstersStandThisTick()
	{
		gameState(GameState.LOGGED_IN);
		final FakeNpc melee = spawn(NpcID.INFERNO_CREATURE_MELEE, 20, 20, 1);
		tick();
		assertTrue(plugin.getSafeSpots().containsKey(TestWorld.tile(11, 10)));

		melee.moveTo(11, 10);
		tick();

		assertFalse(plugin.getSafeSpots().containsKey(TestWorld.tile(11, 10)), "the monster stands there now");
		assertTrue(plugin.getSafeSpots().containsKey(TestWorld.tile(12, 10)));
	}

	@Test
	void monstersThatCanReachNoOneLeaveWhiteSafeTiles()
	{
		gameState(GameState.LOGGED_IN);
		// Walled off from the player on every side.
		for (int i = 0; i < 40; i++)
		{
			world.block(i + 20, 19);
			world.block(i + 20, 21);
		}
		world.block(19, 20);
		world.block(21, 20);
		spawn(NpcID.INFERNO_CREATURE_MELEE, 20, 20, 1);
		tick();

		assertEquals(TileSafety.NONE, plugin.getSafeSpots().get(TestWorld.tile(10, 10)));
	}

	@Test
	void tilesNeedingAllThreePrayersAreMarkedAll()
	{
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_MAGER, 10, 12, 1);
		spawn(NpcID.INFERNO_CREATURE_MELEE, 11, 10, 1);
		spawn(NpcID.INFERNO_CREATURE_RANGER, 10, 14, 1);
		tick();

		assertEquals(TileSafety.ALL, plugin.getSafeSpots().get(TestWorld.tile(10, 10)));
	}

	@Test
	void anotherMonsterAddsItsPrayerToATile()
	{
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_RANGER, 10, 14, 1);
		tick();
		final TileSafety withRanger = plugin.getSafeSpots().get(TestWorld.tile(10, 10));

		spawn(NpcID.INFERNO_CREATURE_MAGER, 10, 12, 1);
		tick();
		assertEquals(TileSafety.RANGED, withRanger);
		assertEquals(TileSafety.RANGED_MAGIC, plugin.getSafeSpots().get(TestWorld.tile(10, 10)));
	}

	@Test
	void despawnedMonstersAreForgotten()
	{
		gameState(GameState.LOGGED_IN);
		final FakeNpc mage = spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		final FakeNpc nibbler = spawn(NpcID.INFERNO_NIBBLER, 25, 10, 1);
		assertEquals(2, plugin.getInfernoNpcs().size());

		despawn(mage);
		assertEquals(1, plugin.getInfernoNpcs().size());
		assertTrue(plugin.getInfernoNpcs().stream().noneMatch(npc -> npc.getNpc() == mage.npc));

		nibbler.animate(AnimationID.JALNIB_DEATH);
		final net.runelite.api.events.AnimationChanged changed = new net.runelite.api.events.AnimationChanged();
		changed.setActor(nibbler.npc);
		plugin.onAnimationChanged(changed);
		assertTrue(plugin.getInfernoNpcs().isEmpty());
	}

	@Test
	void everythingIsDroppedWhenLeavingTheInfernoOrLoggingOut()
	{
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		tick();
		assertFalse(plugin.getInfernoNpcs().isEmpty());

		gameState(GameState.LOGIN_SCREEN);
		assertTrue(plugin.getInfernoNpcs().isEmpty());
		assertFalse(plugin.isInInferno());
		assertEquals(InfernoPlugin.NO_WAVE, plugin.getCurrentWaveNumber());
		assertNull(plugin.getForecast().closestAttack());

		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		gameState(GameState.HOPPING);
		assertTrue(plugin.getInfernoNpcs().isEmpty());

		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		when(world.view.getMapRegions()).thenReturn(new int[]{12850});
		gameState(GameState.LOGGED_IN);
		assertTrue(plugin.getInfernoNpcs().isEmpty());
		assertFalse(plugin.isInInferno());
	}

	@Test
	void switchedOnInsideTheInfernoPicksUpTheMonstersAlreadyThere()
	{
		final FakeNpc mage = new FakeNpc(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		mage.animate(AnimationID.JALAKXIL_ATTACK_MAGIC);
		sceneNpcs.add(mage.npc);
		sceneNpcs.add(new FakeNpc(NpcID.INFERNO_CREATURE_MELEE, 25, 10, 1).npc);
		sceneNpcs.add(new FakeNpc(NpcID.TZHAAR_FIGHTCAVE_SWARM_BOSS_CLERIC, 30, 10, 1).npc);

		plugin.startUp();
		assertTrue(plugin.isInInferno());
		assertEquals(2, plugin.getInfernoNpcs().size());

		tick();
		assertEquals(Attack.MAGIC, plugin.getForecast().closestAttack());
	}

	@Test
	void switchedOnDuringZukKnowsItIsTheLastWave()
	{
		sceneNpcs.add(new FakeNpc(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7).npc);

		plugin.startUp();
		assertEquals(WaveTable.LAST_WAVE, plugin.getCurrentWaveNumber());
	}

	@Test
	void switchedOnInTheFinalPhaseDoesNotLoseTheHealersToZuk()
	{
		// The healers come first in the scene, and Zuk's own spawn must not undo what they set.
		sceneNpcs.add(new FakeNpc(NpcID.INFERNO_ZUK_HEALER, 28, 28, 1).npc);
		final FakeNpc zuk = new FakeNpc(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7);
		zuk.animate(AnimationID.ZUK_ATTACK);
		sceneNpcs.add(zuk.npc);

		plugin.startUp();
		tick();
		tick();
		tick();
		tick();
		tick();

		// In the final phase Zuk's cycle is 7 ticks once the healers have been there more than 3 ticks.
		final InfernoNpc zukTracked = plugin.getInfernoNpcs().stream()
			.filter(npc -> npc.getType() == MonsterType.ZUK).findFirst().get();
		assertEquals(7, zukTracked.getTicksTillNextAttack());
	}

	@Test
	void shuttingDownClearsTheState()
	{
		gameState(GameState.LOGGED_IN);
		spawn(NpcID.INFERNO_CREATURE_MAGER, 20, 10, 1);
		tick();

		plugin.shutDown();
		assertTrue(plugin.getInfernoNpcs().isEmpty());
		assertTrue(plugin.getSafeSpots().isEmpty());
		assertTrue(plugin.getObstacles().isEmpty());
		assertFalse(plugin.isInInferno());
	}

	@Test
	void zukShieldPredictionStartsFreshForEachAttempt()
	{
		doReturn(SafespotDisplayMode.INDIVIDUAL_TILES).when(config).safespotDisplayMode();
		doReturn(ZukShieldDisplayMode.PREDICT).when(config).safespotsZukShieldBeforeHealers();
		gameState(GameState.LOGGED_IN);

		final FakeNpc zuk = spawn(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7);
		zuk.animate(AnimationID.ZUK_ATTACK);
		final FakeNpc shield = spawn(NpcID.INFERNO_MOVING_SAFESPOT, 40, 40, 1);
		assertEquals(WaveTable.LAST_WAVE, plugin.getCurrentWaveNumber());

		// Waits, goes right and waits, goes back left and waits: both corners are known.
		final int[] route = {40, 40, 41, 42, 43, 44, 45, 45, 45, 44, 43, 42, 41, 40, 40, 40, 41, 42};
		for (int x : route)
		{
			shield.moveTo(x, 40);
			tick();
		}
		assertTrue(plugin.getSafeSpots().containsValue(TileSafety.ZUK_SHIELD_PREDICTION));

		despawn(zuk);
		despawn(shield);
		final FakeNpc nextZuk = spawn(NpcID.INFERNO_TZKALZUK_PLACEHOLDER, 30, 30, 7);
		nextZuk.animate(AnimationID.ZUK_ATTACK);
		final FakeNpc nextShield = spawn(NpcID.INFERNO_MOVING_SAFESPOT, 42, 40, 1);
		nextShield.moveTo(42, 40);
		tick();
		nextShield.moveTo(43, 40);
		tick();

		assertFalse(plugin.getSafeSpots().containsValue(TileSafety.ZUK_SHIELD_PREDICTION));
	}
}
