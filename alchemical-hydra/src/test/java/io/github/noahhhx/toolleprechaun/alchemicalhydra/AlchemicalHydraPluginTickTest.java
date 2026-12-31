package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.runelite.api.Animation;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.DynamicObject;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.ui.overlay.OverlayManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/** Drives the plugin's event handlers the way the client would, with a scripted room. */
class AlchemicalHydraPluginTickTest
{
	private final List<NPC> sceneNpcs = new ArrayList<>();
	private final WorldView worldView = mock(WorldView.class);
	private int gameCycle = 100;
	private int tickCount = 1;
	private int[] regions = {AlchemicalHydraPlugin.FOUNTAIN_REGION};
	private GameState gameState = GameState.LOGGED_IN;
	private boolean instance = true;

	@Mock
	private Client client;
	@Mock
	private ClientThread clientThread;
	@Mock
	private OverlayManager overlayManager;
	@Mock
	private SceneOverlay sceneOverlay;
	@Mock
	private AttackOverlay attackOverlay;
	@Mock
	private PrayerOverlay prayerOverlay;
	@InjectMocks
	private AlchemicalHydraPlugin plugin;

	@BeforeEach
	@SuppressWarnings({"unchecked", "rawtypes"})
	void setUp()
	{
		MockitoAnnotations.openMocks(this);

		when(client.getTopLevelWorldView()).thenReturn(worldView);
		when(client.getGameState()).thenAnswer(invocation -> gameState);
		when(client.getGameCycle()).thenAnswer(invocation -> gameCycle);
		when(client.getTickCount()).thenAnswer(invocation -> tickCount);
		when(worldView.isInstance()).thenAnswer(invocation -> instance);
		when(worldView.getMapRegions()).thenAnswer(invocation -> regions);
		final IndexedObjectSet<NPC> set = mock(IndexedObjectSet.class);
		when(set.iterator()).thenAnswer(invocation -> sceneNpcs.iterator());
		when(worldView.npcs()).thenReturn((IndexedObjectSet) set);

		doAnswer(invocation ->
		{
			((Runnable) invocation.getArgument(0)).run();
			return null;
		}).when(clientThread).invoke(any(Runnable.class));
		doAnswer(invocation ->
		{
			((Runnable) invocation.getArgument(0)).run();
			return null;
		}).when(clientThread).invokeLater(any(Runnable.class));
	}

	private void gameState(GameState state)
	{
		gameState = state;
		final GameStateChanged event = new GameStateChanged();
		event.setGameState(state);
		plugin.onGameStateChanged(event);
	}

	private NPC hydraNpc()
	{
		final NPC npc = mock(NPC.class);
		when(npc.getId()).thenReturn(NpcID.HYDRABOSS);
		sceneNpcs.add(npc);
		return npc;
	}

	private NPC spawnHydra()
	{
		final NPC npc = hydraNpc();
		plugin.onNpcSpawned(new NpcSpawned(npc));
		return npc;
	}

	private void animate(NPC npc, int animation)
	{
		when(npc.getAnimation()).thenReturn(animation);
		final AnimationChanged event = new AnimationChanged();
		event.setActor(npc);
		plugin.onAnimationChanged(event);
	}

	/** The client only posts the event from the projectile's start cycle on. */
	private Projectile projectile(int id)
	{
		final Projectile projectile = mock(Projectile.class);
		when(projectile.getId()).thenReturn(id);
		when(projectile.getStartCycle()).thenReturn(gameCycle);
		when(projectile.getEndCycle()).thenReturn(gameCycle + 30);
		moved(projectile);
		return projectile;
	}

	private void moved(Projectile projectile)
	{
		final ProjectileMoved event = new ProjectileMoved();
		event.setProjectile(projectile);
		event.setPosition(new LocalPoint(640, 640, 0));
		plugin.onProjectileMoved(event);
	}

