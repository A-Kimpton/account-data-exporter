package io.kimpton.accountdataexporter;

import io.kimpton.accountdataexporter.exporters.AchievementDiaryBuilder;
import io.kimpton.accountdataexporter.exporters.CombatAchievementBuilder;
import io.kimpton.accountdataexporter.exporters.EffectsBuilder;
import io.kimpton.accountdataexporter.exporters.GiantsFoundryBuilder;
import io.kimpton.accountdataexporter.exporters.GrandExchangeBuilder;
import io.kimpton.accountdataexporter.exporters.BankTagsBuilder;
import io.kimpton.accountdataexporter.exporters.HunterRumourBuilder;
import io.kimpton.accountdataexporter.exporters.InventorySetupsBuilder;
import io.kimpton.accountdataexporter.exporters.QuestsBuilder;
import io.kimpton.accountdataexporter.exporters.SlayerBuilder;
import io.kimpton.accountdataexporter.model.Animation;
import io.kimpton.accountdataexporter.model.Camera;
import io.kimpton.accountdataexporter.model.Container;
import io.kimpton.accountdataexporter.model.GrandExchange;
import io.kimpton.accountdataexporter.model.ItemStack;
import io.kimpton.accountdataexporter.model.Location;
import io.kimpton.accountdataexporter.model.SkillStat;
import io.kimpton.accountdataexporter.model.Snapshot;
import io.kimpton.accountdataexporter.model.Status;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.ScriptID;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.ItemManager;

/** Reads the current game state on the client thread and assembles a typed {@link Snapshot}.
 *  Section builders honour the config toggles; a disabled section is left null and omitted. */
@Singleton
class SnapshotService
{
	// Semantic schema version: major = breaking shape change, minor = new top-level
	// content block, patch = additive fields on an existing block. 1.0.0 = launch.
	static final String SCHEMA_VERSION = "1.7.0";
	static final String EXPORT_VERSION = "0.10.0";

	@Inject
	private Client client;

	@Inject
	private ItemManager itemManager;

	@Inject
	private GrandExchangeBuilder grandExchangeBuilder;

	@Inject
	private QuestsBuilder questsBuilder;

	@Inject
	private EffectsBuilder effectsBuilder;

	@Inject
	private GiantsFoundryBuilder giantsFoundryBuilder;

	@Inject
	private AchievementDiaryBuilder achievementDiaryBuilder;

	@Inject
	private CombatAchievementBuilder combatAchievementBuilder;

	@Inject
	private SlayerBuilder slayerBuilder;

	@Inject
	private HunterRumourBuilder hunterRumourBuilder;

	@Inject
	private BankTagsBuilder bankTagsBuilder;

	@Inject
	private InventorySetupsBuilder inventorySetupsBuilder;

	@Inject
	private CombatTracker combatTracker;

	private final ContainerCache inventoryCache = new ContainerCache();
	private final ContainerCache equipmentCache = new ContainerCache();
	private final ContainerCache bankCache = new ContainerCache();
	private final ContainerCache seedVaultCache = new ContainerCache();
	private final ContainerCache lootingBagCache = new ContainerCache();
	private final ContainerCache seedBoxCache = new ContainerCache();
	private final ContainerCache tackleBoxCache = new ContainerCache();
	private final ContainerCache forestryKitCache = new ContainerCache();
	private final ContainerCache huntsmansKitCache = new ContainerCache();
	private final ContainerCache potionStorageCache = new ContainerCache();

	// Item metadata (name, high-alch price) never changes within a session;
	// caching avoids a composition lookup per bank stack per export on the
	// client thread.
	private final Map<Integer, ItemMeta> itemMetaCache = new HashMap<>();

	private static final class ItemMeta
	{
		final String name;
		final int haPrice;

		ItemMeta(String name, int haPrice)
		{
			this.name = name;
			this.haPrice = haPrice;
		}
	}

	void resetCaches()
	{
		inventoryCache.reset();
		equipmentCache.reset();
		bankCache.reset();
		seedVaultCache.reset();
		lootingBagCache.reset();
		seedBoxCache.reset();
		tackleBoxCache.reset();
		forestryKitCache.reset();
		huntsmansKitCache.reset();
		potionStorageCache.reset();
	}

