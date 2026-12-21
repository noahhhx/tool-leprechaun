package io.github.noahhhx.toolleprechaun.zulrah;

import lombok.Value;

@Value
public class Phase
{
	ZulrahForm form;
	SpawnLocation location;
	boolean jad;

	public boolean matches(ZulrahForm otherForm, SpawnLocation otherLocation)
	{
		return form == otherForm && location == otherLocation;
	}
}
