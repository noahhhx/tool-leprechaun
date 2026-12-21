package io.github.noahhhx.toolleprechaun.characterinfo;

import lombok.Value;

/** {@code state} is NOT_STARTED, IN_PROGRESS or FINISHED. */
@Value
public class QuestInfo
{
	String name;
	String state;
}
