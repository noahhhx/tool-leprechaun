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

import java.awt.Color;

/** Which protection prayers a tile needs, and how it is drawn. */
enum TileSafety
{
	NONE(0, Color.WHITE, null, Color.WHITE),
	MELEE(1, Color.RED, null, Color.RED),
	RANGED(2, Color.GREEN, null, Color.GREEN),
	MAGIC(4, Color.BLUE, null, Color.BLUE),
	MELEE_RANGED(3, Color.RED, Color.GREEN, Color.YELLOW),
	MELEE_MAGIC(5, Color.RED, Color.BLUE, Color.MAGENTA),
	RANGED_MAGIC(6, Color.GREEN, Color.BLUE, Color.CYAN),
	/** Cannot be protected against, so it is not drawn. */
	ALL(7, null, null, null),
	/** Where Zuk's shield will be. It needs no prayer; it only shares a colour with ranged. */
	ZUK_SHIELD_PREDICTION(-1, Color.GREEN, null, Color.GREEN);

	private static final int MELEE_BIT = 1;
	private static final int RANGED_BIT = 2;
	private static final int MAGIC_BIT = 4;

	private static final TileSafety[] BY_MASK = new TileSafety[8];

	static
	{
		for (TileSafety safety : values())
		{
			if (safety.mask >= 0)
			{
				BY_MASK[safety.mask] = safety;
			}
		}
	}

	private final int mask;
	private final Color edge;
	private final Color dashedEdge;
	private final Color fill;

	TileSafety(int mask, Color edge, Color dashedEdge, Color fill)
	{
		this.mask = mask;
		this.edge = edge;
		this.dashedEdge = dashedEdge;
		this.fill = fill;
	}

	TileSafety with(Attack attack)
	{
		if (this == ZUK_SHIELD_PREDICTION)
		{
			return this;
		}

		switch (attack)
		{
			case MELEE:
				return BY_MASK[mask | MELEE_BIT];
			case RANGED:
				return BY_MASK[mask | RANGED_BIT];
			case MAGIC:
				return BY_MASK[mask | MAGIC_BIT];
			default:
				return this;
		}
	}

	/** A blob attacks with either ranged or magic, so it only adds magic when neither is already needed. */
	TileSafety with(MonsterType type)
	{
		if (type == MonsterType.BLOB)
		{
			return (mask & (RANGED_BIT | MAGIC_BIT)) != 0 ? this : with(Attack.MAGIC);
		}
		return with(type.getDefaultAttack());
	}

	boolean isDrawn()
	{
		return edge != null;
	}

	Color getEdge()
	{
		return edge;
	}

	/** Drawn dashed over {@link #getEdge()} when a tile needs two prayers; {@code null} otherwise. */
	Color getDashedEdge()
	{
		return dashedEdge;
	}

	Color getFill()
	{
		return fill;
	}
}
