package io.github.noahhhx.toolleprechaun.familiar;

import java.nio.file.Path;

/** Builds the system-prompt text that points an agent at the Character Info plugin's JSON file. */
public final class CharacterContext
{
	private CharacterContext()
	{
	}

	public static String instructions(Path file)
	{
		return "The user plays Old School RuneScape. Their character's data is a JSON file at "
			+ file.toAbsolutePath() + ", written by the \"Character Info\" RuneLite plugin. "
			+ "Read it with a file tool before answering any question about their character, and read it again "
			+ "for each new question: it updates live while they play. "
			+ "Fields: name, accountType, world, combatLevel, totalLevel, totalXp, questPoints; "
			+ "skills[] (name, level, boostedLevel, xp, nextLevelXp, xpToNextLevel; level 99 counts toward 200M xp); "
			+ "equipment[] (slot, id, name, quantity, gePrice); inventory[] (same fields as equipment, no slot); "
			+ "bank (seenAt, items[], totalGeValue); quests[] (name, state NOT_STARTED/IN_PROGRESS/FINISHED). "
			+ "gePrice is per item, in coins. "
			+ "The bank is only what it held the last time the player opened it (bank.seenAt), so say that it may be "
			+ "out of date, and if bank is missing tell them to open their bank once. "
			+ "The file holds only the most recently logged-in character, so after an account switch the bank may be absent. "
			+ "updatedAt and loggedIn show how fresh the file is; if loggedIn is false the data is from their last session. "
			+ "If the file does not exist, tell the user to enable the Character Info plugin in RuneLite.";
	}
}
