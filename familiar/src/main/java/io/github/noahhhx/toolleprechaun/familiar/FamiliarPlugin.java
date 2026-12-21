package io.github.noahhhx.toolleprechaun.familiar;

import com.google.gson.Gson;
import com.google.inject.Provides;
import io.github.noahhhx.toolleprechaun.common.ChatMessages;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentBackend;
import io.github.noahhhx.toolleprechaun.familiar.backend.AgentSession;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendContext;
import io.github.noahhhx.toolleprechaun.familiar.backend.BackendException;
import io.github.noahhhx.toolleprechaun.familiar.backend.ProcessCommandRunner;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@Slf4j
@PluginDescriptor(name = "[TL☘️] Familiar", description = "Start and manage coding-agent sessions", tags = {"agent", "pi", "herdr"})
public class FamiliarPlugin extends Plugin
{
	private static final int REFRESH_SECONDS = 3;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private FamiliarConfig config;

	@Inject
	private Gson gson;

	@Inject
	private ConfigManager configManager;

	private volatile AgentBackend backend;
	private ScheduledExecutorService poller;
	private ExecutorService actions;
	private FamiliarPanel panel;
	private NavigationButton navButton;
	private StatusTracker tracker;

	@Provides
	FamiliarConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FamiliarConfig.class);
	}

	@Override
	protected void startUp()
	{
		backend = buildBackend();
		tracker = new StatusTracker();
		poller = Executors.newSingleThreadScheduledExecutor(r -> daemon(r, "familiar-poller"));
		actions = Executors.newSingleThreadExecutor(r -> daemon(r, "familiar-actions"));
		panel = new FamiliarPanel(config, actions, poller, () -> backend,
			enabled -> configManager.setConfiguration("familiar", "characterInfo", enabled));
		navButton = NavigationButton.builder()
			.tooltip("Familiar")
			.icon(icon())
			.priority(8)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		poller.scheduleWithFixedDelay(this::refresh, 0, REFRESH_SECONDS, TimeUnit.SECONDS);
	}

	@Override
	protected void shutDown()
	{
		clientToolbar.removeNavigation(navButton);
		poller.shutdownNow();
		actions.shutdownNow();
		panel = null;
		navButton = null;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if ("familiar".equals(event.getGroup()))
		{
			if ("characterInfo".equals(event.getKey()))
			{
				FamiliarPanel target = panel;
				if (target != null)
				{
					SwingUtilities.invokeLater(() -> target.setShareCharacter(config.characterInfo()));
				}
				return;
			}
			backend = buildBackend();
		}
	}

	private AgentBackend buildBackend()
	{
		return config.backend().create(new BackendContext(config, gson, new ProcessCommandRunner()));
	}

	private static Thread daemon(Runnable r, String name)
	{
		Thread t = new Thread(r, name);
		t.setDaemon(true);
		return t;
	}

	private void refresh()
	{
		FamiliarPanel target = panel;
		try
		{
			List<AgentSession> sessions = backend.list();
			List<AgentSession> finished = tracker.update(sessions);
			SwingUtilities.invokeLater(() -> target.showSessions(sessions));
			target.refreshTranscript();
			if (config.notifyOnFinish() && !finished.isEmpty())
			{
				clientThread.invokeLater(() -> announce(finished));
			}
		}
		catch (BackendException e)
		{
			SwingUtilities.invokeLater(() -> target.showRefreshError(e.getMessage()));
		}
		catch (RuntimeException e)
		{
			log.warn("Familiar refresh failed", e);
		}
	}

	private void announce(List<AgentSession> finished)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		for (AgentSession session : finished)
		{
			ChatMessages.game(client, "Familiar: " + session.getName() + " is " + session.getStatus().name().toLowerCase() + ".");
		}
	}

	private static BufferedImage icon()
	{
		BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = image.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setColor(new Color(0x4CAF50));
		g.fillOval(1, 1, 14, 14);
		g.setColor(Color.WHITE);
		g.fillOval(4, 5, 3, 3);
		g.fillOval(9, 5, 3, 3);
		g.dispose();
		return image;
	}
}
