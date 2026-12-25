package io.github.noahhhx.toolleprechaun.aoewarnings;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import net.runelite.api.GraphicsObject;
import org.junit.jupiter.api.Test;

class ActiveGraphicTest
{
	private final GraphicsObject object = mock(GraphicsObject.class);
	private final ActiveGraphic graphic = new ActiveGraphic(object, GroundGraphic.EZEKIEL_FINALE);

	@Test
	void queuedGraphicShowsFromOneTickBeforeItStarts()
	{
		when(object.getStartCycle()).thenReturn(1000);
		assertFalse(graphic.visible(969));
		assertTrue(graphic.visible(970));
		assertTrue(graphic.visible(1200));
	}

	@Test
	void finishedGraphicIsHidden()
	{
		when(object.getStartCycle()).thenReturn(1000);
		when(object.finished()).thenReturn(true);
		assertFalse(graphic.visible(1010));
	}
}
