/*
 * Copyright (c) 2018, Woox <https://github.com/wooxsolo>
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

import java.util.function.Predicate;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;

/**
 * The normal NPC travelling pattern. RuneLite dropped {@code WorldArea.calculateNextTravellingPoint},
 * so this is that method rebuilt on {@link WorldArea#canTravelInDirection}.
 */
final class NpcPathing
{
	private NpcPathing()
	{
	}

	/**
	 * Where {@code from} stands after one tick of walking toward {@code target}, stopping at melee
	 * distance. Returns {@code from} itself when it does not move, and {@code null} when the step
	 * cannot be predicted (the areas overlap, or the target is outside the scene).
	 */
	static WorldArea nextStep(WorldView wv, WorldArea from, WorldArea target, Predicate<? super WorldPoint> passable)
	{
		if (from.getPlane() != target.getPlane() || from.intersectsWith(target))
		{
			return null;
		}

		final int dx = target.getX() - from.getX();
		final int dy = target.getY() - from.getY();
		final int axisX = axisDistance(from.getX(), from.getWidth(), target.getX(), target.getWidth());
		final int axisY = axisDistance(from.getY(), from.getHeight(), target.getY(), target.getHeight());
		if (axisX + axisY == 1)
		{
			return from;
		}

		final LocalPoint lp = LocalPoint.fromWorld(wv, from.getX(), from.getY());
		if (lp == null
			|| lp.getSceneX() + dx < 0 || lp.getSceneX() + dx >= wv.getSizeX()
			|| lp.getSceneY() + dy < 0 || lp.getSceneY() + dy >= wv.getSizeY())
		{
			return null;
		}

		final int dxSig = Integer.signum(dx);
		final int dySig = Integer.signum(dy);
		if (axisX == 1 && axisY == 1)
		{
			// Diagonal to the target and wanting to stop at melee distance: only the x axis is tried.
			if (from.canTravelInDirection(wv, dxSig, 0, passable))
			{
				return step(from, dxSig, 0);
			}
		}
		else if (from.canTravelInDirection(wv, dxSig, dySig, passable))
		{
			return step(from, dxSig, dySig);
		}
		else if (dx != 0 && from.canTravelInDirection(wv, dxSig, 0, passable))
		{
			return step(from, dxSig, 0);
		}
		else if (dy != 0 && Math.max(Math.abs(dx), Math.abs(dy)) > 1
			&& from.canTravelInDirection(wv, 0, dySig, passable))
		{
			// NPCs do not walk along the y axis when the target is one tile away or less.
			return step(from, 0, dySig);
		}

		return from;
	}

	private static WorldArea step(WorldArea from, int dx, int dy)
	{
		return new WorldArea(from.getX() + dx, from.getY() + dy, from.getWidth(), from.getHeight(), from.getPlane());
	}

	/** The gap between two spans along one axis, as {@code WorldArea} measures it. */
	private static int axisDistance(int start, int size, int otherStart, int otherSize)
	{
		return Math.abs(comparisonPoint(start, size, otherStart) - comparisonPoint(otherStart, otherSize, start));
	}

	private static int comparisonPoint(int start, int size, int otherStart)
	{
		if (otherStart <= start)
		{
			return start;
		}
		if (otherStart >= start + size - 1)
		{
			return start + size - 1;
		}
		return otherStart;
	}
}
