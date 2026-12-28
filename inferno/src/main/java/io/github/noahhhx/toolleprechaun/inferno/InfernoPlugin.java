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

import com.google.inject.Provides;
import io.github.noahhhx.toolleprechaun.common.NpcHealth;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Player;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.NPCManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.infobox.InfoBoxManager;

@PluginDescriptor(
	name = "[TL☘️] Inferno",
	enabledByDefault = false,
	description = "Inferno helper",
	tags = {"combat", "overlay", "pve", "pvm"}
)
@Slf4j
public class InfernoPlugin extends Plugin
{
	static final int INFERNO_REGION = 9043;
	static final int NO_WAVE = -1;

	private static final Pattern WAVE_MESSAGE = Pattern.compile("Wave:\\s*(?:<[^>]*>)*(\\d+)");
	/** Zuk's attack timer once the shield first moves; it could be 10 or 11, which is untested. */
	private static final int ZUK_FIRST_MOVE_TICKS = 12;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private InfoBoxManager infoBoxManager;

	@Inject
	private ItemManager itemManager;

	@Inject
	private NPCManager npcManager;

	@Inject
	private InfernoOverlay infernoOverlay;

	@Inject
	private WaveOverlay waveOverlay;

	@Inject
	private PrayerBoxOverlay prayerBoxOverlay;

	@Inject
	private InfernoConfig config;

	// Everything below is only touched on the client thread.

	@Getter(AccessLevel.PACKAGE)
	private boolean inInferno;

	/** Walking in from outside starts at wave 1; logging in inside resumes a wave not known yet. */
	private boolean wasOutside;

	@Getter(AccessLevel.PACKAGE)
	private int currentWaveNumber = NO_WAVE;

	@Getter(AccessLevel.PACKAGE)
	private final List<InfernoNpc> infernoNpcs = new ArrayList<>();

	@Getter(AccessLevel.PACKAGE)
	private AttackForecast forecast = AttackForecast.of(Collections.emptyList(), false);

	@Getter(AccessLevel.PACKAGE)
	private final Set<WorldPoint> obstacles = new HashSet<>();

	@Getter(AccessLevel.PACKAGE)
	private final Map<WorldPoint, TileSafety> safeSpots = new HashMap<>();

	@Getter(AccessLevel.PACKAGE)
	private final List<BlobDeathSpot> blobDeathSpots = new ArrayList<>();

	@Getter(AccessLevel.PACKAGE)
	private InfernoNpc centralNibbler;

	@Getter(AccessLevel.PACKAGE)
	private long lastTick;

	@Getter(AccessLevel.PACKAGE)
	private NPC zukShieldNpc;

	private NPC zuk;
	private ZukShield zukShield = new ZukShield();
	private boolean finalPhase;
	private boolean finalPhaseTick;
	private int ticksSinceFinalPhase;
	private WorldPoint lastLocation = new WorldPoint(0, 0, 0);

	@Getter(AccessLevel.PACKAGE)
	private SpawnTimer spawnTimer;
	private SpawnTimerInfoBox spawnTimerInfoBox;

