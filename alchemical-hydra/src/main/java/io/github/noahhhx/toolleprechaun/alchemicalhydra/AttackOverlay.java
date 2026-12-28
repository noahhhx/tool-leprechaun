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

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.SpriteID;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.ComponentConstants;
import net.runelite.client.ui.overlay.components.ComponentOrientation;
import net.runelite.client.ui.overlay.components.InfoBoxComponent;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.util.ImageUtil;

/** The stun, special attack and prayer boxes in the bottom right corner. */
public class AttackOverlay extends Overlay
{
	static final int IMAGE_SIZE = 36;

	private static final String INFO_BOX_TEXT_PADDING = "        ";
	private static final Dimension INFO_BOX_DIMENSION = new Dimension(40, 40);
	/** Not a real sprite ID; the stun icon is built from two sprites and cached under this. */
	private static final int STUN_ICON_KEY = -1;

	private final Client client;
	private final AlchemicalHydraPlugin plugin;
	private final AlchemicalHydraConfig config;
	private final SpriteManager spriteManager;
	private final PanelComponent panelComponent = new PanelComponent();
	private final InfoBoxComponent stunComponent = new InfoBoxComponent();
	private final InfoBoxComponent phaseSpecialComponent = new InfoBoxComponent();
	private final InfoBoxComponent prayerComponent = new InfoBoxComponent();
	private final Map<Integer, BufferedImage> sprites = new HashMap<>();

	@Inject
	AttackOverlay(Client client, AlchemicalHydraPlugin plugin, AlchemicalHydraConfig config,
		SpriteManager spriteManager)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		this.spriteManager = spriteManager;

		panelComponent.setOrientation(ComponentOrientation.VERTICAL);
		panelComponent.setBorder(new Rectangle(0, 0, 0, 0));
		panelComponent.setPreferredSize(new Dimension(40, 0));
		stunComponent.setPreferredSize(INFO_BOX_DIMENSION);
		phaseSpecialComponent.setPreferredSize(INFO_BOX_DIMENSION);
		prayerComponent.setPreferredSize(INFO_BOX_DIMENSION);

		setPriority(PRIORITY_HIGH);
		setPosition(OverlayPosition.BOTTOM_RIGHT);
		setLayer(OverlayLayer.UNDER_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Hydra hydra = plugin.getHydra();
		if (hydra == null)
		{
			return null;
		}

		panelComponent.getChildren().clear();

		updateStunComponent();
		updatePhaseSpecialComponent(hydra);

		if (!(config.hidePrayerOnSpecial() && plugin.isSpecialAttack()))
		{
			updatePrayerComponent(hydra);
		}

		return panelComponent.render(graphics);
	}

	private void updateStunComponent()
	{
		final int stunTicks = plugin.getStunTicks();
		if (stunTicks <= 0)
		{
			return;
		}

		stunComponent.setBackgroundColor(config.dangerColor());
		stunComponent.setImage(sprite(STUN_ICON_KEY));
		stunComponent.setText(INFO_BOX_TEXT_PADDING + stunTicks);
		panelComponent.getChildren().add(stunComponent);
	}

	private void updatePhaseSpecialComponent(Hydra hydra)
	{
		final int nextSpecial = hydra.getNextSpecialRelative();
		if (nextSpecial > 3 || nextSpecial < 0)
		{
			return;
		}

		final Color background;
		if (nextSpecial == 0)
		{
			background = config.dangerColor();
		}
		else if (nextSpecial == 1)
		{
			background = config.warningColor();
		}
		else
		{
			background = ComponentConstants.STANDARD_BACKGROUND_COLOR;
		}

		phaseSpecialComponent.setBackgroundColor(background);
		phaseSpecialComponent.setImage(sprite(hydra.getPhase().getSpriteId()));
		phaseSpecialComponent.setText(INFO_BOX_TEXT_PADDING + nextSpecial);
		panelComponent.getChildren().add(phaseSpecialComponent);
	}

	private void updatePrayerComponent(Hydra hydra)
	{
		final AttackStyle style = hydra.getNextAttack();
		final int nextSwitch = hydra.getNextSwitch();
		final boolean praying = isPrayerActive(style.getPrayer());

		final Color background;
		if (!praying)
		{
			background = config.dangerColor();
		}
		else if (nextSwitch == 1)
		{
			background = config.warningColor();
		}
		else
		{
			background = config.safeColor();
		}

		prayerComponent.setBackgroundColor(background);
		prayerComponent.setImage(sprite(style.getSpriteId()));
		prayerComponent.setText(INFO_BOX_TEXT_PADDING + nextSwitch);
		panelComponent.getChildren().add(prayerComponent);
	}

	private boolean isPrayerActive(Prayer prayer)
	{
		return client.getVarbitValue(prayer.getVarbit()) == 1;
	}

	/** Sprites load lazily, so one that is not there yet is asked for again next frame. */
	private BufferedImage sprite(int spriteId)
	{
		BufferedImage image = sprites.get(spriteId);
		if (image == null)
		{
			image = spriteId == STUN_ICON_KEY ? createStunImage() : resized(spriteManager.getSprite(spriteId, 0));
			if (image != null)
			{
				sprites.put(spriteId, image);
			}
		}
		return image;
	}

	private BufferedImage createStunImage()
	{
		final BufferedImage entangle = resized(spriteManager.getSprite(HydraPhase.SPRITE_STUN, 0));
		final BufferedImage mark = spriteManager.getSprite(SpriteID.EXCLAMATION_MARK, 0);
		if (entangle == null || mark == null)
		{
			return null;
		}

		final BufferedImage merged = new BufferedImage(entangle.getWidth(), entangle.getHeight(),
			BufferedImage.TYPE_INT_ARGB);
		final Graphics2D graphics = merged.createGraphics();
		try
		{
			graphics.drawImage(entangle, 0, 0, null);
			graphics.drawImage(mark, (merged.getWidth() - mark.getWidth()) / 2,
				(merged.getHeight() - mark.getHeight()) / 2, null);
		}
		finally
		{
			graphics.dispose();
		}
		return merged;
	}

	private static BufferedImage resized(BufferedImage image)
	{
		return image == null ? null : ImageUtil.resizeImage(image, IMAGE_SIZE, IMAGE_SIZE);
	}
}
