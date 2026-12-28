/*
 * Copyright (c) 2020 dutta64 <https://github.com/dutta64>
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

import io.github.noahhhx.toolleprechaun.common.NpcHealth;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Area;
import java.util.Collection;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Deque;
import net.runelite.api.GraphicsObject;
import net.runelite.api.NPC;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.Projectile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.ui.overlay.outline.ModelOutlineRenderer;

/** What is drawn in the scene: the Hydra's outline and health, the fountains, the poison and the lightning. */
public class SceneOverlay extends Overlay
{
	private static final int POISON_AOE_AREA_SIZE = 3;
	private static final int FOUNTAIN_AREA_SIZE = 3;
	private static final int HYDRA_OUTLINE_STROKE_SIZE = 1;
	/** The widest line the config allows. */
	private static final int MAX_STROKE = 8;
	private static final Stroke[] STROKES = new Stroke[MAX_STROKE + 1];

	static
	{
		for (int width = 1; width <= MAX_STROKE; width++)
		{
			STROKES[width] = new BasicStroke(width);
		}
	}

	private final Client client;
	private final AlchemicalHydraPlugin plugin;
	private final AlchemicalHydraConfig config;
	private final ModelOutlineRenderer modelOutlineRenderer;
	private final Area poisonArea = new Area();
	private final FontCache tickFont = new FontCache();
	private final FontCache hpFont = new FontCache();

	@Inject
	SceneOverlay(Client client, AlchemicalHydraPlugin plugin, AlchemicalHydraConfig config,
		ModelOutlineRenderer modelOutlineRenderer)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.modelOutlineRenderer = modelOutlineRenderer;

		setPriority(PRIORITY_HIGH);
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.UNDER_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Hydra hydra = plugin.getHydra();
		final NPC npc = plugin.getHydraNpc();
		if (hydra == null || npc == null)
		{
			return null;
		}

		final WorldView worldView = client.getTopLevelWorldView();
		if (worldView == null)
		{
			return null;
		}

		final Font originalFont = graphics.getFont();
		try
		{
			renderHpUntilPhaseChange(graphics, hydra, npc);
			renderHydraImmunityOutline(hydra, npc, worldView);
			renderPoisonProjectileAreaTiles(graphics);
			renderLightning(graphics, hydra, worldView);
			renderFountainOutline(graphics, hydra, npc, worldView);
			renderFountainTicks(graphics, worldView);
		}
		finally
		{
			graphics.setFont(originalFont);
		}

