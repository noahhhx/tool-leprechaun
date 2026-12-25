package io.github.noahhhx.toolleprechaun.inferno;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import net.runelite.api.NPC;
import net.runelite.api.coords.WorldArea;

/** An NPC mock that can move and animate. */
final class FakeNpc
{
	static final int NO_ANIMATION = -1;

	final NPC npc = mock(NPC.class);
	private final int size;
	private WorldArea area;
	private int animation = NO_ANIMATION;

	FakeNpc(int npcId, int sceneX, int sceneY, int size)
	{
		this.size = size;
		this.area = TestWorld.area(sceneX, sceneY, size);
		when(npc.getId()).thenReturn(npcId);
		when(npc.getWorldArea()).thenAnswer(invocation -> area);
		when(npc.getWorldLocation()).thenAnswer(invocation -> area.toWorldPoint());
		when(npc.getAnimation()).thenAnswer(invocation -> animation);
	}

	void moveTo(int sceneX, int sceneY)
	{
		area = TestWorld.area(sceneX, sceneY, size);
	}

	void animate(int animationId)
	{
		animation = animationId;
	}
}
