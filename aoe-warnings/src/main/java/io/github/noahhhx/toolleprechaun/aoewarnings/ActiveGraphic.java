package io.github.noahhhx.toolleprechaun.aoewarnings;

import lombok.Value;
import net.runelite.api.GraphicsObject;

@Value
class ActiveGraphic
{
	private static final int CYCLES_PER_TICK = 30;

	GraphicsObject object;
	GroundGraphic type;

	/** Some attacks queue every wave at once, so a graphic shows only from a tick before it starts. */
	boolean visible(int gameCycle)
	{
		return !object.finished() && object.getStartCycle() - gameCycle <= CYCLES_PER_TICK;
	}
}
