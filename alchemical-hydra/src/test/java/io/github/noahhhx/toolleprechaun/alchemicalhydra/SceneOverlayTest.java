package io.github.noahhhx.toolleprechaun.alchemicalhydra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import net.runelite.api.NPC;
import net.runelite.api.WorldView;
import net.runelite.api.coords.WorldArea;
import net.runelite.api.coords.WorldPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SceneOverlayTest
{
	private static final int BASE_X = 6400;
	private static final int BASE_Y = 1280;

	private final WorldView worldView = mock(WorldView.class);

	/** Puts the red fountain's 8x8 chunk of the template room at chunk (2, 3) of an instance elsewhere. */
	@BeforeEach
	void setUp()
	{
		final int[][][] chunks = new int[4][13][13];
		for (int[][] plane : chunks)
		{
			for (int[] column : plane)
			{
				Arrays.fill(column, -1);
			}
		}
		chunks[0][2][3] = (1371 / 8) << 14 | (10263 / 8) << 3;

		when(worldView.isInstance()).thenReturn(true);
		when(worldView.getBaseX()).thenReturn(BASE_X);
		when(worldView.getBaseY()).thenReturn(BASE_Y);
		when(worldView.getInstanceTemplateChunks()).thenReturn(chunks);
	}

	private static NPC hydraAt(int x, int y)
	{
		final NPC npc = mock(NPC.class);
		when(npc.getWorldArea()).thenReturn(new WorldArea(x, y, 6, 6, 0));
		return npc;
	}

	@Test
	void theHydraIsOnTheFountainWhenItStandsOnItInTheInstance()
	{
		final WorldPoint fountain = SceneOverlay.instanceFountain(worldView, HydraPhase.POISON);
		assertEquals(new WorldPoint(BASE_X + 2 * 8 + 1371 % 8, BASE_Y + 3 * 8 + 10263 % 8, 0), fountain);

		assertTrue(SceneOverlay.isOnFountain(hydraAt(fountain.getX() - 2, fountain.getY() - 2), fountain));
		assertFalse(SceneOverlay.isOnFountain(hydraAt(fountain.getX() + 1, fountain.getY()), fountain));
	}

	@Test
	void theLastPhaseHasNoFountain()
	{
		assertNull(SceneOverlay.instanceFountain(worldView, HydraPhase.ENRAGED));
		assertFalse(SceneOverlay.isOnFountain(hydraAt(BASE_X, BASE_Y), null));
	}
}