		return null;
	}

	private void renderPoisonProjectileAreaTiles(Graphics2D graphics)
	{
		final Map<LocalPoint, Projectile> poisonProjectiles = plugin.getPoisonProjectiles();
		if (!config.poisonOutline() || poisonProjectiles.isEmpty())
		{
			return;
		}

		poisonArea.reset();
		for (Map.Entry<LocalPoint, Projectile> entry : poisonProjectiles.entrySet())
		{
			if (entry.getValue().getEndCycle() < client.getGameCycle())
			{
				continue;
			}

			final Polygon polygon = Perspective.getCanvasTileAreaPoly(client, entry.getKey(), POISON_AOE_AREA_SIZE);
			if (polygon != null)
			{
				poisonArea.add(new Area(polygon));
			}
		}

		drawOutlineAndFill(graphics, config.poisonOutlineColor(), config.poisonFillColor(),
			config.poisonStroke(), poisonArea);
	}

	private void renderLightning(Graphics2D graphics, Hydra hydra, WorldView worldView)
	{
		if (!config.lightningOutline() || hydra.getPhase() != HydraPhase.LIGHTNING)
		{
			return;
		}

		final Deque<GraphicsObject> graphicsObjects = worldView.getGraphicsObjects();
		for (GraphicsObject graphicsObject : graphicsObjects)
		{
			if (graphicsObject.getId() != SpotanimID.HYDRABOSS_SHOCKWAVE)
			{
				continue;
			}

			final LocalPoint localPoint = graphicsObject.getLocation();
			if (localPoint == null)
			{
				continue;
			}

			final Polygon polygon = Perspective.getCanvasTilePoly(client, localPoint);
			if (polygon != null)
			{
				drawOutlineAndFill(graphics, config.lightningOutlineColor(), config.lightningFillColor(),
					config.lightningStroke(), polygon);
			}
		}
	}

	private void renderHydraImmunityOutline(Hydra hydra, NPC npc, WorldView worldView)
	{
		if (!config.hydraImmunityOutline() || !hydra.isImmunity() || npc.isDead())
		{
			return;
		}

		final HydraPhase phase = hydra.getPhase();
		int stroke = HYDRA_OUTLINE_STROKE_SIZE;
		if (isOnFountain(npc, instanceFountain(worldView, phase)))
		{
			stroke++;
		}

		modelOutlineRenderer.drawOutline(npc, stroke, phase.getPhaseColor(), 0);
	}

	private void renderFountainOutline(Graphics2D graphics, Hydra hydra, NPC npc, WorldView worldView)
	{
		final HydraPhase phase = hydra.getPhase();
		if (!config.fountainOutline() || !hydra.isImmunity() || npc.isDead())
		{
			return;
		}

		final WorldPoint fountain = instanceFountain(worldView, phase);
		final LocalPoint localPoint = fountain == null ? null : LocalPoint.fromWorld(worldView, fountain);
		if (localPoint == null)
		{
			return;
		}

		final Polygon polygon = Perspective.getCanvasTileAreaPoly(client, localPoint, FOUNTAIN_AREA_SIZE);
		if (polygon == null)
		{
			return;
		}

		final Color color = isOnFountain(npc, fountain)
			? phase.getFountainColor() : phase.getFountainDimColor();
		drawOutlineAndFill(graphics, color, phase.getFountainFillColor(), 1, polygon);
	}

	private void renderFountainTicks(Graphics2D graphics, WorldView worldView)
	{
		final VentCountdown countdown = plugin.getVentCountdown();
		if (!config.fountainTicks() || !countdown.isKnown())
		{
			return;
		}

		final String text = String.valueOf(countdown.getTicks());
		graphics.setFont(tickFont.get(config.fountainTicksFontStyle().getFont(), config.fountainTicksFontSize()));
		final int fontHeight = graphics.getFontMetrics().getHeight();

		for (HydraPhase phase : HydraPhase.values())
		{
			final WorldPoint fountain = instanceFountain(worldView, phase);
			final LocalPoint localPoint = fountain == null ? null : LocalPoint.fromWorld(worldView, fountain);
			if (localPoint == null)
			{
				continue;
			}

			final Point location = Perspective.getCanvasTextLocation(client, graphics, localPoint, text, fontHeight);
			drawText(graphics, location, text, config.fountainTicksFontColor(),
				config.fountainTicksFontShadow(), config.fountainTicksFontZOffset());
		}
	}

	private void renderHpUntilPhaseChange(Graphics2D graphics, Hydra hydra, NPC npc)
	{
		if (!config.showHpUntilPhaseChange() || npc.isDead())
		{
			return;
		}

		final int hp = NpcHealth.estimate(npc.getHealthRatio(), npc.getHealthScale(), Hydra.MAX_HP);
		final int hpUntilPhaseChange = hydra.hpUntilPhaseChange(hp);
		if (hpUntilPhaseChange == 0)
		{
			return;
		}

		final String text = String.valueOf(hpUntilPhaseChange);
		graphics.setFont(hpFont.get(config.fontStyle().getFont(), config.fontSize()));
		final Point location = npc.getCanvasTextLocation(graphics, text, 0);
		drawText(graphics, location, text, config.fontColor(), config.fontShadow(), config.fontZOffset());
	}

	/** The phase's fountain tile in this instance, or null if it has none or it cannot be told which tile that is. */
	static WorldPoint instanceFountain(WorldView worldView, HydraPhase phase)
	{
		if (phase.getFountainPoint() == null)
		{
			return null;
		}

		final Collection<WorldPoint> points = WorldPoint.toLocalInstance(worldView, phase.getFountainPoint());
		return points.size() == 1 ? points.iterator().next() : null;
	}

	/** NPC locations are in the instance's coordinates, so the fountain must be too. */
	static boolean isOnFountain(NPC npc, WorldPoint instanceFountain)
	{
		return instanceFountain != null && npc.getWorldArea().intersectsWith(new WorldArea(instanceFountain, 1, 1));
	}

	private static void drawText(Graphics2D graphics, Point location, String text, Color color, boolean shadow,
		int zOffset)
	{
		if (location == null)
		{
			return;
		}

		// Not OverlayUtil#renderTextLocation, which drops the colour's transparency.
		final int x = location.getX();
		final int y = location.getY() - zOffset;
		if (shadow)
		{
			graphics.setColor(Color.BLACK);
			graphics.drawString(text, x + 1, y + 1);
		}
		graphics.setColor(color);
		graphics.drawString(text, x, y);
	}

	private static void drawOutlineAndFill(Graphics2D graphics, Color outlineColor, Color fillColor, int width,
		Shape shape)
	{
		final Stroke stroke = STROKES[Math.max(1, Math.min(width, MAX_STROKE))];
		OverlayUtil.renderPolygon(graphics, shape, outlineColor, fillColor, stroke);
	}
}
