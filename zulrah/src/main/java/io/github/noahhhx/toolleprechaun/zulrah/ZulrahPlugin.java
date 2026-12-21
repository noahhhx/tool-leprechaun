package io.github.noahhhx.toolleprechaun.zulrah;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.Getter;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "[TL☘️] Zulrah",
	description = "Highlights Zulrah's current phase and where it will spawn next",
	tags = {"zulrah", "boss", "overlay", "phase"}
)
public class ZulrahPlugin extends Plugin
{
	private static final int ANIM_INITIAL_RISE = 5071;
	private static final int ANIM_RISE = 5073;
	private static final int ANIM_DEATH = 5804;

	@Inject
	private Client client;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ZulrahOverlay overlay;

	@Getter
	private final PhaseTracker tracker = new PhaseTracker();

	@Getter
	private NPC zulrah;

	@Provides
	ZulrahConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ZulrahConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		clear();
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (ZulrahForm.fromNpcId(npc.getId()) != null)
		{
			zulrah = npc;
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (event.getNpc() == zulrah)
		{
			clear();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			clear();
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (!(event.getActor() instanceof NPC))
		{
			return;
		}
		NPC npc = (NPC) event.getActor();
		ZulrahForm form = ZulrahForm.fromNpcId(npc.getId());
		if (form == null)
		{
			return;
		}
		zulrah = npc;
		int animation = npc.getAnimation();
		if (animation == ANIM_DEATH)
		{
			tracker.reset();
			return;
		}
		if (animation != ANIM_INITIAL_RISE && animation != ANIM_RISE)
		{
			return;
		}
		SpawnLocation location = SpawnLocation.nearest(npc.getLocalLocation());
		if (location == null)
		{
			return;
		}
		if (animation == ANIM_INITIAL_RISE)
		{
			tracker.start(form, location);
		}
		else
		{
			tracker.observe(form, location);
		}
	}

	private void clear()
	{
		zulrah = null;
		tracker.reset();
	}
}