	@Provides
	InfernoConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(InfernoConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(infernoOverlay);
		overlayManager.add(waveOverlay);
		overlayManager.add(prayerBoxOverlay);

		clientThread.invoke(() ->
		{
			if (client.getGameState() != GameState.LOGGED_IN)
			{
				return;
			}

			if (isInInfernoRegion())
			{
				enterInferno(NO_WAVE);
			}
			else
			{
				wasOutside = true;
			}
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(infernoOverlay);
		overlayManager.remove(waveOverlay);
		overlayManager.remove(prayerBoxOverlay);

		clientThread.invoke(this::leaveInferno);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case LOGIN_SCREEN:
			case HOPPING:
				leaveInferno();
				break;
			case LOGGED_IN:
				final boolean inRegion = isInInfernoRegion();
				if (inRegion && !inInferno)
				{
					enterInferno(wasOutside ? 1 : NO_WAVE);
				}
				else if (!inRegion && inInferno)
				{
					leaveInferno();
				}
				wasOutside = !inRegion;
				break;
			default:
				break;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		final Player player = client.getLocalPlayer();
		if (!inInferno || player == null)
		{
			return;
		}

		final WorldView wv = client.getTopLevelWorldView();
		final WorldPoint playerLocation = player.getWorldLocation();
		lastTick = System.currentTimeMillis();

		// Obstacles come first, as the safespots below depend on where monsters stand now.
		calculateObstacles(wv);
		tickNpcs();
		calculateForecast();
		calculateSafespots(wv, playerLocation);
		calculateCentralNibbler(playerLocation);
		updateSpawnTimer();

		blobDeathSpots.forEach(BlobDeathSpot::decrementTick);
		blobDeathSpots.removeIf(BlobDeathSpot::isDone);

		// The tick the final phase was detected has already counted.
		if (finalPhaseTick)
		{
			finalPhaseTick = false;
		}
		else if (finalPhase)
		{
			ticksSinceFinalPhase++;
		}

		lastLocation = playerLocation;
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		if (!inInferno)
		{
			return;
		}

		final NPC npc = event.getNpc();
		trackNpc(npc);

		// Only a mage that spawns now marks a new set; one picked up mid-fight says nothing about when.
		if (spawnTimer != null && MonsterType.fromNpcId(npc.getId()) == MonsterType.MAGE)
		{
			spawnTimer.reset();
			spawnTimer.run();
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (!inInferno)
		{
			return;
		}

		final NPC npc = event.getNpc();
		if (npc == zukShieldNpc)
		{
			zukShieldNpc = null;
		}

		if (npc == zuk)
		{
			zuk = null;
			removeSpawnTimer();
		}

		if (centralNibbler != null && centralNibbler.getNpc() == npc)
		{
			centralNibbler = null;
		}

		infernoNpcs.removeIf(infernoNpc -> infernoNpc.getNpc() == npc);
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!inInferno || !(event.getActor() instanceof NPC))
		{
			return;
		}

		final NPC npc = (NPC) event.getActor();
		final MonsterType type = MonsterType.fromNpcId(npc.getId());
		final int animation = npc.getAnimation();

		if (type == MonsterType.NIBBLER && animation == AnimationID.JALNIB_DEATH)
		{
			infernoNpcs.removeIf(infernoNpc -> infernoNpc.getNpc() == npc);
		}
		else if (type == MonsterType.BLOB && animation == AnimationID.JALAK_DEATH && config.indicateBlobDeathLocation())
		{
			// The countdown on the tile would compete with the ticks on the blob.
			infernoNpcs.removeIf(infernoNpc -> infernoNpc.getNpc() == npc);
			blobDeathSpots.add(new BlobDeathSpot(npc.getLocalLocation(), System.currentTimeMillis()));
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (!inInferno || event.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}

		final Matcher matcher = WAVE_MESSAGE.matcher(event.getMessage());
		if (matcher.find())
		{
			currentWaveNumber = Integer.parseInt(matcher.group(1));
		}
	}

	boolean isInInfernoRegion()
	{
		for (int region : client.getTopLevelWorldView().getMapRegions())
		{
			if (region == INFERNO_REGION)
			{
				return true;
			}
		}
		return false;
	}

	int getNextWaveNumber()
	{
		return currentWaveNumber == NO_WAVE || currentWaveNumber == WaveTable.LAST_WAVE ? NO_WAVE : currentWaveNumber + 1;
	}

	private void enterInferno(int wave)
	{
		clearState();
		inInferno = true;
		currentWaveNumber = wave;

		// Zuk first, so that spawning it does not undo the final phase the healers have already set.
		final WorldView wv = client.getTopLevelWorldView();
		for (NPC npc : wv.npcs())
		{
			if (npc.getId() == NpcID.INFERNO_TZKALZUK_PLACEHOLDER)
			{
				trackNpc(npc);
			}
		}
		for (NPC npc : wv.npcs())
		{
			trackNpc(npc);
		}
	}

	private void leaveInferno()
	{
		inInferno = false;
		wasOutside = false;
		currentWaveNumber = NO_WAVE;
		clearState();
	}

	private void clearState()
	{
		infernoNpcs.clear();
		forecast = AttackForecast.of(Collections.emptyList(), false);
		obstacles.clear();
		safeSpots.clear();
		blobDeathSpots.clear();
		centralNibbler = null;
		zuk = null;
		zukShieldNpc = null;
		zukShield = new ZukShield();
		finalPhase = false;
		finalPhaseTick = false;
		ticksSinceFinalPhase = 0;
		lastLocation = new WorldPoint(0, 0, 0);
		removeSpawnTimer();
	}

	private void trackNpc(NPC npc)
	{
		if (npc.getId() == NpcID.INFERNO_MOVING_SAFESPOT)
		{
			zukShieldNpc = npc;
			return;
		}

		final MonsterType type = MonsterType.fromNpcId(npc.getId());
		if (type == null || infernoNpcs.stream().anyMatch(infernoNpc -> infernoNpc.getNpc() == npc))
		{
			return;
		}

		switch (type)
		{
			case ZUK:
				onZukSpawned(npc);
				break;
			case HEALER_ZUK:
				finalPhase = true;
				ticksSinceFinalPhase = 1;
				finalPhaseTick = true;
				infernoNpcs.stream()
					.filter(infernoNpc -> infernoNpc.getType() == MonsterType.ZUK)
					.forEach(infernoNpc -> infernoNpc.setTicksTillNextAttack(-1));
				log.debug("Zuk's healers spawned, final phase");
				break;
			default:
				break;
		}

		infernoNpcs.add(new InfernoNpc(npc, type));
	}

	private void onZukSpawned(NPC npc)
	{
		log.debug("Zuk spawned");
		currentWaveNumber = WaveTable.LAST_WAVE;
		zuk = npc;
		zukShield = new ZukShield();
		finalPhase = false;
		finalPhaseTick = false;
		ticksSinceFinalPhase = 0;

		removeSpawnTimer();
		if (config.spawnTimerInfobox())
		{
			spawnTimer = new SpawnTimer(() -> Instant.now().getEpochSecond());
			spawnTimerInfoBox = new SpawnTimerInfoBox(itemManager.getImage(ItemID.INFERNOPET_ZUK), this, spawnTimer);
			infoBoxManager.addInfoBox(spawnTimerInfoBox);
		}
	}

	private void removeSpawnTimer()
	{
		if (spawnTimerInfoBox != null)
		{
			infoBoxManager.removeInfoBox(spawnTimerInfoBox);
		}
		spawnTimerInfoBox = null;
		spawnTimer = null;
	}

	private void calculateObstacles(WorldView wv)
	{
		obstacles.clear();
		for (NPC npc : wv.npcs())
		{
			obstacles.addAll(npc.getWorldArea().toWorldPointList());
		}
	}

	private void tickNpcs()
	{
		for (InfernoNpc infernoNpc : infernoNpcs)
		{
			infernoNpc.gameTick(client, lastLocation, finalPhase, ticksSinceFinalPhase);

			if (infernoNpc.getType() == MonsterType.ZUK && zukShield.pollFirstMove())
			{
				infernoNpc.updateNextAttack(Attack.UNKNOWN, ZUK_FIRST_MOVE_TICKS);
			}
		}
	}

	private void calculateForecast()
	{
		final List<AttackForecast.Incoming> incoming = new ArrayList<>();
		for (InfernoNpc infernoNpc : infernoNpcs)
		{
			if (infernoNpc.getType().prayerHelper(config))
			{
				incoming.add(new AttackForecast.Incoming(infernoNpc.getType(), infernoNpc.getNextAttack(),
					infernoNpc.getTicksTillNextAttack()));
			}
		}
		forecast = AttackForecast.of(incoming, config.indicateBlobDetectionTick());
	}

	private void calculateSafespots(WorldView wv, WorldPoint playerLocation)
	{
		safeSpots.clear();

		if (currentWaveNumber < WaveTable.LAST_WAVE)
		{
			if (config.safespotDisplayMode() != SafespotDisplayMode.OFF)
			{
				final List<InfernoNpc> checked = new ArrayList<>();
				for (InfernoNpc infernoNpc : infernoNpcs)
				{
					if (infernoNpc.getType().safespots(config))
					{
						checked.add(infernoNpc);
					}
				}
				safeSpots.putAll(Safespots.compute(wv, playerLocation, config.safespotsCheckSize(), checked, obstacles));
			}
		}
		else if (currentWaveNumber == WaveTable.LAST_WAVE && zukShieldNpc != null)
		{
			calculateZukShield(wv);
		}
	}

	private void calculateZukShield(WorldView wv)
	{
		final WorldPoint shield = zukShieldNpc.getWorldLocation();
		zukShield.update(shield.getX());

		if (config.safespotDisplayMode() == SafespotDisplayMode.OFF)
		{
			return;
		}

		final ZukShieldDisplayMode mode = finalPhase
			? config.safespotsZukShieldAfterHealers()
			: config.safespotsZukShieldBeforeHealers();

		if (mode.showsLive())
		{
			markZukShield(wv, shield.getX(), shield.getY(), TileSafety.NONE);
		}

		if (mode.showsPrediction())
		{
			infernoNpcs.stream()
				.filter(infernoNpc -> infernoNpc.getType() == MonsterType.ZUK)
				.findFirst()
				.ifPresent(zukNpc ->
				{
					final OptionalInt predicted = zukShield.predictX(shield.getX(), zukNpc.getTicksTillNextAttack(), finalPhase);
					predicted.ifPresent(x -> markZukShield(wv, x, shield.getY(), TileSafety.ZUK_SHIELD_PREDICTION));
				});
		}
	}

	/** The tiles that the shield covers, from where it stands. */
	private void markZukShield(WorldView wv, int x, int y, TileSafety safety)
	{
		for (int tileX = x - 1; tileX <= x + 3; tileX++)
		{
			for (int tileY = y - 4; tileY <= y - 2; tileY++)
			{
				safeSpots.put(new WorldPoint(tileX, tileY, wv.getPlane()), safety);
			}
		}
	}

	private void calculateCentralNibbler(WorldPoint playerLocation)
	{
		centralNibbler = null;
		if (!config.indicateCentralNibbler())
		{
			return;
		}

		int bestAmountInArea = 0;
		int bestDistanceToPlayer = Integer.MAX_VALUE;

		for (InfernoNpc infernoNpc : infernoNpcs)
		{
			if (infernoNpc.getType() != MonsterType.NIBBLER)
			{
				continue;
			}

			final int distanceToPlayer = infernoNpc.getNpc().getWorldLocation().distanceTo(playerLocation);
			int amountInArea = 0;
			for (InfernoNpc other : infernoNpcs)
			{
				if (other.getType() == MonsterType.NIBBLER
					&& other.getNpc().getWorldArea().distanceTo(infernoNpc.getNpc().getWorldArea()) <= 1)
				{
					amountInArea++;
				}
			}

			if (amountInArea > bestAmountInArea
				|| (amountInArea == bestAmountInArea && distanceToPlayer < bestDistanceToPlayer))
			{
				centralNibbler = infernoNpc;
				bestAmountInArea = amountInArea;
				bestDistanceToPlayer = distanceToPlayer;
			}
		}
	}

	private void updateSpawnTimer()
	{
		if (zuk == null || finalPhase || spawnTimer == null)
		{
			return;
		}

		final Integer maxHp = npcManager.getHealth(zuk.getId());
		if (maxHp == null)
		{
			return;
		}

		final int hp = NpcHealth.estimate(zuk.getHealthRatio(), zuk.getHealthScale(), maxHp);
		if (hp > 0)
		{
			spawnTimer.onZukHealth(hp);
		}
	}
}
