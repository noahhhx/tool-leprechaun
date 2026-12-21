package io.github.noahhhx.toolleprechaun.zulrah;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ZulrahForm
{
	RANGE(2042),
	MELEE(2043),
	MAGIC(2044);

	private final int npcId;

	public static ZulrahForm fromNpcId(int npcId)
	{
		for (ZulrahForm form : values())
		{
			if (form.npcId == npcId)
			{
				return form;
			}
		}
		return null;
	}
}
