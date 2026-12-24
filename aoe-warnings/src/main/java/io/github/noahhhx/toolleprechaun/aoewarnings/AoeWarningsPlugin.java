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

import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.GraphicsObject;
import net.runelite.api.Projectile;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.ObjectID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "[TL☘️] AoE Warnings",
	enabledByDefault = false,
	description = "Shows the final destination for AoE Attack projectiles",
	tags = {"bosses", "combat", "pve", "overlay"}
)
public class AoeWarningsPlugin extends Plugin
{
	@Getter(AccessLevel.PACKAGE)
	private final List<ActiveProjectile> projectiles = new ArrayList<>();

	@Getter(AccessLevel.PACKAGE)
	private final Map<GameObject, TileHazard> hazards = new HashMap<>();

	@Getter(AccessLevel.PACKAGE)
	private final List<CrystalBomb> bombs = new ArrayList<>();

	@Getter(AccessLevel.PACKAGE)
	private final List<GraphicsObject> lightning = new ArrayList<>();

	@Getter(AccessLevel.PACKAGE)
	private long lastTickMillis;

	private int lightningNotifiedTick = -1;

	@Inject
	private AoeWarningsConfig config;

	@Inject
	private Client client;

	@Inject
	private Notifier notifier;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private AoeWarningsOverlay overlay;

	@Inject
	private BombOverlay bombOverlay;

	@Provides
	AoeWarningsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(AoeWarningsConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		overlayManager.add(bombOverlay);
		lastTickMillis = System.currentTimeMillis();
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		overlayManager.remove(bombOverlay);
		clear();
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		Projectile projectile = event.getProjectile();
		// Actor-targeted projectiles fire this event continuously, so reject the rest cheaply.
		if (!AoeProjectile.isKnown(projectile.getId()))
		{
			return;
		}
		for (ActiveProjectile active : projectiles)
		{
			if (active.getProjectile() == projectile)
			{
				active.setTarget(event.getPosition());
				return;
			}
		}

		boolean inRaid = client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) != 0;
		AoeProjectile type = AoeProjectile.find(projectile.getId(), client.getTopLevelWorldView().getMapRegions(), inRaid).orElse(null);
		if (type == null || !type.getSource().enabled(config))
		{
			return;
		}

		projectiles.add(new ActiveProjectile(projectile, type, event.getPosition(), client.getGameCycle(),
			projectile.getRemainingCycles(), config.delay(), client.getTickCount()));
		notify(type.getSource(), "AoE attack detected!");
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		GraphicsObject object = event.getGraphicsObject();
		if (object.getId() != SpotanimID.OLM_SHOCKWAVE || !WarningSource.OLM_LIGHTNING.enabled(config))
		{
			return;
		}

		lightning.add(object);
		if (lightningNotifiedTick != client.getTickCount())
		{
			lightningNotifiedTick = client.getTickCount();
			notify(WarningSource.OLM_LIGHTNING, "Lightning!");
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		GameObject object = event.getGameObject();
		if (object.getId() == ObjectID.OLM_CRYSTAL_BOMB)
		{
			bombs.add(new CrystalBomb(object, client.getTickCount()));
			notify(WarningSource.OLM_BOMBS, "Bomb!");
			return;
		}

		TileHazard hazard = TileHazard.of(object.getId()).orElse(null);
		if (hazard == null)
		{
			return;
		}
		hazards.put(object, hazard);
		if (hazard == TileHazard.WINTERTODT_SNOW && hazard.getSource().enabled(config))
		{
			notify(hazard.getSource(), "Snow fall!");
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		GameObject object = event.getGameObject();
		hazards.remove(object);
		bombs.removeIf(bomb -> bomb.getGameObject() == object);
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() != GameState.LOGGED_IN)
		{
			clear();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		lastTickMillis = System.currentTimeMillis();
		int cycle = client.getGameCycle();
		projectiles.removeIf(projectile -> projectile.expired(cycle));
		lightning.removeIf(GraphicsObject::finished);
	}

	private void notify(WarningSource source, String message)
	{
		notifier.notify(source.notification(config), message);
	}

	private void clear()
	{
		projectiles.clear();
		hazards.clear();
		bombs.clear();
		lightning.clear();
		lightningNotifiedTick = -1;
	}
}
