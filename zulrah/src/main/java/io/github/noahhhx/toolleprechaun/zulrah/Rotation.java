package io.github.noahhhx.toolleprechaun.zulrah;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static io.github.noahhhx.toolleprechaun.zulrah.SpawnLocation.EAST;
import static io.github.noahhhx.toolleprechaun.zulrah.SpawnLocation.MIDDLE;
import static io.github.noahhhx.toolleprechaun.zulrah.SpawnLocation.SOUTH;
import static io.github.noahhhx.toolleprechaun.zulrah.SpawnLocation.WEST;
import static io.github.noahhhx.toolleprechaun.zulrah.ZulrahForm.MAGIC;
import static io.github.noahhhx.toolleprechaun.zulrah.ZulrahForm.MELEE;
import static io.github.noahhhx.toolleprechaun.zulrah.ZulrahForm.RANGE;

/**
 * The four fixed Zulrah rotations. The closing middle-range phase is left out
 * because it is the first phase of the next rotation.
 */
public enum Rotation
{
	ONE(
		p(RANGE, MIDDLE), p(MELEE, MIDDLE), p(MAGIC, MIDDLE), p(RANGE, SOUTH), p(MELEE, MIDDLE),
		p(MAGIC, WEST), p(RANGE, SOUTH), p(MAGIC, SOUTH), j(RANGE, WEST), p(MELEE, MIDDLE)),
	TWO(
		p(RANGE, MIDDLE), p(MELEE, MIDDLE), p(MAGIC, MIDDLE), p(RANGE, WEST), p(MAGIC, SOUTH),
		p(MELEE, MIDDLE), p(RANGE, EAST), p(MAGIC, SOUTH), j(RANGE, WEST), p(MELEE, MIDDLE)),
	THREE(
		p(RANGE, MIDDLE), p(RANGE, EAST), p(MELEE, MIDDLE), p(MAGIC, WEST), p(RANGE, SOUTH),
		p(MAGIC, EAST), p(RANGE, MIDDLE), p(RANGE, WEST), p(MAGIC, MIDDLE), j(MAGIC, EAST),
		p(MAGIC, MIDDLE)),
	FOUR(
		p(RANGE, MIDDLE), p(MAGIC, EAST), p(RANGE, SOUTH), p(MAGIC, WEST), p(MELEE, MIDDLE),
		p(RANGE, EAST), p(RANGE, SOUTH), p(MAGIC, WEST), p(RANGE, MIDDLE), p(MAGIC, MIDDLE),
		j(MAGIC, EAST), p(MAGIC, MIDDLE));

	private final List<Phase> phases;

	Rotation(Phase... phases)
	{
		this.phases = Collections.unmodifiableList(Arrays.asList(phases));
	}

	public List<Phase> getPhases()
	{
		return phases;
	}

	private static Phase p(ZulrahForm form, SpawnLocation location)
	{
		return new Phase(form, location, false);
	}

	private static Phase j(ZulrahForm form, SpawnLocation location)
	{
		return new Phase(form, location, true);
	}
}
