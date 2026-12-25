/*
 * Copyright (c) 2019, Kyleeld <https://github.com/kyleeld>
 * Copyright (c) 2019, RuneLitePlus <https://runelitepl.us>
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
package io.github.noahhhx.toolleprechaun.inferno;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.PanelComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/** Lists the monsters of the current and next wave. */
public class WaveOverlay extends Overlay
{
	private static final int WIDTH = 160;

	private final InfernoPlugin plugin;
	private final InfernoConfig config;
	private final PanelComponent panelComponent = new PanelComponent();

	@Inject
	WaveOverlay(InfernoPlugin plugin, InfernoConfig config)
	{
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.TOP_RIGHT);
		setPriority(PRIORITY_HIGH);
		panelComponent.setPreferredSize(new Dimension(WIDTH, 0));
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final WaveDisplayMode mode = config.waveDisplay();
		if (!plugin.isInInferno() || mode == WaveDisplayMode.NONE)
		{
			return null;
		}

		panelComponent.getChildren().clear();

		if (mode == WaveDisplayMode.CURRENT || mode == WaveDisplayMode.BOTH)
		{
			final int wave = plugin.getCurrentWaveNumber();
			addWave("Current Wave (Wave " + wave + ")", wave);
		}

		if (mode == WaveDisplayMode.NEXT || mode == WaveDisplayMode.BOTH)
		{
			final int wave = plugin.getNextWaveNumber();
			addWave("Next Wave (Wave " + wave + ")", wave);
		}

		return panelComponent.render(graphics);
	}

	private void addWave(String header, int wave)
	{
		final int[] monsters = WaveTable.monsters(wave);
		if (monsters == null)
		{
			return;
		}

		panelComponent.getChildren().add(TitleComponent.builder()
			.text(header)
			.color(config.waveHeaderColor())
			.build());

		for (int i = 0; i < monsters.length; i++)
		{
			final int level = monsters[i];
			int count = 1;
			while (i < monsters.length - 1 && monsters[i + 1] == level)
			{
				count++;
				i++;
			}

			String name = WaveTable.name(level, config.npcNaming() == NamingDisplayMode.COMPLEX);
			if (config.npcLevels())
			{
				name += " (" + level + ")";
			}

			panelComponent.getChildren().add(TitleComponent.builder()
				.text(count + "x " + name)
				.color(config.waveTextColor())
				.build());
		}
	}
}
