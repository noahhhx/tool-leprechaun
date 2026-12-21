package io.github.noahhhx.toolleprechaun.characterinfo;

import com.google.gson.Gson;
import io.github.noahhhx.toolleprechaun.common.CharacterFile;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Quest;
import net.runelite.api.Skill;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "[TL☘️] Character Info",
	description = "Writes the logged-in character's skills, gear, bank and quests to a JSON file for other tools",
	tags = {"character", "export", "json", "agent"}
)
public class CharacterInfoPlugin extends Plugin
{
	/** Write at most once per this many game ticks. */
	private static final int QUEST_REFRESH_TICKS = 100;
	private static final int MIN_TICKS_BETWEEN_WRITES = 5;

	@Inject
	private Client client;

	@Inject
	private ItemManager itemManager;

	@Inject
	private Gson gson;

	private SnapshotStore fileStore;
	private ExecutorService writer;

	// Everything below is touched only on the client thread, except `previous` (writer thread).
	private boolean dirty;
	private boolean questsDirty;
	private int ticksSinceWrite;
	private int ticksSinceQuests;
	private int lastQuestPoints = -1;
	private List<QuestInfo> quests;
	private List<ItemInfo> bankItems;
	private String bankSeenAt;
	private long bankAccount;
	private CharacterSnapshot previous;

	@Override
	protected void startUp()
	{
		fileStore = new SnapshotStore(gson, CharacterFile.path());
		writer = Executors.newSingleThreadExecutor(r ->
		{
			Thread t = new Thread(r, "character-info-writer");
			t.setDaemon(true);
			return t;
		});
		resetSession();
		if (client.getGameState() == GameState.LOGGED_IN)
		{
			dirty = true;
		}
	}

	@Override
	protected void shutDown()
	{
		markLoggedOut();
		writer.shutdown();
		try
		{
			writer.awaitTermination(2, TimeUnit.SECONDS);
		}
		catch (InterruptedException e)
		{
			Thread.currentThread().interrupt();
		}
		writer = null;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGGED_IN)
		{
			dirty = true;
		}
		else if (state == GameState.LOGIN_SCREEN)
		{
			markLoggedOut();
			resetSession();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		dirty = true;
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged event)
	{
		int id = event.getContainerId();
		if (id == InventoryID.BANK)
		{
			// The bank can only be read while it is open, which is exactly when this fires.
			bankItems = items(event.getItemContainer(), true);
			bankSeenAt = Instant.now().toString();
			bankAccount = client.getAccountHash();
			dirty = true;
		}
		else if (id == InventoryID.INV || id == InventoryID.WORN)
		{
			dirty = true;
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		ticksSinceWrite++;
		if (++ticksSinceQuests >= QUEST_REFRESH_TICKS)
		{
			ticksSinceQuests = 0;
			questsDirty = true;
		}
		ExecutorService target = writer;
		if (target == null || target.isShutdown())
		{
			return;
		}
		int questPoints = client.getVarpValue(VarPlayerID.QP);
		if (questPoints != lastQuestPoints)
		{
			lastQuestPoints = questPoints;
			questsDirty = true;
		}
		if (!dirty && !questsDirty)
		{
			return;
		}
		Player player = client.getLocalPlayer();
		if (ticksSinceWrite < MIN_TICKS_BETWEEN_WRITES || player == null || player.getName() == null)
		{
			return;
		}
		if (questsDirty)
		{
			quests = readQuests();
			questsDirty = false;
		}
		SnapshotInputs inputs = gather(player);
		dirty = false;
		ticksSinceWrite = 0;
		try
		{
			target.execute(() -> write(inputs));
		}
		catch (RejectedExecutionException e)
		{
			log.debug("Writer shut down; dropping snapshot");
		}
	}

	private void resetSession()
	{
		dirty = false;
		questsDirty = false;
		lastQuestPoints = -1;
		ticksSinceQuests = 0;
		quests = null;
		bankItems = null;
		bankSeenAt = null;
		bankAccount = 0;
		ticksSinceWrite = MIN_TICKS_BETWEEN_WRITES;
	}

	private SnapshotInputs gather(Player player)
	{
		List<SnapshotInputs.SkillInput> skills = new ArrayList<>();
		for (Skill skill : Skill.values())
		{
			if (skill == Skill.OVERALL)
			{
				continue;
			}
			skills.add(new SnapshotInputs.SkillInput(skill.getName(), client.getRealSkillLevel(skill),
				client.getBoostedSkillLevel(skill), client.getSkillExperience(skill)));
		}
		long hash = client.getAccountHash();
		boolean bankIsThisAccount = bankItems != null && bankAccount == hash;
		return SnapshotInputs.builder()
			.name(player.getName())
			.accountHash(hash)
			.accountType(client.getAccountType().name())
			.world(client.getWorld())
			.combatLevel(player.getCombatLevel())
			.questPoints(client.getVarpValue(VarPlayerID.QP))
			.skills(skills)
			.equipment(equipment())
			.inventory(items(client.getItemContainer(InventoryID.INV), false))
			.bankItems(bankIsThisAccount ? bankItems : null)
			.bankSeenAt(bankIsThisAccount ? bankSeenAt : null)
			.quests(quests)
			.build();
	}

	private List<ItemInfo> equipment()
	{
		List<ItemInfo> out = new ArrayList<>();
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn == null)
		{
			return out;
		}
		for (EquipmentInventorySlot slot : EquipmentInventorySlot.values())
		{
			Item item = worn.getItem(slot.getSlotIdx());
			if (item != null && item.getId() > 0 && item.getQuantity() > 0)
			{
				out.add(itemInfo(slot.name().toLowerCase(), item));
			}
		}
		return out;
	}

