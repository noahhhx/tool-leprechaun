package io.github.noahhhx.toolleprechaun.aoewarnings;

public enum Zone
{
	ANYWHERE(0),
	RAIDS(0),
	GROTESQUE_GUARDIANS(6727),
	VERZIK(12611);

	private final int region;

	Zone(int region)
	{
		this.region = region;
	}

	public boolean accepts(int[] mapRegions, boolean inRaid)
	{
		switch (this)
		{
			case ANYWHERE:
				return true;
			case RAIDS:
				return inRaid;
			default:
				for (int mapRegion : mapRegions)
				{
					if (mapRegion == region)
					{
						return true;
					}
				}
				return false;
		}
	}
}
