package io.github.noahhhx.toolleprechaun.characterinfo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SnapshotFactoryTest
{
	private static final int NEXT_71 = 814_445; // OSRS xp table: level 71
	private static final Instant NOW = Instant.parse("2026-12-21T15:00:00Z");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static SnapshotInputs.SnapshotInputsBuilder inputs(long hash)
	{
		return SnapshotInputs.builder()
			.name("Zezima")
			.accountHash(hash)
			.accountType("IRONMAN")
			.world(301)
			.combatLevel(90)
			.questPoints(120)
			.skills(Arrays.asList(
				new SnapshotInputs.SkillInput("Slayer", 70, 70, 737_627),
				new SnapshotInputs.SkillInput("Woodcutting", 99, 99, 13_100_000),
				new SnapshotInputs.SkillInput("Cooking", 99, 99, 200_000_000)))
			.equipment(Collections.singletonList(new ItemInfo("weapon", 4151, "Abyssal whip", 1, 1_500_000)))
			.inventory(Collections.singletonList(new ItemInfo(null, 1511, "Logs", 5, 100)));
	}

	private static List<ItemInfo> bank()
	{
		return Arrays.asList(new ItemInfo(null, 1511, "Logs", 1000, 100), new ItemInfo(null, 995, "Coins", 5000, 1));
	}

	@Test
	void computesXpToNextLevel()
	{
		CharacterSnapshot snap = SnapshotFactory.build(inputs(1).build(), null, NOW);
		SkillInfo slayer = snap.getSkills().get(0);
		assertEquals(737_627, slayer.getXp());
		assertEquals(Integer.valueOf(NEXT_71), slayer.getNextLevelXp());
		assertEquals(Integer.valueOf(NEXT_71 - 737_627), slayer.getXpToNextLevel());
	}

	@Test
	void level99TargetsTwoHundredMillion()
	{
		CharacterSnapshot snap = SnapshotFactory.build(inputs(1).build(), null, NOW);
		assertEquals(Integer.valueOf(200_000_000 - 13_100_000), snap.getSkills().get(1).getXpToNextLevel());
		assertNull(snap.getSkills().get(2).getXpToNextLevel());
		assertNull(snap.getSkills().get(2).getNextLevelXp());
	}

	@Test
	void totalsAndMetadata()
	{
		CharacterSnapshot snap = SnapshotFactory.build(inputs(1).build(), null, NOW);
		assertEquals(268, snap.getTotalLevel());
		assertEquals(737_627L + 13_100_000L + 200_000_000L, snap.getTotalXp());
		assertEquals("2026-12-21T15:00:00Z", snap.getUpdatedAt());
		assertTrue(snap.isLoggedIn());
		assertNull(snap.getBank());
	}

	@Test
	void bankValueIsPriceTimesQuantity()
	{
		SnapshotInputs in = inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z").build();
		BankInfo bank = SnapshotFactory.build(in, null, NOW).getBank();
		assertEquals(105_000, bank.getTotalGeValue());
		assertEquals("2026-12-21T14:00:00Z", bank.getSeenAt());
	}

	@Test
	void bankCarriesOverFromSameAccount()
	{
		CharacterSnapshot first = SnapshotFactory.build(
			inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z").build(), null, NOW);
		CharacterSnapshot later = SnapshotFactory.build(inputs(1).build(), first, NOW.plusSeconds(60));
		assertEquals(first.getBank(), later.getBank());
		assertEquals("2026-12-21T15:01:00Z", later.getUpdatedAt());
	}

	@Test
	void bankDoesNotCarryAcrossAccounts()
	{
		CharacterSnapshot first = SnapshotFactory.build(
			inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z").build(), null, NOW);
		assertNull(SnapshotFactory.build(inputs(2).build(), first, NOW).getBank());
	}

	@Test
	void newBankReplacesOldOne()
	{
		CharacterSnapshot first = SnapshotFactory.build(
			inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z").build(), null, NOW);
		SnapshotInputs in = inputs(1).bankItems(Collections.<ItemInfo>emptyList()).bankSeenAt("2026-12-21T15:00:00Z").build();
		assertTrue(SnapshotFactory.build(in, first, NOW).getBank().getItems().isEmpty());
	}

	@Test
	void questsCarryOver()
	{
		List<QuestInfo> quests = Collections.singletonList(new QuestInfo("Cook's Assistant", "FINISHED"));
		CharacterSnapshot first = SnapshotFactory.build(inputs(1).quests(quests).build(), null, NOW);
		assertEquals(quests, SnapshotFactory.build(inputs(1).build(), first, NOW).getQuests());
	}

	@Test
	void logoutKeepsDataAndFlipsFlag()
	{
		CharacterSnapshot first = SnapshotFactory.build(
			inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z").build(), null, NOW);
		CharacterSnapshot out = SnapshotFactory.loggedOut(first, NOW.plusSeconds(5));
		assertFalse(out.isLoggedIn());
		assertEquals(first.getBank(), out.getBank());
		assertEquals("Zezima", out.getName());
	}

	@Test
	void storeRoundTripsAtomically(@TempDir Path dir) throws IOException
	{
		SnapshotStore store = new SnapshotStore(GSON, dir.resolve("nested").resolve("character.json"));
		assertNull(store.read());
		CharacterSnapshot snap = SnapshotFactory.build(
			inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z").build(), null, NOW);
		store.write(snap);
		store.write(snap);
		assertEquals(snap, store.read());
		try (java.util.stream.Stream<Path> files = Files.list(dir.resolve("nested")))
		{
			assertEquals(1, files.count());
		}
	}

	@Test
	void jsonShape()
	{
		CharacterSnapshot snap = SnapshotFactory.build(
			inputs(1).bankItems(bank()).bankSeenAt("2026-12-21T14:00:00Z")
				.quests(Collections.singletonList(new QuestInfo("Cook's Assistant", "FINISHED"))).build(), null, NOW);
		String json = GSON.toJson(snap);
		System.out.println("SAMPLE-JSON-BEGIN\n" + json + "\nSAMPLE-JSON-END");
		JsonObject root = GSON.fromJson(json, JsonObject.class);
		assertEquals(1, root.get("schemaVersion").getAsInt());
		assertEquals(NEXT_71 - 737_627, root.getAsJsonArray("skills").get(0).getAsJsonObject().get("xpToNextLevel").getAsInt());
		assertEquals(105_000, root.getAsJsonObject("bank").get("totalGeValue").getAsLong());
		assertFalse(root.getAsJsonArray("skills").get(2).getAsJsonObject().has("xpToNextLevel"));
	}
}
