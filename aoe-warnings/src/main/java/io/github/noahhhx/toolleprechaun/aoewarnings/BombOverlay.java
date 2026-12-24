/*
 * Copyright (c) 2018, PallasDieKatze (Pallas Cat)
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
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Stroke;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

public class BombOverlay extends Overlay
{
	private static final int BOMB_AOE = 7;
	private static final int BOMB_RADIUS = BOMB_AOE / 2;
	private static final Color BOMB_FILL = new Color(0, 0, 0, 10);
	private static final Stroke STROKE = new BasicStroke(1);

	private final Client client;
	private final AoeWarningsPlugin plugin;
	private final AoeWarningsConfig config;

	@Inject
	private BombOverlay(Client client, AoeWarningsPlugin plugin, AoeWarningsConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
		setPriority(PRIORITY_MED);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Player player = client.getLocalPlayer();
		if (player == null || !WarningSource.OLM_BOMBS.enabled(config))
		{
			return null;
		}

		WorldPoint playerLocation = player.getWorldLocation();
		long millisSinceTick = System.currentTimeMillis() - plugin.getLastTickMillis();
		Map<LocalPoint, Integer> heat = new HashMap<>();

		for (CrystalBomb bomb : plugin.getBombs())
		{
			GameObject object = bomb.getGameObject();
			LocalPoint centre = object.getLocalLocation();
			if (centre == null)
			{
				continue;
			}

			WorldPoint bombLocation = object.getWorldLocation();
			Color colour = BombColours.forDistance(bombLocation.getX() - playerLocation.getX(),
				bombLocation.getY() - playerLocation.getY());

			Polygon area = Perspective.getCanvasTileAreaPoly(client, centre, BOMB_AOE);
			if (area != null)
			{
				OverlayUtil.renderPolygon(graphics, area, colour, BOMB_FILL, STROKE);
			}

			String text = String.format(Locale.US, "%.1f", bomb.secondsLeft(client.getTickCount(), millisSinceTick));
			Point textLocation = Perspective.getCanvasTextLocation(client, graphics, centre, text, 0);
			if (textLocation != null)
			{
				OverlayUtil.renderTextLocation(graphics, textLocation, text, colour);
			}

			if (config.bombHeatmap())
			{
				for (int x = -BOMB_RADIUS; x <= BOMB_RADIUS; x++)
				{
					for (int y = -BOMB_RADIUS; y <= BOMB_RADIUS; y++)
					{
						LocalPoint tile = new LocalPoint(centre.getX() + x * Perspective.LOCAL_TILE_SIZE,
							centre.getY() + y * Perspective.LOCAL_TILE_SIZE, centre.getWorldView());
						heat.merge(tile, BombColours.severity(x, y), Integer::sum);
					}
				}
			}
		}

		heat.forEach((tile, total) ->
		{
			Polygon polygon = Perspective.getCanvasTilePoly(client, tile);
			if (polygon != null)
			{
				Color colour = BombColours.forTotalSeverity(total);
				graphics.setColor(new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), config.bombHeatmapOpacity()));
				graphics.fill(polygon);
			}
		});
		return null;
	}
}