	/** Seeds the container caches from a previously persisted snapshot. Invoked on the client
	 *  thread (via {@code ClientThread.invokeLater}) — the caches are client-thread-confined. */
	void seedFromPrevious(Snapshot previous)
	{
		if (previous == null)
		{
			return;
		}
		inventoryCache.seed(previous.getInventory());
		equipmentCache.seed(previous.getEquipment());
		bankCache.seed(previous.getBank());
		seedVaultCache.seed(previous.getSeedVault());
		lootingBagCache.seed(previous.getLootingBag());
		seedBoxCache.seed(previous.getSeedBox());
		tackleBoxCache.seed(previous.getTackleBox());
		forestryKitCache.seed(previous.getForestryKit());
		huntsmansKitCache.seed(previous.getHuntsmansKit());
		potionStorageCache.seed(previous.getPotionStorage());
	}

	Snapshot build(AccountDataExporterConfig config, String exportDirectory)
	{
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null)
		{
			return null;
		}

		Snapshot.SnapshotBuilder b = Snapshot.builder()
			.schemaVersion(SCHEMA_VERSION)
			.exportVersion(EXPORT_VERSION)
			.timestamp(System.currentTimeMillis())
			.timestampIso(Instant.now().toString())
			.rsn(localPlayer.getName())
			.world(client.getWorld())
			.gameState(client.getGameState().name())
			.combatLevel(localPlayer.getCombatLevel())
			.totalLevel(calculateTotalLevel())
			.totalXp(calculateTotalXp())
			.fps(client.getFPS())
			.exportIntervalTicks(config.exportIntervalTicks())
			.exportDirectory(exportDirectory);

		int accountType = client.getVarbitValue(VarbitID.IRONMAN);
		b.accountType(accountType).accountTypeName(accountTypeName(accountType));

		if (config.exportCharacterMeta())
		{
			b.status(buildStatus())
				.location(buildLocation(localPlayer))
				.animation(buildAnimation(localPlayer));
		}

		if (config.exportCamera())
		{
			b.camera(new Camera(cameraHeading(client.getCameraYaw())));
		}

		if (config.exportEffects())
		{
			b.effects(effectsBuilder.build());
		}

		if (config.exportSkills())
		{
			b.skills(buildSkills());
		}

		Container inventory = config.exportInventory() ? inventoryCache.choose(buildContainer(InventoryID.INV)) : null;
		Container equipment = config.exportEquipment() ? equipmentCache.choose(buildContainer(InventoryID.WORN)) : null;
		Container bank = config.exportBank() ? bankCache.choose(buildContainer(InventoryID.BANK)) : null;
		b.inventory(inventory).equipment(equipment).bank(bank);
		if (config.exportBank())
		{
			b.bankTabSizes(readBankTabSizes());
		}
		if (config.exportSeedVault())
		{
			b.seedVault(seedVaultCache.choose(buildContainer(InventoryID.SEED_VAULT)));
		}
		if (config.exportPotionStorage())
		{
			b.potionStorage(potionStorageCache.choose(buildPotionStorage()));
		}
		if (config.exportLootingBag())
		{
			b.lootingBag(lootingBagCache.choose(buildContainer(InventoryID.LOOTING_BAG)));
		}
		if (config.exportExtraContainers())
		{
			b.seedBox(seedBoxCache.choose(buildContainer(InventoryID.SEED_BOX)))
				.tackleBox(tackleBoxCache.choose(buildContainer(InventoryID.TACKLE_BOX)))
				.forestryKit(forestryKitCache.choose(buildContainer(InventoryID.FORESTRY_KIT)))
				.huntsmansKit(huntsmansKitCache.choose(buildContainer(InventoryID.HUNTSMANS_KIT)));
		}

		long inventoryValue = containerValue(inventory);
		long equipmentValue = containerValue(equipment);
		long bankValue = containerValue(bank);
		long carriedValue = inventoryValue + equipmentValue;
		long knownAccountValue = bankValue + carriedValue;
		b.carriedValue(carriedValue).knownAccountValue(knownAccountValue);

		long geEstimate = 0;
		if (config.exportGrandExchange())
		{
			GrandExchange grandExchange = grandExchangeBuilder.build();
			geEstimate = grandExchange.getAccountValueEstimate();
			b.grandExchange(grandExchange);
		}
		b.grandExchangeAccountValueEstimate(geEstimate)
			.knownAccountValueWithGeEstimate(knownAccountValue + geEstimate);

