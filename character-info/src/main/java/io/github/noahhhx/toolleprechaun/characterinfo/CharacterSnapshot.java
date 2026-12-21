package io.github.noahhhx.toolleprechaun.characterinfo;

import java.util.List;
import lombok.Builder;
import lombok.Value;

/** The JSON document the plugin writes. Absent (null) fields are omitted from the JSON. */
@Value
@Builder(toBuilder = true)
public class CharacterSnapshot
{
	public static final int SCHEMA_VERSION = 1;

	int schemaVersion;
	String updatedAt;
	boolean loggedIn;
	String name;
	long accountHash;
	String accountType;
	int world;
	int combatLevel;
	int totalLevel;
	long totalXp;
	int questPoints;
	List<SkillInfo> skills;
	List<ItemInfo> equipment;
	List<ItemInfo> inventory;
	/** Null until the bank has been opened once on this account. */
	BankInfo bank;
	/** Null until quest states have been read. */
	List<QuestInfo> quests;
}
