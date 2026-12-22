package io.github.noahhhx.toolleprechaun.zulrah;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.NpcID;

@Getter
@RequiredArgsConstructor
public enum ZulrahForm
{
	RANGE(NpcID.SNAKEBOSS_BOSS_RANGED),
	MELEE(NpcID.SNAKEBOSS_BOSS_MELEE),
	MAGIC(NpcID.SNAKEBOSS_BOSS_MAGIC);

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
