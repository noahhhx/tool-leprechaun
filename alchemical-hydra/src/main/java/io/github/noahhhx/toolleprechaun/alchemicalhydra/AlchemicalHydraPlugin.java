/*
 * Copyright (c) 2019, Lucas <https://github.com/lucwousin>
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
package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import com.google.inject.Provides;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.AccessLevel;
import lombok.Getter;
import net.runelite.api.Animation;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.DynamicObject;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.Projectile;
import net.runelite.api.Renderable;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.NpcID;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "[TL☘️] Alchemical Hydra",
	enabledByDefault = false,
	description = "Alchemical Hydra helper",
	tags = {"alchemical", "hydra", "combat", "overlay", "pve", "pvm"}
)
public class AlchemicalHydraPlugin extends Plugin
{
	static final String MESSAGE_NEUTRALIZE = "The chemicals neutralise the Alchemical Hydra's defences!";
	static final String MESSAGE_STUN = "The Alchemical Hydra temporarily stuns you.";

	/** The region the fountain tiles are in. */
	static final int FOUNTAIN_REGION = 5536;
	static final int STUN_TICKS = 7;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private AttackOverlay attackOverlay;

	@Inject
	private SceneOverlay sceneOverlay;

	@Inject
	private PrayerOverlay prayerOverlay;

	// Everything below is only touched on the client thread.

	private boolean inRoom;

	@Getter(AccessLevel.PACKAGE)
	private NPC hydraNpc;

	@Getter(AccessLevel.PACKAGE)
	private Hydra hydra;

	@Getter(AccessLevel.PACKAGE)
	private int stunTicks;

	@Getter(AccessLevel.PACKAGE)
	private final VentCountdown ventCountdown = new VentCountdown();

	@Getter(AccessLevel.PACKAGE)
	private final Map<LocalPoint, Projectile> poisonProjectiles = new HashMap<>();

	/** The projectiles in flight that have been handled already. */
	private final Set<Projectile> seenProjectiles = new HashSet<>();

	@Getter(AccessLevel.PACKAGE)
	private final Set<GameObject> vents = new HashSet<>();

	@Provides
	AlchemicalHydraConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(AlchemicalHydraConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(sceneOverlay);
		overlayManager.add(attackOverlay);
		overlayManager.add(prayerOverlay);

		clientThread.invoke(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN && isInHydraRegion())
			{
				// Switched on in the middle of a fight, so the Hydra did not just appear.
				enterRoom(false);
			}
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(sceneOverlay);
		overlayManager.remove(attackOverlay);
		overlayManager.remove(prayerOverlay);

		clientThread.invoke(this::clearState);
	}

	@Subscribe
	void onGameStateChanged(GameStateChanged event)
	{
		switch (event.getGameState())
		{
			case LOADING:
				// The objects of the old scene are gone; those of the new one spawn after this.
				vents.clear();
				break;
			case LOGIN_SCREEN:
			case HOPPING:
				clearState();
				break;
			case LOGGED_IN:
				if (!isInHydraRegion())
				{
					clearState();
				}
				else if (!inRoom)
				{
					enterRoom(true);
				}
				break;
			default:
				break;
		}
	}

	@Subscribe
	void onGameObjectSpawned(GameObjectSpawned event)
	{
		// Vents can load before the game state says we are in the room, so there is no region check here.
		final GameObject gameObject = event.getGameObject();
		if (isVent(gameObject.getId()))
		{
			vents.add(gameObject);
		}
	}

	@Subscribe
	void onGameObjectDespawned(GameObjectDespawned event)
	{
		vents.remove(event.getGameObject());
	}

	@Subscribe
	void onGameTick(GameTick event)
	{
		if (stunTicks > 0)
		{
			stunTicks--;
		}

		poisonProjectiles.values().removeIf(p -> p.getEndCycle() < client.getGameCycle());
		seenProjectiles.removeIf(p -> p.getEndCycle() < client.getGameCycle());

		int ventAnimation = VentCountdown.NO_VENTS;
		for (GameObject vent : vents)
		{
			// All the vents change together, so one will do.
			ventAnimation = animationOf(vent);
			break;
		}
		ventCountdown.tick(ventAnimation);
	}

	@Subscribe
	void onNpcSpawned(NpcSpawned event)
	{
		trackNpc(event.getNpc(), true);
	}

	@Subscribe
	void onNpcDespawned(NpcDespawned event)
	{
		if (event.getNpc() == hydraNpc)
		{
			dropHydra();
		}
	}

	@Subscribe
	void onAnimationChanged(AnimationChanged event)
	{
		if (hydra == null || event.getActor() != hydraNpc)
		{
			return;
		}

		if (hydra.onAnimation(hydraNpc.getAnimation()) == Hydra.Outcome.DIED)
		{
			// The despawn event does not come between kills, so the death animation is the signal as well.
			dropHydra();
		}
	}

	@Subscribe
	void onProjectileMoved(ProjectileMoved event)
	{
		final Projectile projectile = event.getProjectile();

		// The client posts this repeatedly while a projectile flies, and never before its start cycle.
		if (hydra == null || !seenProjectiles.add(projectile))
		{
			return;
		}

		final int projectileId = projectile.getId();
		final AttackStyle style = AttackStyle.fromProjectile(projectileId);

		if (hydra.getPhase().getSpecialProjectileId() == projectileId)
		{
			hydra.onSpecialProjectile();
			poisonProjectiles.put(event.getPosition(), projectile);
		}
		else if (style != null)
		{
			hydra.onAttack(style, client.getTickCount());
		}
	}

	@Subscribe
	void onChatMessage(ChatMessage event)
	{
		final ChatMessageType type = event.getType();
		if (type != ChatMessageType.SPAM && type != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}

		final String message = event.getMessage();
		if (message.equals(MESSAGE_NEUTRALIZE))
		{
			clientThread.invokeLater(() ->
			{
				if (hydra != null)
				{
					hydra.setImmunity(false);
				}
			});
		}
		else if (message.equals(MESSAGE_STUN))
		{
			stunTicks = STUN_TICKS;
		}
	}

	/** Whether the next attack should be hidden for the user to save prayer, because it is the special. */
	boolean isSpecialAttack()
	{
		return hydra != null && hydra.isSpecialAttack(hydraNpc != null && hydraNpc.getInteracting() == null);
	}

	private void enterRoom(boolean hydraJustAppeared)
	{
		inRoom = true;

		final WorldView worldView = client.getTopLevelWorldView();
		for (NPC npc : worldView.npcs())
		{
			trackNpc(npc, hydraJustAppeared);
		}
	}

	/**
	 * @param justAppeared whether the Hydra was seen appearing, rather than found already there
	 */
	private void trackNpc(NPC npc, boolean justAppeared)
	{
		if (npc.getId() != NpcID.HYDRABOSS || npc == hydraNpc)
		{
			return;
		}

		hydraNpc = npc;
		hydra = new Hydra();

		// The Hydra shows up in the lobby before the doors are opened, which starts the vents' first countdown.
		if (justAppeared && client.getTopLevelWorldView().isInstance())
		{
			ventCountdown.startFirst();
		}
	}

	private void dropHydra()
	{
		hydraNpc = null;
		hydra = null;
		poisonProjectiles.clear();
		seenProjectiles.clear();
	}

	/** Forgets the fight; the plugin stays on. */
	private void clearState()
	{
		inRoom = false;
		dropHydra();
		vents.clear();
		ventCountdown.reset();
		stunTicks = 0;
	}

	private boolean isInHydraRegion()
	{
		final WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null || !worldView.isInstance())
		{
			return false;
		}

		final int[] regions = worldView.getMapRegions();
		if (regions == null)
		{
			return false;
		}

		for (int region : regions)
		{
			if (region == FOUNTAIN_REGION)
			{
				return true;
			}
		}
		return false;
	}

	private static boolean isVent(int objectId)
	{
		return objectId == ObjectID.KARUULM_HYDRA_ROOM_FLOOR_VENT_GEYSER_RED
			|| objectId == ObjectID.KARUULM_HYDRA_ROOM_FLOOR_VENT_GEYSER_GREEN
			|| objectId == ObjectID.KARUULM_HYDRA_ROOM_FLOOR_VENT_GEYSER_BLUE;
	}

	private static int animationOf(GameObject object)
	{
		final Renderable renderable = object.getRenderable();
		if (renderable instanceof DynamicObject)
		{
			final Animation animation = ((DynamicObject) renderable).getAnimation();
			if (animation != null)
			{
				return animation.getId();
			}
		}
		return -1;
	}
}