	private void tick()
	{
		tickCount++;
		gameCycle += 30;
		plugin.onGameTick(new GameTick());
	}

	private void chat(String message)
	{
		final ChatMessage event = new ChatMessage();
		event.setType(ChatMessageType.GAMEMESSAGE);
		event.setMessage(message);
		plugin.onChatMessage(event);
	}

	private Animation animation(int id)
	{
		final Animation animation = mock(Animation.class);
		when(animation.getId()).thenReturn(id);
		return animation;
	}

	private DynamicObject ventAnimation(GameObject vent, int id)
	{
		final Animation animation = animation(id);
		final DynamicObject renderable = mock(DynamicObject.class);
		when(renderable.getAnimation()).thenReturn(animation);
		when(vent.getRenderable()).thenReturn(renderable);
		return renderable;
	}

	private GameObject spawnVent(int animationId)
	{
		final GameObject vent = mock(GameObject.class);
		when(vent.getId()).thenReturn(ObjectID.KARUULM_HYDRA_ROOM_FLOOR_VENT_GEYSER_RED);
		ventAnimation(vent, animationId);
		final GameObjectSpawned event = new GameObjectSpawned();
		event.setGameObject(vent);
		plugin.onGameObjectSpawned(event);
		return vent;
	}

	@Test
	void doesNothingOutsideTheRoom()
	{
		regions = new int[]{12850};
		hydraNpc();
		gameState(GameState.LOGGED_IN);

		assertNull(plugin.getHydra());
	}

	@Test
	void doesNothingInTheRightRegionOutsideAnInstance()
	{
		instance = false;
		hydraNpc();
		gameState(GameState.LOGGED_IN);

		assertNull(plugin.getHydra());
	}

	@Test
	void entersTheRoomAndPicksUpTheHydraAlreadyThere()
	{
		regions = new int[]{1, 2, AlchemicalHydraPlugin.FOUNTAIN_REGION, 3};
		hydraNpc();
		gameState(GameState.LOGGED_IN);

		assertNotNull(plugin.getHydra());
		assertEquals(11, plugin.getVentCountdown().getTicks());
	}

	@Test
	void aHydraSpawningInTheInstanceStartsTheVentCount()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();