	private List<ItemInfo> items(ItemContainer container, boolean skipPlaceholders)
	{
		List<ItemInfo> out = new ArrayList<>();
		if (container == null)
		{
			return out;
		}
		for (Item item : container.getItems())
		{
			if (item.getId() <= 0 || item.getQuantity() <= 0)
			{
				continue;
			}
			if (skipPlaceholders && itemManager.getItemComposition(item.getId()).getPlaceholderTemplateId() != -1)
			{
				continue;
			}
			out.add(itemInfo(null, item));
		}
		return out;
	}

	private ItemInfo itemInfo(String slot, Item item)
	{
		ItemComposition composition = itemManager.getItemComposition(item.getId());
		return new ItemInfo(slot, item.getId(), composition.getName(), item.getQuantity(),
			itemManager.getItemPrice(item.getId()));
	}

	/** Runs the quest script for every quest, so only call it on the client thread. */
	private List<QuestInfo> readQuests()
	{
		List<QuestInfo> out = new ArrayList<>();
		for (Quest quest : Quest.values())
		{
			out.add(new QuestInfo(quest.getName(), quest.getState(client).name()));
		}
		return out;
	}

	private void write(SnapshotInputs inputs)
	{
		try
		{
			if (previous == null)
			{
				previous = fileStore.read();
			}
			previous = SnapshotFactory.build(inputs, previous, Instant.now());
			fileStore.write(previous);
		}
		catch (IOException | RuntimeException e)
		{
			log.warn("Could not write character info", e);
		}
	}

	private void markLoggedOut()
	{
		ExecutorService target = writer;
		if (target == null || target.isShutdown())
		{
			return;
		}
		try
		{
			target.execute(() ->
			{
				try
				{
					CharacterSnapshot last = previous != null ? previous : fileStore.read();
					if (last != null)
					{
						previous = SnapshotFactory.loggedOut(last, Instant.now());
						fileStore.write(previous);
					}
				}
				catch (IOException | RuntimeException e)
				{
					log.warn("Could not mark character logged out", e);
				}
			});
		}
		catch (RejectedExecutionException e)
		{
			log.debug("Writer shut down; skipping logged-out mark");
		}
	}
}
