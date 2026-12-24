package io.github.noahhhx.toolleprechaun.aoewarnings;

import java.awt.Color;
import java.util.Optional;
import net.runelite.api.gameval.ObjectID;

public enum TileHazard
{
	OLM_ACID_POOL(ObjectID.OLM_ACID_POOL, new Color(69, 241, 44), WarningSource.OLM),
	OLM_CRYSTAL_ATTACK_SMALL(ObjectID.OLM_CRYSTAL_ATTACK_SMALL, new Color(255, 0, 84), WarningSource.OLM),
	WINTERTODT_SNOW(ObjectID.CLANWARS_SNOWFALLING, new Color(255, 0, 84), WarningSource.WINTERTODT);

	private final int objectId;
	private final Color colour;
	private final WarningSource source;

	TileHazard(int objectId, Color colour, WarningSource source)
	{
		this.objectId = objectId;
		this.colour = colour;
		this.source = source;
	}

	public Color getColour()
	{
		return colour;
	}

	public WarningSource getSource()
	{
		return source;
	}

	public static Optional<TileHazard> of(int objectId)
	{
		for (TileHazard hazard : values())
		{
			if (hazard.objectId == objectId)
			{
				return Optional.of(hazard);
			}
		}
		return Optional.empty();
	}
}
