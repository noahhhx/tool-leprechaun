package io.github.noahhhx.toolleprechaun.zulrah;

import net.runelite.api.coords.LocalPoint;

public enum SpawnLocation
{
	MIDDLE(6720, 7616),
	EAST(8000, 7360),
	SOUTH(6720, 6208),
	WEST(5440, 7360);

	private static final int MAX_DISTANCE = 256;

	private final int x;
	private final int y;

	SpawnLocation(int x, int y)
	{
		this.x = x;
		this.y = y;
	}

	public LocalPoint toLocalPoint()
	{
		return new LocalPoint(x, y);
	}

	public static SpawnLocation nearest(LocalPoint point)
	{
		SpawnLocation best = null;
		long bestDistance = Long.MAX_VALUE;
		for (SpawnLocation location : values())
		{
			long dx = point.getX() - location.x;
			long dy = point.getY() - location.y;
			long distance = dx * dx + dy * dy;
			if (distance < bestDistance)
			{
				bestDistance = distance;
				best = location;
			}
		}
		return bestDistance <= (long) MAX_DISTANCE * MAX_DISTANCE ? best : null;
	}
}