		assertEquals(11, plugin.getVentCountdown().getTicks());
	}

	@Test
	void switchedOnMidFightDoesNotStartTheVentCount()
	{
		hydraNpc();
		plugin.startUp();

		assertNotNull(plugin.getHydra());
		assertFalse(plugin.getVentCountdown().isKnown());
		verify(overlayManager).add(sceneOverlay);
		verify(overlayManager).add(attackOverlay);
		verify(overlayManager).add(prayerOverlay);
	}

	@Test
	void switchedOnOutsideTheRoomWaitsForTheRoom()
	{
		regions = new int[]{12850};
		plugin.startUp();
		assertNull(plugin.getHydra());

		regions = new int[]{AlchemicalHydraPlugin.FOUNTAIN_REGION};
		hydraNpc();
		gameState(GameState.LOGGED_IN);
		assertNotNull(plugin.getHydra());
	}

	@Test
	void leavingTheRoomClearsTheStateButNotThePlugin()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();
		spawnVent(AnimationID.HYDRA_GEYSER_OFF);
		chat(AlchemicalHydraPlugin.MESSAGE_STUN);

		regions = new int[]{12850};
		gameState(GameState.LOGGED_IN);

		assertNull(plugin.getHydra());
		assertNull(plugin.getHydraNpc());
		assertTrue(plugin.getVents().isEmpty());
		assertFalse(plugin.getVentCountdown().isKnown());
		assertEquals(0, plugin.getStunTicks());
		verify(overlayManager, never()).remove(sceneOverlay);
	}

	@Test
	void enteringAgainAfterLeavingTracksAgain()
	{
		gameState(GameState.LOGGED_IN);
		regions = new int[]{12850};
		gameState(GameState.LOGGED_IN);
		sceneNpcs.clear();

		regions = new int[]{AlchemicalHydraPlugin.FOUNTAIN_REGION};
		hydraNpc();
		gameState(GameState.LOGGED_IN);

		assertNotNull(plugin.getHydra());
	}

	@Test
	void hoppingAndLoggingOutClearTheState()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();
		gameState(GameState.HOPPING);
		assertNull(plugin.getHydra());

		spawnHydra();
		spawnVent(AnimationID.HYDRA_GEYSER);
		gameState(GameState.LOGIN_SCREEN);
		assertNull(plugin.getHydra());
		assertTrue(plugin.getVents().isEmpty());
	}

	@Test
	void shuttingDownClearsTheStateAndRemovesTheOverlays()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();
		spawnVent(AnimationID.HYDRA_GEYSER);

		plugin.shutDown();

		assertNull(plugin.getHydra());
		assertTrue(plugin.getVents().isEmpty());
		verify(overlayManager).remove(sceneOverlay);
		verify(overlayManager).remove(attackOverlay);
		verify(overlayManager).remove(prayerOverlay);
	}

	@Test
	void theNeutraliseMessageWithNoHydraDoesNothing()
	{
		gameState(GameState.LOGGED_IN);

		chat(AlchemicalHydraPlugin.MESSAGE_NEUTRALIZE);

		assertNull(plugin.getHydra());
	}

	@Test
	void theNeutraliseMessageDropsTheHydrasImmunity()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();
		assertTrue(plugin.getHydra().isImmunity());

		chat(AlchemicalHydraPlugin.MESSAGE_NEUTRALIZE);

		assertFalse(plugin.getHydra().isImmunity());
	}

	@Test
	void theStunMessageCountsDownSevenTicks()
	{
		chat(AlchemicalHydraPlugin.MESSAGE_STUN);
		assertEquals(7, plugin.getStunTicks());

		for (int i = 0; i < 10; i++)
		{
			tick();
		}
		assertEquals(0, plugin.getStunTicks());
	}

	@Test
	void countsAttacksFromProjectilesOncePerTick()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();

		projectile(SpotanimID.HYDRABOSS_MAGIC_PROJ);
		projectile(SpotanimID.HYDRABOSS_RANGED_PROJ);
		assertEquals(1, plugin.getHydra().getAttackCount());

		tick();
		projectile(SpotanimID.HYDRABOSS_RANGED_PROJ);
		assertEquals(2, plugin.getHydra().getAttackCount());
	}

	@Test
	void aProjectileCountsOnceHoweverLongItFlies()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();

		final Projectile magic = projectile(SpotanimID.HYDRABOSS_MAGIC_PROJ);
		moved(magic);
		tick();
		moved(magic);

		assertEquals(1, plugin.getHydra().getAttackCount());
		assertEquals(2, plugin.getHydra().getNextSwitch());
	}

	@Test
	void thePrayerSwitchesAfterThreeAttacks()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();

		for (int i = 0; i < 3; i++)
		{
			assertEquals(AttackStyle.MAGIC, plugin.getHydra().getNextAttack());
			projectile(SpotanimID.HYDRABOSS_MAGIC_PROJ);
			tick();
		}

		assertEquals(AttackStyle.RANGED, plugin.getHydra().getNextAttack());
	}

	@Test
	void poisonProjectilesAreKeptUntilTheyLand()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();

		projectile(SpotanimID.HYDRABOSS_POOLS_PROJ);
		assertEquals(1, plugin.getPoisonProjectiles().size());

		tick();
		assertEquals(1, plugin.getPoisonProjectiles().size());
		tick();
		assertTrue(plugin.getPoisonProjectiles().isEmpty());
	}

	@Test
	void theHydraIsDroppedOnItsDeathAnimationAndAFreshOneFollows()
	{
		gameState(GameState.LOGGED_IN);
		final NPC first = spawnHydra();
		final Hydra firstHydra = plugin.getHydra();
		projectile(SpotanimID.HYDRABOSS_POOLS_PROJ);

		animate(first, AnimationID.HYDRA_STAGE_2_SPAWN);
		assertEquals(HydraPhase.LIGHTNING, plugin.getHydra().getPhase());
		animate(first, AnimationID.HYDRA_STAGE_3_SPAWN);
		animate(first, AnimationID.HYDRA_STAGE_3_DEATH);
		assertEquals(HydraPhase.ENRAGED, plugin.getHydra().getPhase());
		animate(first, AnimationID.HYDRA_DEATH);

		assertNull(plugin.getHydra());
		assertTrue(plugin.getPoisonProjectiles().isEmpty());

		spawnHydra();
		assertNotNull(plugin.getHydra());
		assertNotSame(firstHydra, plugin.getHydra());
		assertEquals(HydraPhase.POISON, plugin.getHydra().getPhase());
	}

	@Test
	void theHydraIsDroppedWhenItDespawns()
	{
		gameState(GameState.LOGGED_IN);
		final NPC npc = spawnHydra();
		projectile(SpotanimID.HYDRABOSS_POOLS_PROJ);

		plugin.onNpcDespawned(new NpcDespawned(npc));

		assertNull(plugin.getHydra());
		assertTrue(plugin.getPoisonProjectiles().isEmpty());
	}

	@Test
	void anotherNpcDespawningLeavesTheHydra()
	{
		gameState(GameState.LOGGED_IN);
		spawnHydra();

		plugin.onNpcDespawned(new NpcDespawned(mock(NPC.class)));

		assertNotNull(plugin.getHydra());
	}

	@Test
	void ventsSpawningBeforeTheRoomIsEnteredAreKept()
	{
		spawnVent(AnimationID.HYDRA_GEYSER_OFF);
		gameState(GameState.LOGGED_IN);

		assertEquals(1, plugin.getVents().size());

		// The vents light up: two ticks to the geyser.
		final GameObject vent = plugin.getVents().iterator().next();
		tick();
		ventAnimation(vent, AnimationID.HYDRA_GEYSER);
		tick();
		assertEquals(2, plugin.getVentCountdown().getTicks());
	}

	@Test
	void ventsOfAnOldSceneAreForgottenWhenANewOneLoads()
	{
		gameState(GameState.LOGGED_IN);
		spawnVent(AnimationID.HYDRA_GEYSER_OFF);

		gameState(GameState.LOADING);
		final GameObject reloaded = spawnVent(AnimationID.HYDRA_GEYSER_OFF);
		gameState(GameState.LOGGED_IN);

		assertEquals(Set.of(reloaded), plugin.getVents());
	}

	@Test
	void aVentThatIsNotAnimatedDoesNotBreakTheTick()
	{
		final GameObject vent = spawnVent(AnimationID.HYDRA_GEYSER_OFF);
		when(vent.getRenderable()).thenReturn(null);
		tick();

		final GameObject other = mock(GameObject.class);
		when(other.getId()).thenReturn(ObjectID.KARUULM_HYDRA_ROOM_FLOOR_VENT_GEYSER_BLUE);
		final DynamicObject noAnimation = mock(DynamicObject.class);
		when(other.getRenderable()).thenReturn(noAnimation);
		final GameObjectSpawned event = new GameObjectSpawned();
		event.setGameObject(other);
		plugin.onGameObjectSpawned(event);
		tick();

		assertEquals(2, plugin.getVents().size());
	}

	@Test
	void otherObjectsAreNotVents()
	{
		final GameObject other = mock(GameObject.class);
		when(other.getId()).thenReturn(ObjectID.RAIDS_GEYSER);
		final GameObjectSpawned event = new GameObjectSpawned();
		event.setGameObject(other);
		plugin.onGameObjectSpawned(event);

		assertTrue(plugin.getVents().isEmpty());
	}
}
