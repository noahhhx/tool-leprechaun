package io.github.noahhhx.toolleprechaun.zulrah;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.EnumMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

public class ZulrahOverlay extends Overlay
{
	private static final int AREA_SIZE = 5;
	private static final int LABEL_LINE_HEIGHT = 14;
	private static final BasicStroke OUTLINE = new BasicStroke(2);

	private final Client client;
	private final ZulrahPlugin plugin;
	private final ZulrahConfig config;

	@Inject
	private ZulrahOverlay(Client client, ZulrahPlugin plugin, ZulrahConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		NPC zulrah = plugin.getZulrah();
		if (zulrah == null)
		{
			return null;
		}
		PhaseTracker tracker = plugin.getTracker();

		ZulrahForm liveForm = ZulrahForm.fromNpcId(zulrah.getId());
		Color current = tracker.current().filter(Phase::isJad).isPresent()
			? config.jadColor()
			: liveForm == null ? null : formColor(liveForm);
		LocalPoint position = zulrah.getLocalLocation();
		if (current != null && position != null)
		{
			drawArea(graphics, position, current);
		}

		if (config.showNext())
		{
			Map<SpawnLocation, Integer> labelsAt = new EnumMap<>(SpawnLocation.class);
			for (Phase phase : tracker.next())
			{
				Color color = phase.isJad() ? config.jadColor() : formColor(phase.getForm());
				LocalPoint center = phase.getLocation().toLocalPoint();
				Polygon area = drawArea(graphics, center, color);
				if (area == null)
				{
					continue;
				}
				int slot = labelsAt.merge(phase.getLocation(), 1, Integer::sum) - 1;
				String text = "Next: " + (phase.isJad() ? "Jad" : capitalize(phase.getForm()));
				Rectangle bounds = area.getBounds();
				Point at = new Point(
					(int) bounds.getCenterX() - graphics.getFontMetrics().stringWidth(text) / 2,
					(int) bounds.getCenterY() + slot * LABEL_LINE_HEIGHT);
				OverlayUtil.renderTextLocation(graphics, at, text, color);
			}
		}
		return null;
	}

	private Polygon drawArea(Graphics2D graphics, LocalPoint center, Color color)
	{
		Polygon area = Perspective.getCanvasTileAreaPoly(client, center, AREA_SIZE);
		if (area != null)
		{
			Color fill = new Color(color.getRed(), color.getGreen(), color.getBlue(),
				Math.max(0, Math.min(255, config.fillOpacity())));
			OverlayUtil.renderPolygon(graphics, area, color, fill, OUTLINE);
		}
		return area;
	}

	private Color formColor(ZulrahForm form)
	{
		switch (form)
		{
			case RANGE:
				return config.rangeColor();
			case MELEE:
				return config.meleeColor();
			default:
				return config.magicColor();
		}
	}

	private static String capitalize(ZulrahForm form)
	{
		String name = form.name();
		return name.charAt(0) + name.substring(1).toLowerCase();
	}
}
