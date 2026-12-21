package io.github.noahhhx.toolleprechaun.characterinfo;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.runelite.api.Experience;

/** Turns plain inputs into a {@link CharacterSnapshot}. */
public final class SnapshotFactory
{
	static final int MAX_XP = 200_000_000;
	static final int MAX_LEVEL = 99;

	private SnapshotFactory()
	{
	}

	/**
	 * @param previous the last snapshot written for this character, or null. Its bank and quests carry
	 *                 over when the inputs have none and it belongs to the same account.
	 */
	public static CharacterSnapshot build(SnapshotInputs in, CharacterSnapshot previous, Instant now)
	{
		boolean sameAccount = previous != null && previous.getAccountHash() == in.getAccountHash();
		List<SkillInfo> skills = new ArrayList<>();
		int totalLevel = 0;
		long totalXp = 0;
		for (SnapshotInputs.SkillInput s : in.getSkills())
		{
			skills.add(skill(s));
			totalLevel += s.getLevel();
			totalXp += s.getXp();
		}

		BankInfo bank = null;
		if (in.getBankItems() != null)
		{
			long value = 0;
			for (ItemInfo item : in.getBankItems())
			{
				value += item.getGePrice() * item.getQuantity();
			}
			bank = new BankInfo(in.getBankSeenAt(), immutable(in.getBankItems()), value);
		}
		else if (sameAccount)
		{
			bank = previous.getBank();
		}

		List<QuestInfo> quests = in.getQuests();
		if (quests == null && sameAccount)
		{
			quests = previous.getQuests();
		}

		return CharacterSnapshot.builder()
			.schemaVersion(CharacterSnapshot.SCHEMA_VERSION)
			.updatedAt(now.toString())
			.loggedIn(true)
			.name(in.getName())
			.accountHash(in.getAccountHash())
			.accountType(in.getAccountType())
			.world(in.getWorld())
			.combatLevel(in.getCombatLevel())
			.totalLevel(totalLevel)
			.totalXp(totalXp)
			.questPoints(in.getQuestPoints())
			.skills(immutable(skills))
			.equipment(immutable(in.getEquipment()))
			.inventory(immutable(in.getInventory()))
			.bank(bank)
			.quests(quests == null ? null : immutable(quests))
			.build();
	}

	public static CharacterSnapshot loggedOut(CharacterSnapshot previous, Instant now)
	{
		return previous.toBuilder().loggedIn(false).updatedAt(now.toString()).build();
	}

	static SkillInfo skill(SnapshotInputs.SkillInput s)
	{
		if (s.getLevel() >= MAX_LEVEL)
		{
			// 99 is not the end of the road: the next milestone is 200M xp.
			if (s.getXp() >= MAX_XP)
			{
				return new SkillInfo(s.getName(), s.getLevel(), s.getBoostedLevel(), s.getXp(), null, null);
			}
			return new SkillInfo(s.getName(), s.getLevel(), s.getBoostedLevel(), s.getXp(), MAX_XP, MAX_XP - s.getXp());
		}
		int next = Experience.getXpForLevel(s.getLevel() + 1);
		return new SkillInfo(s.getName(), s.getLevel(), s.getBoostedLevel(), s.getXp(), next, next - s.getXp());
	}

	private static <T> List<T> immutable(List<T> list)
	{
		return Collections.unmodifiableList(new ArrayList<>(list));
	}
}
