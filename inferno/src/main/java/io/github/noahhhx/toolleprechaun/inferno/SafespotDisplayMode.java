package io.github.noahhhx.toolleprechaun.inferno;

public enum SafespotDisplayMode
{
	OFF("Off"),
	INDIVIDUAL_TILES("Individual tiles"),
	AREA("Area");

	private final String name;

	SafespotDisplayMode(String name)
	{
		this.name = name;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
