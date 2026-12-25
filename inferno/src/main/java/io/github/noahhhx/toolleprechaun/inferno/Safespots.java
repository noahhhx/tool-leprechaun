/*
 * Copyright (c) 2019, Jacky <liangj97@gmail.com>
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

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldPoint;

/** Which prayers each tile around the player needs, given where the monsters can reach. */
final class Safespots
{
	private Safespots()
	{
	}

	/**
	 * @param npcs the monsters to check
	 * @param checkSize the width of the square of tiles around {@code center} to check
	 * @param obstacles tiles that monsters cannot walk through; these are left out
	 */
	static Map<WorldPoint, TileSafety> compute(WorldView wv, WorldPoint center, int checkSize,
		Collection<InfernoNpc> npcs, Set<WorldPoint> obstacles)
	{
		final Map<WorldPoint, TileSafety> safety = new HashMap<>();
		if (npcs.isEmpty())
		{
			return safety;
		}

		// A blob's prayer depends on the others, so it goes last.
		final List<InfernoNpc> ordered = new ArrayList<>(npcs.size());
		npcs.stream().filter(npc -> npc.getType() != MonsterType.BLOB).forEach(ordered::add);
		npcs.stream().filter(npc -> npc.getType() == MonsterType.BLOB).forEach(ordered::add);

		final int radius = checkSize / 2;
		for (int x = -radius; x <= radius; x++)
		{
			for (int y = -radius; y <= radius; y++)
			{
				final WorldPoint tile = center.dx(x).dy(y);
				if (obstacles.contains(tile))
				{
					continue;
				}

				TileSafety tileSafety = TileSafety.NONE;
				for (InfernoNpc npc : ordered)
				{
					if (npc.reach(wv, tile, obstacles) == InfernoNpc.Reach.SAFE)
					{
						continue;
					}

					tileSafety = tileSafety.with(npc.getType());
					// Jad can be prayed against from afar, so only its melee range marks a tile.
					if (npc.getType() == MonsterType.JAD && npc.getNpc().getWorldArea().isInMeleeDistance(tile))
					{
						tileSafety = tileSafety.with(Attack.MELEE);
					}
				}
				safety.put(tile, tileSafety);
			}
		}

		return safety;
	}
}
