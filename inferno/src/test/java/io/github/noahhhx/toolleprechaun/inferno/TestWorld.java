package io.github.noahhhx.toolleprechaun.inferno;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import net.runelite.api.CollisionData;
import net.runelite.api.CollisionDataFlag;
import net.runelite.api.IndexedObjectSet;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.api.Scene;
import net.runelite.api.Tile;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;

/** A flat 104x104 scene on plane 0, with collision flags the test can set. */
final class TestWorld
{
	static final int BASE = 3000;
	static final int SIZE = 104;

	/** Line of sight only looks at tiles that exist, so these cover the part of the scene the tests use. */
	private static final int TILES_BUILT = 72;
	private static final Tile[][][] TILES = new Tile[1][SIZE][SIZE];

	static
	{
		for (int x = 0; x < TILES_BUILT; x++)
		{
			for (int y = 0; y < TILES_BUILT; y++)
			{
				final Tile tile = mock(Tile.class);
				when(tile.getPlane()).thenReturn(0);
				when(tile.getSceneLocation()).thenReturn(new Point(x, y));
				TILES[0][x][y] = tile;
			}
		}
	}

	final int[][] flags = new int[SIZE][SIZE];
	final WorldView view = mock(WorldView.class);

	TestWorld()
	{
		final CollisionData data = mock(CollisionData.class);
		when(data.getFlags()).thenReturn(flags);
		final Scene scene = mock(Scene.class);
		when(scene.getTiles()).thenReturn(TILES);
		when(view.getScene()).thenReturn(scene);
		when(view.getCollisionMaps()).thenReturn(new CollisionData[]{data});
		when(view.getBaseX()).thenReturn(BASE);
		when(view.getBaseY()).thenReturn(BASE);
		when(view.getSizeX()).thenReturn(SIZE);
		when(view.getSizeY()).thenReturn(SIZE);
		when(view.getPlane()).thenReturn(0);
		when(view.getId()).thenReturn(WorldView.TOPLEVEL);
	}

	/** The tile at the given scene coordinates. */
	static WorldPoint tile(int sceneX, int sceneY)
	{
		return new WorldPoint(BASE + sceneX, BASE + sceneY, 0);
	}

	static WorldArea area(int sceneX, int sceneY, int size)
	{
		return new WorldArea(BASE + sceneX, BASE + sceneY, size, size, 0);
	}

	void block(int sceneX, int sceneY)
	{
		flags[sceneX][sceneY] |= CollisionDataFlag.BLOCK_MOVEMENT_FULL;
	}

	@SuppressWarnings("unchecked")
	void setNpcs(List<NPC> npcs)
	{
		final IndexedObjectSet<NPC> set = mock(IndexedObjectSet.class);
		when(set.iterator()).thenAnswer(invocation -> npcs.iterator());
		when(view.npcs()).thenReturn((IndexedObjectSet) set);
	}
}
