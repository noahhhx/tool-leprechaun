package io.github.noahhhx.toolleprechaun.aoewarnings;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.GraphicsObject;
import net.runelite.api.NPC;
import net.runelite.api.Projectile;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicsObjectCreated;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.gameval.ObjectID;
import net.runelite.client.eventbus.Subscribe;

/** Logs the IDs of what appears in the scene, to find IDs to add to the tables. */
@Slf4j
class IdLogger
{
	private final Set<Projectile> seen = Collections.newSetFromMap(new IdentityHashMap<>());
	private final Client client;
	private final AoeWarningsConfig config;
	private int sceneTick = -1;

	@Inject
	IdLogger(Client client, AoeWarningsConfig config)
	{
		this.client = client;
		this.config = config;
	}

	static String format(String kind, int id, boolean known, int tick, WorldPoint point, String detail)
	{
		return String.format("%s id=%d known=%b tick=%d region=%d x=%d y=%d %s",
			kind, id, known, tick, point.getRegionID(), point.getRegionX(), point.getRegionY(), detail).trim();
	}

	void clear()
	{
		seen.clear();
		sceneTick = -1;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		seen.clear();
		sceneTick = client.getTickCount();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		seen.removeIf(projectile -> projectile.getRemainingCycles() <= 0);
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		if (!config.logIds())
		{
			return;
		}
		Projectile projectile = event.getProjectile();
		if (!seen.add(projectile))
		{
			return;
		}
		String detail = "remaining=" + projectile.getRemainingCycles() + " actor=" + (projectile.getTargetActor() != null);
		write("projectile", projectile.getId(), AoeProjectile.isKnown(projectile.getId()), event.getPosition(), detail);
	}

	@Subscribe
	public void onGraphicsObjectCreated(GraphicsObjectCreated event)
	{
		if (!config.logIds())
		{
			return;
		}
		GraphicsObject object = event.getGraphicsObject();
		String detail = "startIn=" + (object.getStartCycle() - client.getGameCycle());
		write("graphic", object.getId(), GroundGraphic.isKnown(object.getId()), object.getLocation(), detail);
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (inScene())
		{
			write("npc", npc.getId(), false, npc.getLocalLocation(), "");
		}
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		GameObject object = event.getGameObject();
		if (inScene())
		{
			boolean known = object.getId() == ObjectID.OLM_CRYSTAL_BOMB || TileHazard.of(object.getId()).isPresent();
			write("object", object.getId(), known, object.getLocalLocation(), "");
		}
	}

	private boolean inScene()
	{
		return config.logIds() && client.getGameState() == GameState.LOGGED_IN && client.getTickCount() != sceneTick;
	}

	private void write(String kind, int id, boolean known, LocalPoint location, String detail)
	{
		if (location == null)
		{
			return;
		}
		WorldPoint point = WorldPoint.fromLocalInstance(client, location);
		log.info(format(kind, id, known, client.getTickCount(), point, detail));
	}
}
