package io.github.noahhhx.toolleprechaun.characterinfo;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/** Plain values gathered from the client; no RuneLite types, so the snapshot logic stays testable. */
@Value
@Builder
public class SnapshotInputs
{
	String name;
	long accountHash;
	String accountType;
	int world;
	int combatLevel;
	int questPoints;
	List<SkillInput> skills;
	List<ItemInfo> equipment;
	List<ItemInfo> inventory;
	/** The bank contents read while the bank was open, or null if it has not been open. */
	List<ItemInfo> bankItems;
	/** ISO-8601 time {@code bankItems} was read. */
	String bankSeenAt;
	/** Null when quest states were not read. */
	List<QuestInfo> quests;

	@Value
	public static class SkillInput
	{
		String name;
		int level;
		int boostedLevel;
		int xp;
	}
}