		if (config.exportQuests())
		{
			b.quests(questsBuilder.build());
		}
		if (config.exportAchievementDiaries())
		{
			b.achievementDiaries(achievementDiaryBuilder.build(config.exportDiaryTasks()));
		}
		if (config.exportCombatAchievements())
		{
			b.combatAchievements(combatAchievementBuilder.build(config.exportCombatAchievementTasks()));
		}
		if (config.exportSlayer())
		{
			b.slayer(slayerBuilder.build());
		}
		if (config.exportHunterRumours())
		{
			b.hunterRumours(hunterRumourBuilder.build());
		}
		if (config.exportGiantsFoundry())
		{
			b.giantsFoundry(giantsFoundryBuilder.build());
		}
		if (config.exportBankTags())
		{
			b.bankTags(bankTagsBuilder.build());
		}
		if (config.exportInventorySetups())
		{
			b.inventorySetups(inventorySetupsBuilder.build());
		}
		if (config.exportCombat())
		{
			b.combat(combatTracker.snapshot());
		}

		return b.build();
	}

	private static long containerValue(Container container)
	{
		return container != null && container.isLoaded() ? container.getValue() : 0;
	}

	private ItemMeta itemMeta(int id)
	{
		return itemMetaCache.computeIfAbsent(id, i ->
		{
			net.runelite.api.ItemComposition comp = itemManager.getItemComposition(i);
			return new ItemMeta(comp.getName(), comp.getHaPrice());
		});
	}

	// Bank tab sizes (varbits sync even when the bank container isn't loaded).
	// The bank container lays items out tab 1..9 first, then the main tab.
	private List<Integer> readBankTabSizes()
	{
		List<Integer> sizes = new ArrayList<>(9);
		int[] varbits = {
			VarbitID.BANK_TAB_1, VarbitID.BANK_TAB_2, VarbitID.BANK_TAB_3,
			VarbitID.BANK_TAB_4, VarbitID.BANK_TAB_5, VarbitID.BANK_TAB_6,
			VarbitID.BANK_TAB_7, VarbitID.BANK_TAB_8, VarbitID.BANK_TAB_9,
		};
		for (int vb : varbits)
		{
			sizes.add(client.getVarbitValue(vb));
		}
		return sizes;
	}

	// accountTypeName maps the IRONMAN account-type varbit to a stable slug.
	private String accountTypeName(int v)
	{
		switch (v)
		{
			case 0: return "normal";
			case 1: return "ironman";
			case 2: return "ultimate_ironman";
			case 3: return "hardcore_ironman";
			case 4: return "group_ironman";
			case 5: return "hardcore_group_ironman";
			case 6: return "unranked_group_ironman";
			default: return "";
		}
	}

	// Every real skill, i.e. Skill.values() minus the aggregate OVERALL pseudo-skill.
	@SuppressWarnings("deprecation")
	private static List<Skill> realSkills()
	{
		List<Skill> skills = new ArrayList<>();
		for (Skill skill : Skill.values())
		{
			if (skill != Skill.OVERALL)
			{
				skills.add(skill);
			}
		}
		return skills;
	}

	private static final List<Skill> REAL_SKILLS = realSkills();

	private Map<String, SkillStat> buildSkills()
	{
		Map<String, SkillStat> skills = new LinkedHashMap<>();
		for (Skill skill : REAL_SKILLS)
		{
			skills.put(skill.getName(), new SkillStat(
				client.getRealSkillLevel(skill),
				client.getBoostedSkillLevel(skill),
				client.getSkillExperience(skill)));
		}
		return skills;
	}

	private int calculateTotalLevel()
	{
		int total = 0;
		for (Skill skill : REAL_SKILLS)
		{
			total += client.getRealSkillLevel(skill);
		}
		return total;
	}

	private long calculateTotalXp()
	{
		long total = 0;
		for (Skill skill : REAL_SKILLS)
		{
			total += client.getSkillExperience(skill);
		}
		return total;
	}

	private Container buildContainer(int inventoryId)
	{
		ItemContainer container = client.getItemContainer(inventoryId);
		if (container == null)
		{
			return new Container(false, false, 0, 0, 0, new ArrayList<>());
		}

		long totalValue = 0;
		int itemCount = 0;
		List<ItemStack> items = new ArrayList<>();
		Item[] containerItems = container.getItems();

		for (int slot = 0; slot < containerItems.length; slot++)
		{
			Item item = containerItems[slot];
			if (item == null || item.getId() <= 0 || item.getQuantity() <= 0)
			{
				continue;
			}

			int id = item.getId();
			int quantity = item.getQuantity();
			long price = itemManager.getItemPrice(id);
			long value = (long) price * quantity;

			totalValue += value;
			itemCount++;
			ItemMeta meta = itemMeta(id);
			items.add(new ItemStack(slot, id, meta.name, quantity, price, value,
				meta.haPrice, (long) meta.haPrice * quantity));
		}

		return new Container(true, false, System.currentTimeMillis(), totalValue, itemCount, items);
	}

	/** Potion storage (bank side panel) isn't an item container: each potion is an enum whose
	 *  stored doses are read via the same cs2 scripts RuneLite's bank tags plugin uses. Treated as
	 *  loaded only once the bank has been opened this session. Finished potions are reported as
	 *  their 1-dose item with quantity = doses, priced per dose from the 4-dose GE price; unfinished potions as the item with quantity = count;
	 *  stored vials as a vial stack. */
	private Container buildPotionStorage()
	{
		if (client.getItemContainer(InventoryID.BANK) == null)
		{
			return new Container(false, false, 0, 0, 0, new ArrayList<>());
		}

		long totalValue = 0;
		List<ItemStack> items = new ArrayList<>();
		int slot = 0;
		for (int groupId : new int[]{EnumID.POTIONSTORE_POTIONS, EnumID.POTIONSTORE_UNFINISHED_POTIONS})
		{
			boolean finished = groupId == EnumID.POTIONSTORE_POTIONS;
			for (int potionEnumId : client.getEnum(groupId).getIntVals())
			{
				client.runScript(ScriptID.POTIONSTORE_DOSES, potionEnumId);
				int doses = client.getIntStack()[0];
				client.runScript(ScriptID.POTIONSTORE_WITHDRAW_DOSES, potionEnumId);
				int withdrawDoses = client.getIntStack()[0];
				if (doses <= 0 || withdrawDoses <= 0)
				{
					continue;
				}

				EnumComposition potionEnum = client.getEnum(potionEnumId);
				int id = potionEnum.getIntValue(1);
				if (id <= 0)
				{
					id = potionEnum.getIntValue(withdrawDoses);
				}
				long price = finished ? pricePerDose(potionEnum) : itemManager.getItemPrice(id);
				totalValue += addStack(items, slot++, id, doses, price);
			}
		}

		int vials = client.getVarpValue(VarPlayerID.POTIONSTORE_VIALS);
		if (vials > 0)
		{
			totalValue += addStack(items, slot, ItemID.VIAL_EMPTY, vials, itemManager.getItemPrice(ItemID.VIAL_EMPTY));
		}

		return new Container(true, false, System.currentTimeMillis(), totalValue, items.size(), items);
	}

	/** Per-dose price from the highest dose with a GE price (4-dose first): the 1-dose GE
	 *  price is often off per dose, which misvalues large stacks. */
	private long pricePerDose(EnumComposition potionEnum)
	{
		for (int dose = 4; dose >= 1; dose--)
		{
			int id = potionEnum.getIntValue(dose);
			if (id <= 0)
			{
				continue;
			}
			long price = itemManager.getItemPrice(id);
			if (price > 0)
			{
				return Math.round(price / (double) dose);
			}
		}
		return 0;
	}

	private long addStack(List<ItemStack> items, int slot, int id, int quantity, long price)
	{
		long value = price * quantity;
		ItemMeta meta = itemMeta(id);
		items.add(new ItemStack(slot, id, meta.name, quantity, price, value,
			meta.haPrice, (long) meta.haPrice * quantity));
		return value;
	}

	private Status buildStatus()
	{
		// Run energy is stored 0..10000 and special attack 0..1000; normalise both to a 0..100 percent.
		return new Status(
			client.getEnergy() / 100.0,
			client.getWeight(),
			client.getVarpValue(VarPlayerID.SA_ENERGY) / 10.0,
			client.getVarpValue(VarPlayerID.SA_ATTACK) == 1);
	}

	private Location buildLocation(Player localPlayer)
	{
		WorldPoint wp = localPlayer.getWorldLocation();
		if (wp == null)
		{
			return new Location(false, 0, 0, 0, 0, 0, 0);
		}
		return new Location(true, wp.getX(), wp.getY(), wp.getPlane(),
			wp.getRegionID(), wp.getRegionX(), wp.getRegionY());
	}

	/** Converts camera yaw (JAU14: 16384 units per turn, anticlockwise from north) to compass degrees. */
	static int cameraHeading(int yaw)
	{
		return Math.floorMod(-Math.round(yaw * 360f / 16384f), 360);
	}

	private Animation buildAnimation(Player localPlayer)
	{
		return new Animation(
			localPlayer.getAnimation(),
			localPlayer.getPoseAnimation(),
			localPlayer.getIdlePoseAnimation(),
			localPlayer.getOrientation(),
			localPlayer.getCurrentOrientation());
	}
}
