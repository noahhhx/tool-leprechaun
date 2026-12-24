package io.github.noahhhx.toolleprechaun.aoewarnings;

import java.awt.Color;

final class BombColours
{
	static final Color SAFE = Color.decode("#00cc00");
	static final Color CAUTION = Color.decode("#ffff00");
	static final Color WARNING = Color.decode("#ff9933");
	static final Color DANGER = Color.decode("#ff6600");
	static final Color LETHAL = Color.decode("#cc0000");

	private BombColours()
	{
	}

	/** Colour of a bomb by how far the player stands from it, in tiles. */
	static Color forDistance(int dx, int dy)
	{
		switch (Math.max(Math.abs(dx), Math.abs(dy)))
		{
			case 0:
				return LETHAL;
			case 1:
				return DANGER;
			case 2:
				return WARNING;
			case 3:
				return CAUTION;
			default:
				return SAFE;
		}
	}

	/** Heatmap weight of a tile at an offset from a bomb: 4 at the centre down to 1 at the edge. */
	static int severity(int dx, int dy)
	{
		switch (Math.max(Math.abs(dx), Math.abs(dy)))
		{
			case 0:
				return 4;
			case 1:
				return 3;
			case 2:
				return 2;
			default:
				return 1;
		}
	}

	/** Heatmap colour for a tile whose bomb weights sum to total. */
	static Color forTotalSeverity(int total)
	{
		if (total >= 5)
		{
			return LETHAL;
		}
		switch (total)
		{
			case 4:
				return DANGER;
			case 3:
				return WARNING;
			case 2:
				return CAUTION;
			default:
				return SAFE;
		}
	}
}
