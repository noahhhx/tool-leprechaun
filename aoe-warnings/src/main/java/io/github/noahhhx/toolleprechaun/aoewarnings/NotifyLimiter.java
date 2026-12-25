package io.github.noahhhx.toolleprechaun.aoewarnings;

import java.util.EnumMap;
import java.util.Map;

/** Lets one notification through per source per game tick. */
class NotifyLimiter
{
	private final Map<WarningSource, Integer> lastTick = new EnumMap<>(WarningSource.class);

	boolean allow(WarningSource source, int tick)
	{
		Integer last = lastTick.put(source, tick);
		return last == null || last != tick;
	}

	void clear()
	{
		lastTick.clear();
	}
}
