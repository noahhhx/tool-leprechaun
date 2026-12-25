/*
 * Copyright (c) 2017, Adam <Adam@sigterm.info>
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

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Stroke;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.util.ColorUtil;

public class AoeWarningsOverlay extends Overlay
{
	private static final int FILL_START_ALPHA = 25;
	private static final int OUTLINE_START_ALPHA = 255;
	private static final int TILE_FILL_ALPHA = 50;
	private static final int TILE_OUTLINE_ALPHA = 150;
	private static final int MAX_DISTANCE = 32 * Perspective.LOCAL_TILE_SIZE;
	private static final Stroke TILE_STROKE = new BasicStroke(2);
	private static final Stroke PROJECTILE_STROKE = new BasicStroke(1);

	private final Client client;
	private final AoeWarningsPlugin plugin;
	private final AoeWarningsConfig config;

	@Inject
	private AoeWarningsOverlay(Client client, AoeWarningsPlugin plugin, AoeWarningsConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.UNDER_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}
		LocalPoint playerLocation = player.getLocalLocation();

		int cycle = client.getGameCycle();
		for (ActiveGraphic graphic : plugin.getGraphics())
		{
			if (graphic.visible(cycle) && graphic.getType().getSource().enabled(config))
			{
				drawTile(graphics, graphic.getObject().getLocation(), playerLocation, config.overlayColor(),
					graphic.getType().getSize());
			}
		}

		plugin.getHazards().forEach((object, hazard) ->
		{
			if (hazard.getSource().enabled(config))
			{
				drawTile(graphics, object.getLocalLocation(), playerLocation, hazard.getColour(), 1);
			}
		});

		if (plugin.getProjectiles().isEmpty())
		{
			return null;
		}
		Font font = new Font("Arial", config.fontStyle().getStyle(), config.textSize());
		for (ActiveProjectile projectile : plugin.getProjectiles())
		{
			if (!projectile.expired(cycle))
			{
				drawProjectile(graphics, projectile, cycle, font);
			}
		}
		return null;
	}

	private void drawTile(Graphics2D graphics, LocalPoint location, LocalPoint playerLocation, Color colour, int size)
	{
		if (location == null || location.distanceTo(playerLocation) > MAX_DISTANCE)
		{
			return;
		}
		Polygon polygon = Perspective.getCanvasTileAreaPoly(client, location, size);
		if (polygon != null)
		{
			OverlayUtil.renderPolygon(graphics, polygon, ColorUtil.colorWithAlpha(colour, TILE_OUTLINE_ALPHA),
				ColorUtil.colorWithAlpha(colour, TILE_FILL_ALPHA), TILE_STROKE);
		}
	}

	private void drawProjectile(Graphics2D graphics, ActiveProjectile projectile, int cycle, Font font)
	{
		LocalPoint target = projectile.getTarget();
		if (target == null)
		{
			return;
		}
		Polygon polygon = Perspective.getCanvasTileAreaPoly(client, target, projectile.getType().getSize());
		if (polygon == null)
		{
			return;
		}

		double fade = config.fade() ? projectile.fade(cycle) : 1;
		Color base = projectile.getType().getMark() == Mark.HELPFUL ? config.helpfulColor() : config.overlayColor();
		Color outline = ColorUtil.colorWithAlpha(base, config.outline() ? (int) (OUTLINE_START_ALPHA * fade) : 0);
		Color fill = ColorUtil.colorWithAlpha(base, (int) (FILL_START_ALPHA * fade));
		OverlayUtil.renderPolygon(graphics, polygon, outline, fill, PROJECTILE_STROKE);

		int ticksLeft = projectile.getLandingTick() - client.getTickCount();
		if (config.tickTimers() && projectile.getType().hasTimer() && ticksLeft >= 0)
		{
			drawTimer(graphics, target, Integer.toString(ticksLeft), ticksLeft == 0 ? Color.RED : Color.WHITE, font);
		}
	}

	private void drawTimer(Graphics2D graphics, LocalPoint target, String text, Color colour, Font font)
	{
		graphics.setFont(font);
		Point location = Perspective.getCanvasTextLocation(client, graphics, target, text, 0);
		if (location == null)
		{
			return;
		}
		if (config.shadows())
		{
			OverlayUtil.renderTextLocation(graphics, location, text, colour);
		}
		else
		{
			graphics.setColor(colour);
			graphics.drawString(text, location.getX(), location.getY());
		}
	}
}
