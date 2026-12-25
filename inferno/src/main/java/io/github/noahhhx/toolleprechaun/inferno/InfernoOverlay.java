package io.github.noahhhx.toolleprechaun.inferno;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.Stroke;
import java.util.EnumMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

public class InfernoOverlay extends Overlay
{
	private static final int TICK_PIXEL_SIZE = 60;
	private static final int BOX_WIDTH = 10;
	private static final int BOX_HEIGHT = 5;
	private static final double TICK_MILLIS = 600.0;
	private static final int AREA_FILL_ALPHA = 10;

	private static final Font TEXT_FONT = new Font("Arial", Font.BOLD, 32);
	private static final Stroke SOLID_STROKE = new BasicStroke(2);
	private static final Stroke DASHED_STROKE = new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{9}, 0);

	/**
	 * The neighbour across each edge of the polygon from {@link Perspective#getCanvasTilePoly}, whose
	 * corners run south-west, south-east, north-east, north-west. Edge {@code i} joins corner
	 * {@code i} to corner {@code i + 1}.
	 */
	private static final int[][] EDGE_NEIGHBOURS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

	private static final Attack[] PROTECTION_PRAYERS = {Attack.MELEE, Attack.RANGED, Attack.MAGIC};

	private static final Map<TileSafety, Color> AREA_FILLS = new EnumMap<>(TileSafety.class);

	static
	{
		for (TileSafety safety : TileSafety.values())
		{
			if (safety.isDrawn())
			{
				final Color fill = safety.getFill();
				AREA_FILLS.put(safety, new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), AREA_FILL_ALPHA));
			}
		}
	}

	private final Client client;
	private final InfernoPlugin plugin;
	private final InfernoConfig config;

	private Font digFont;

	@Inject
	InfernoOverlay(Client client, InfernoPlugin plugin, InfernoConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(PRIORITY_HIGHEST);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Player player = client.getLocalPlayer();
		if (!plugin.isInInferno() || player == null)
		{
			return null;
		}

		final WorldView wv = client.getTopLevelWorldView();
		final Stroke originalStroke = graphics.getStroke();
		final Font originalFont = graphics.getFont();

		if (config.indicateObstacles())
		{
			for (WorldPoint obstacle : plugin.getObstacles())
			{
				final Polygon poly = tilePoly(wv, obstacle);
				if (poly != null)
				{
					OverlayUtil.renderPolygon(graphics, poly, Color.BLUE);
				}
			}
		}

		switch (config.safespotDisplayMode())
		{
			case AREA:
				renderAreaSafespots(graphics, wv);
				break;
			case INDIVIDUAL_TILES:
				renderTileSafespots(graphics, wv);
				break;
			default:
				break;
		}

		if (config.indicateBlobDeathLocation())
		{
			renderBlobDeathSpots(graphics);
		}

		final WorldPoint playerLocation = player.getWorldLocation();
		for (InfernoNpc infernoNpc : plugin.getInfernoNpcs())
		{
			renderNpc(graphics, wv, player, playerLocation, infernoNpc);
		}

		renderPrayers(graphics);

		graphics.setStroke(originalStroke);
		graphics.setFont(originalFont);
		return null;
	}

	private Polygon tilePoly(WorldView wv, WorldPoint tile)
	{
		final LocalPoint local = LocalPoint.fromWorld(wv, tile);
		return local == null ? null : Perspective.getCanvasTilePoly(client, local);
	}

	private void renderAreaSafespots(Graphics2D graphics, WorldView wv)
	{
		final Map<WorldPoint, TileSafety> safespots = plugin.getSafeSpots();

		for (Map.Entry<WorldPoint, TileSafety> entry : safespots.entrySet())
		{
			final TileSafety safety = entry.getValue();
			final Polygon poly = safety.isDrawn() ? tilePoly(wv, entry.getKey()) : null;
			if (poly == null)
			{
				continue;
			}

			graphics.setColor(AREA_FILLS.get(safety));
			graphics.fill(poly);

			// Only the outline of an area is drawn: an edge is skipped when the tile beyond it is the same.
			for (int edge = 0; edge < EDGE_NEIGHBOURS.length; edge++)
			{
				final WorldPoint neighbour = entry.getKey().dx(EDGE_NEIGHBOURS[edge][0]).dy(EDGE_NEIGHBOURS[edge][1]);
				if (safespots.get(neighbour) == safety)
				{
					continue;
				}

				final int next = (edge + 1) % poly.npoints;
				drawEdge(graphics, poly, edge, next, safety.getEdge(), SOLID_STROKE);
				if (safety.getDashedEdge() != null)
				{
					drawEdge(graphics, poly, edge, next, safety.getDashedEdge(), DASHED_STROKE);
				}
			}
		}
	}

	private static void drawEdge(Graphics2D graphics, Polygon poly, int from, int to, Color color, Stroke stroke)
	{
		graphics.setColor(color);
		graphics.setStroke(stroke);
		graphics.drawLine(poly.xpoints[from], poly.ypoints[from], poly.xpoints[to], poly.ypoints[to]);
	}

	private void renderTileSafespots(Graphics2D graphics, WorldView wv)
	{
		for (Map.Entry<WorldPoint, TileSafety> entry : plugin.getSafeSpots().entrySet())
		{
			final TileSafety safety = entry.getValue();
			final Polygon poly = safety.isDrawn() ? tilePoly(wv, entry.getKey()) : null;
			if (poly != null)
			{
				OverlayUtil.renderPolygon(graphics, poly, safety.getFill());
			}
		}
	}

	private void renderBlobDeathSpots(Graphics2D graphics)
	{
		final long now = System.currentTimeMillis();
		final Color baseColor = config.blobDeathLocationColor();

		for (BlobDeathSpot spot : plugin.getBlobDeathSpots())
		{
			final Polygon area = Perspective.getCanvasTileAreaPoly(client, spot.getLocation(), 3);
			if (area != null)
			{
				final Color color = config.blobDeathLocationFade()
					? new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), spot.fillAlpha(now))
					: baseColor;
				renderOutline(graphics, area, color);
			}

			graphics.setFont(TEXT_FONT);
			final String ticks = String.valueOf(spot.getTicksUntilDone());
			final Point textLocation = Perspective.getCanvasTextLocation(client, graphics, spot.getLocation(), ticks, 0);
			if (textLocation != null)
			{
				OverlayUtil.renderTextLocation(graphics, textLocation, ticks, baseColor);
			}
		}
	}

	private void renderNpc(Graphics2D graphics, WorldView wv, Player player, WorldPoint playerLocation, InfernoNpc infernoNpc)
	{
		final NPC npc = infernoNpc.getNpc();
		final MonsterType type = infernoNpc.getType();
		final Shape hull = npc.getConvexHull();

		if (hull != null)
		{
			if (type.safespots(config) && (config.indicateNonSafespotted()
				|| config.indicateTemporarySafespotted() || config.indicateSafespotted()))
			{
				final Color reachColor = reachColor(infernoNpc.reach(wv, playerLocation, plugin.getObstacles()));
				if (reachColor != null)
				{
					OverlayUtil.renderPolygon(graphics, hull, reachColor);
				}
			}

			if (type == MonsterType.NIBBLER)
			{
				final boolean central = plugin.getCentralNibbler() == infernoNpc;
				if (config.indicateCentralNibbler() && central)
				{
					OverlayUtil.renderPolygon(graphics, hull, Color.BLUE);
				}
				else if (config.indicateNibblers())
				{
					OverlayUtil.renderPolygon(graphics, hull, Color.CYAN);
				}
			}

			final boolean activeHealer = (type == MonsterType.HEALER_JAD && config.indicateActiveHealerJad())
				|| (type == MonsterType.HEALER_ZUK && config.indicateActiveHealerZuk());
			if (activeHealer && npc.getInteracting() != player)
			{
				OverlayUtil.renderPolygon(graphics, hull, Color.CYAN);
			}
		}

		if (type.mainTile(config))
		{
			final Polygon poly = tilePoly(wv, npc.getWorldLocation());
			if (poly != null)
			{
				OverlayUtil.renderPolygon(graphics, poly, Color.BLUE);
			}
		}

		if (infernoNpc.getTicksTillNextAttack() > 0)
		{
			if (type.ticksOnNpc(config))
			{
				renderTicksOnNpc(graphics, infernoNpc, npc);
			}

			if (config.ticksOnNpcZukShield() && type == MonsterType.ZUK && plugin.getZukShieldNpc() != null)
			{
				renderTicksOnNpc(graphics, infernoNpc, plugin.getZukShieldNpc());
			}
		}

		// The attack timer takes the place of the dig timer.
		if (config.ticksOnNpcMeleerDig() && type == MonsterType.MELEE
			&& infernoNpc.getIdleTicks() >= config.digTimerThreshold()
			&& infernoNpc.getTicksTillNextAttack() == 0)
		{
			renderDigTimer(graphics, infernoNpc);
		}
	}

	/** Red can attack, yellow has to move to attack, green is safespotted; each when its setting is on. */
	private Color reachColor(InfernoNpc.Reach reach)
	{
		switch (reach)
		{
			case CAN_ATTACK:
				return config.indicateNonSafespotted() ? Color.RED : null;
			case CAN_MOVE_TO_ATTACK:
				return config.indicateTemporarySafespotted() ? Color.YELLOW : null;
			default:
				return config.indicateSafespotted() ? Color.GREEN : null;
		}
	}

	private void renderTicksOnNpc(Graphics2D graphics, InfernoNpc infernoNpc, NPC renderOn)
	{
		final int ticks = infernoNpc.getTicksTillNextAttack();
		final boolean critical = ticks == 1 || (infernoNpc.getType() == MonsterType.BLOB && ticks == 4);
		final Attack attack = infernoNpc.getNextAttack();
		final Color color = critical ? attack.getCriticalColor() : attack.getNormalColor();

		graphics.setFont(TEXT_FONT);
		final String text = String.valueOf(ticks);
		final Point location = renderOn.getCanvasTextLocation(graphics, text, 0);
		if (location != null)
		{
			OverlayUtil.renderTextLocation(graphics, location, text, color);
		}
	}

	private void renderDigTimer(Graphics2D graphics, InfernoNpc infernoNpc)
	{
		final int size = config.meleeDigFontSize();
		if (digFont == null || digFont.getSize() != size)
		{
			digFont = new Font("Arial", Font.BOLD, size);
		}

		graphics.setFont(digFont);
		final String text = Integer.toString(infernoNpc.getIdleTicks());
		final Point location = infernoNpc.getNpc().getCanvasTextLocation(graphics, text, 0);
		if (location != null)
		{
			final Color color = infernoNpc.getIdleTicks() < config.digTimerDangerThreshold()
				? config.meleeDigSafeColor()
				: config.meleeDigDangerColor();
			OverlayUtil.renderTextLocation(graphics, location, text, color);
		}
	}

	private void renderPrayers(Graphics2D graphics)
	{
		final PrayerDisplayMode mode = config.prayerDisplayMode();
		if (mode != PrayerDisplayMode.PRAYER_TAB && mode != PrayerDisplayMode.BOTH)
		{
			return;
		}

		if (!config.alwaysShowPrayerHelper() && isPrayerTabHidden())
		{
			return;
		}

		renderPrayerIcon(graphics);
		if (config.descendingBoxes())
		{
			renderDescendingBoxes(graphics);
		}
	}

	private boolean isPrayerTabHidden()
	{
		for (Attack attack : PROTECTION_PRAYERS)
		{
			final Widget widget = client.getWidget(attack.getPrayerWidgetId());
			if (widget == null || widget.isHidden())
			{
				return true;
			}
		}
		return false;
	}

	private void renderPrayerIcon(Graphics2D graphics)
	{
		final Attack closest = plugin.getForecast().closestAttack();
		if (closest == null)
		{
			return;
		}

		Attack prayingAgainst = null;
		if (Attack.MAGIC.isPrayerActive(client))
		{
			prayingAgainst = Attack.MAGIC;
		}
		else if (Attack.RANGED.isPrayerActive(client))
		{
			prayingAgainst = Attack.RANGED;
		}
		else if (Attack.MELEE.isPrayerActive(client))
		{
			prayingAgainst = Attack.MELEE;
		}

		if (closest == prayingAgainst && !config.indicateWhenPrayingCorrectly())
		{
			return;
		}

		final Widget widget = client.getWidget(closest.getPrayerWidgetId());
		if (widget != null)
		{
			renderOutline(graphics, widget.getBounds(), closest == prayingAgainst ? Color.GREEN : Color.RED);
		}
	}

	private void renderDescendingBoxes(Graphics2D graphics)
	{
		final AttackForecast forecast = plugin.getForecast();
		final double tickProgress = (plugin.getLastTick() + TICK_MILLIS - System.currentTimeMillis()) / TICK_MILLIS;

		for (Map.Entry<Integer, Map<Attack, Integer>> entry : forecast.getByTick().entrySet())
		{
			final int tick = entry.getKey();
			final Attack best = forecast.bestAttackAt(tick);

			for (Attack attack : entry.getValue().keySet())
			{
				final Widget widget = client.getWidget(attack.getPrayerWidgetId());
				if (widget == null)
				{
					continue;
				}

				final Rectangle bounds = widget.getBounds();
				final int x = bounds.x + bounds.width / 2 - BOX_WIDTH / 2;
				final int y = (int) (bounds.y - tick * TICK_PIXEL_SIZE - BOX_HEIGHT
					+ TICK_PIXEL_SIZE - tickProgress * TICK_PIXEL_SIZE);
				final Rectangle box = new Rectangle(x, y, BOX_WIDTH, BOX_HEIGHT);

				if (attack == best)
				{
					renderFilled(graphics, box, tick == 1 ? Color.RED : Color.ORANGE);
				}
				else if (config.indicateNonPriorityDescendingBoxes())
				{
					renderOutline(graphics, box, Color.ORANGE);
				}
			}
		}
	}

	private static void renderOutline(Graphics2D graphics, Shape shape, Color color)
	{
		graphics.setColor(color);
		graphics.setStroke(SOLID_STROKE);
		graphics.draw(shape);
	}

	private static void renderFilled(Graphics2D graphics, Shape shape, Color color)
	{
		renderOutline(graphics, shape, color);
		graphics.fill(shape);
	}
}
