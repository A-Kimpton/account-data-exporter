package io.kimpton.accountdataexporter.exporters;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;

/** Every achievement diary task (492) and the client var that records its completion.
 *
 *  <p>Generated from the diary helpers in Quest Helper (https://github.com/Zoinkwiz/quest-helper,
 *  BSD-2-Clause, commit b7cd994): each task's completion check and short name. Task counts per tier
 *  match the OSRS Wiki. Most tasks are one bit in a region's diary varp pair; Karamja easy-hard
 *  use one varbit per task, where three "collect 5" tasks count up to 5. Regenerate this table
 *  rather than hand-editing it when Jagex adds tasks. */
final class DiaryTaskTable
{
	static final int EASY = 0;
	static final int MEDIUM = 1;
	static final int HARD = 2;
	static final int ELITE = 3;

	static final class Task
	{
		final String region;
		final int tier;
		final String name;
		final Predicate<Client> done;

		Task(String region, int tier, String name, Predicate<Client> done)
		{
			this.region = region;
			this.tier = tier;
			this.name = name;
			this.done = done;
		}
	}

	static final List<Task> TASKS;

	private static List<Task> tasks;

	private DiaryTaskTable()
	{
	}

	private static void add(String region, int tier, String name, Predicate<Client> done)
	{
		tasks.add(new Task(region, tier, name, done));
	}

	private static Predicate<Client> varpBit(int varp, int bit)
	{
		return client -> (client.getVarpValue(varp) & (1 << bit)) != 0;
	}

	@SafeVarargs
	private static Predicate<Client> anyOf(Predicate<Client>... checks)
	{
		return client ->
		{
			for (Predicate<Client> check : checks)
			{
				if (check.test(client))
				{
					return true;
				}
			}
			return false;
		};
	}

	private static Predicate<Client> varbitAtLeast(int varbit, int min)
	{
		return client -> client.getVarbitValue(varbit) >= min;
	}

	static
	{
		tasks = new ArrayList<>(492);
		// ardougne easy
		add("ardougne", EASY, "Essence Mine", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 0));
		add("ardougne", EASY, "Steal Cake", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 1));
		add("ardougne", EASY, "Sell Silk", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 2));
		add("ardougne", EASY, "Restore Prayer", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 4));
		add("ardougne", EASY, "Fishing Trawler", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 5));
		add("ardougne", EASY, "Combat Camp", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 6));
		add("ardougne", EASY, "Identify Sword", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 7));
		add("ardougne", EASY, "Wilderness Lever", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 9));
		add("ardougne", EASY, "Aleck's Hunter Emporium", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 11));
		add("ardougne", EASY, "Pet Insurance", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 12));
		// ardougne elite
		add("ardougne", ELITE, "Fishing Trawler Manta Ray", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 6));
		add("ardougne", ELITE, "Yanille Agility Dungeon", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 7));
		add("ardougne", ELITE, "Rune Crossbow in Yanille / Witchaven", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 8));
		add("ardougne", ELITE, "Pickpocket Hero", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 9));
		add("ardougne", ELITE, "Imbued Salve Amulet", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 10));
		add("ardougne", ELITE, "Ardougne Torstol", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 11));
		add("ardougne", ELITE, "Ardougne Rooftop Agility", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 12));
		add("ardougne", ELITE, "Ice Barrage in Castle Wars", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 13));
		// ardougne hard
		add("ardougne", HARD, "Recharge Jewelry", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 26));
		add("ardougne", HARD, "Magic Guild", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 27));
		add("ardougne", HARD, "Stealing from Ardougne Royalty", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 28));
		add("ardougne", HARD, "Monkey in a Cage", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 29));
		add("ardougne", HARD, "Teleport to Watchtower", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 30));
		add("ardougne", HARD, "Red Salamander", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 31));
		add("ardougne", HARD, "Tree Gnome Village Palm Tree", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 0));
		add("ardougne", HARD, "Monastery Poison Ivy", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 1));
		add("ardougne", HARD, "Mithril Platebody", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 2));
		add("ardougne", HARD, "Yanille POH", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 3));
		add("ardougne", HARD, "Smith Dragon Square in West Ardougne", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 4));
		add("ardougne", HARD, "Craft Death Runes", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY2, 5));
		// ardougne medium
		add("ardougne", MEDIUM, "Fairy Ring to Unicorn Pen", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 13));
		add("ardougne", MEDIUM, "Yanille Wall Grapple", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 14));
		add("ardougne", MEDIUM, "Ardougne Strawberries", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 15));
		add("ardougne", MEDIUM, "Teleport to Ardougne", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 16));
		add("ardougne", MEDIUM, "Castle Wars Balloon", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 17));
		add("ardougne", MEDIUM, "Claim Sand", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 18));
		add("ardougne", MEDIUM, "Fishing Platform", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 19));
		add("ardougne", MEDIUM, "Pickpocket Master Farmer", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 20));
		add("ardougne", MEDIUM, "Cave Nightshade", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 21));
		add("ardougne", MEDIUM, "Kill Swordchick", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 23));
		add("ardougne", MEDIUM, "Iban Upgrade", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 24));
		add("ardougne", MEDIUM, "Fairy Ring to Necromancer Tower", varpBit(VarPlayerID.ARDOUNGE_ACHIEVEMENT_DIARY, 25));
		// desert easy
		add("desert", EASY, "Golden Warbler", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 1));
		add("desert", EASY, "Five clay", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 2));
		add("desert", EASY, "Kalphite Hive", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 3));
		add("desert", EASY, "Enter the Desert Dressed Appropriately", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 4));
		add("desert", EASY, "Kill a Vulture", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 5));
		add("desert", EASY, "Nardah Herb Cleaner", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 6));
		add("desert", EASY, "Kalphite Cacti", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 7));
		add("desert", EASY, "Sell Artefact", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 8));
		add("desert", EASY, "First Sarcophagus", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 9));
		add("desert", EASY, "Cut Desert Cacti", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 10));
		add("desert", EASY, "Magic Carpet Ride", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 11));
		// desert elite
		add("desert", ELITE, "Bake Wild Pie", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 2));
		add("desert", ELITE, "Ice Barrage", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 4));
		add("desert", ELITE, "Dragon Darts", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 5));
		add("desert", ELITE, "Kalphite Queen Head", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 6));
		add("desert", ELITE, "Grand Gold Chest", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 7));
		add("desert", ELITE, "Restore 85 Prayer", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 8));
		// desert hard
		add("desert", HARD, "Menaphite Thug", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 24));
		add("desert", HARD, "Mine Granite", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 25));
		add("desert", HARD, "Refill Waterskins", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 26));
		add("desert", HARD, "Kalphite Queen", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 27));
		add("desert", HARD, "Pollnivneach Rooftops", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 28));
		add("desert", HARD, "Dust Devil", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 29));
		add("desert", HARD, "Activate Ancient Magicks", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 30));
		add("desert", HARD, "Kill Locust Rider with Keris", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 31));
		add("desert", HARD, "Burn Yew on Nardah Mayor's Balcony", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 0));
		add("desert", HARD, "Mithril Platebody", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 1));
		// desert medium
		add("desert", MEDIUM, "Agility Pyramid", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 12));
		add("desert", MEDIUM, "Desert Lizard", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 13));
		add("desert", MEDIUM, "Orange Salamander", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 14));
		add("desert", MEDIUM, "Phoenix Feather", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 15));
		add("desert", MEDIUM, "Magic Carpet to Uzer", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 16));
		add("desert", MEDIUM, "Eagle Travel to Desert", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 17));
		add("desert", MEDIUM, "Pray at Elidinis Statuette", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 18));
		add("desert", MEDIUM, "Combat Potion", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 19));
		add("desert", MEDIUM, "Camulet to Enakhra's Temple", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 20));
		add("desert", MEDIUM, "Visit the Genie", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 21));
		add("desert", MEDIUM, "Pollnivneach House", anyOf(varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 22), varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY2, 9)));
		add("desert", MEDIUM, "Chop Teak at Uzer", varpBit(VarPlayerID.DESERT_ACHIEVEMENT_DIARY, 23));
		// falador easy
		add("falador", EASY, "Family Crest", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 0));
		add("falador", EASY, "Climb West Wall", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 1));
		add("falador", EASY, "Sarah's Farming Shop", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 2));
		add("falador", EASY, "Get A Haircut", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 3));
		add("falador", EASY, "Fill Water Bucket", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 4));
		add("falador", EASY, "Kill The Duck", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 5));
		add("falador", EASY, "Mind Tiara", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 6));
		add("falador", EASY, "To the Holy Land!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 7));
		add("falador", EASY, "Motherlode Repairs", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 8));
		add("falador", EASY, "Get A Security Book", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 9));
		add("falador", EASY, "Blurite Limbs", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 10));
		// falador elite
		add("falador", ELITE, "One with the wind..", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 5));
		add("falador", ELITE, "*Tips Fedora*", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 6));
		add("falador", ELITE, "Root of all magic", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 7));
		add("falador", ELITE, "Peak Efficiency", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 8));
		add("falador", ELITE, "The River Styx", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 9));
		add("falador", ELITE, "Pot Head", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 10));
		// falador hard
		add("falador", HARD, "Do you mind?", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 26));
		add("falador", HARD, "To Saradomin!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 27));
		add("falador", HARD, "Holy Moley!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 28));
		add("falador", HARD, "This ain't no dragon!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 29));
		add("falador", HARD, "Make sure to stretch!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 30));
		add("falador", HARD, "Gold Rush!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 31));
		add("falador", HARD, "The Dragon Slayer", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 0));
		add("falador", HARD, "The cat burglar", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 1));
		add("falador", HARD, "Praise the Lord!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 2));
		add("falador", HARD, "The Dragon Defender", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 3));
		add("falador", HARD, "A snug fit", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY2, 4));
		// falador medium
		add("falador", MEDIUM, "Bullseye!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 11));
		add("falador", MEDIUM, "Yoink!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 12));
		add("falador", MEDIUM, "Lost Elven Treasure", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 13));
		add("falador", MEDIUM, "Brain not included", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 14));
		add("falador", MEDIUM, "Mogres have layers", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 15));
		add("falador", MEDIUM, "Ahh rats..", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 16));
		add("falador", MEDIUM, "To the window.. To the wall!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 17));
		add("falador", MEDIUM, "Cor blimey mate!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 18));
		add("falador", MEDIUM, "Initialising...", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 20));
		add("falador", MEDIUM, "Au! I'm minin' here!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 21));
		add("falador", MEDIUM, "To Middle Earth", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 22));
		add("falador", MEDIUM, "Snoop Loggy-log", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 23));
		add("falador", MEDIUM, "I never knew this existed", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 24));
		add("falador", MEDIUM, "Beam me up Scotty!", varpBit(VarPlayerID.FALADOR_ACHIEVEMENT_DIARY, 25));
		// fremennik easy
		add("fremennik", EASY, "Catch a Cerulean Twitch", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 1));
		add("fremennik", EASY, "Change boots", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 2));
		add("fremennik", EASY, "Kill 5 Rock Crabs", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 3));
		add("fremennik", EASY, "Craft Tiara", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 4));
		add("fremennik", EASY, "Browse Stonemason's store", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 5));
		add("fremennik", EASY, "Collect snape grass", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 6));
		add("fremennik", EASY, "Steal from baker's stall", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 7));
		add("fremennik", EASY, "Fill bucket", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 8));
		add("fremennik", EASY, "Enter troll stronghold", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 9));
		add("fremennik", EASY, "Chop and burn", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 10));
		// fremennik elite
		add("fremennik", ELITE, "Kill Dagannoth Kings", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 31));
		add("fremennik", ELITE, "Astral Runes", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY2, 0));
		add("fremennik", ELITE, "Dragonstone Amulet", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY2, 1));
		add("fremennik", ELITE, "Rellekka Rooftops", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY2, 2));
		add("fremennik", ELITE, "God Wars Generals", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY2, 3));
		add("fremennik", ELITE, "Slay Spiritual Mage", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY2, 4));
		// fremennik hard
		add("fremennik", HARD, "Teleport to Trollheim", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 21));
		add("fremennik", HARD, "Catch a saber-toothed kyatt", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 23));
		add("fremennik", HARD, "Mix a Super Defense", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 24));
		add("fremennik", HARD, "Steal from Gem Stall", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 25));
		add("fremennik", HARD, "Craft Shield on Neitiznot", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 26));
		add("fremennik", HARD, "Mine Adamantite on Jatizso", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 27));
		add("fremennik", HARD, "Miscellania 100% Support", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 28));
		add("fremennik", HARD, "Teleport to Waterbirth", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 29));
		add("fremennik", HARD, "Free Blast Furnace", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 30));
		// fremennik medium
		add("fremennik", MEDIUM, "Brine Rat Slayer", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 11));
		add("fremennik", MEDIUM, "Travel by Eagle", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 12));
		add("fremennik", MEDIUM, "Mine Coal", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 13));
		add("fremennik", MEDIUM, "Steal Fish", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 14));
		add("fremennik", MEDIUM, "Travel to Miscellania", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 15));
		add("fremennik", MEDIUM, "Catch Snowy Knight", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 17));
		add("fremennik", MEDIUM, "Pet Rock", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 18));
		add("fremennik", MEDIUM, "Waterbirth to Lighthouse", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 19));
		add("fremennik", MEDIUM, "Mine Gold", varpBit(VarPlayerID.FREMENNIK_ACHIEVEMENT_DIARY, 20));
		// kandarin easy
		add("kandarin", EASY, "Catch a Mackerel", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 1));
		add("kandarin", EASY, "Buy a Candle", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 2));
		add("kandarin", EASY, "Collect 5 Flax", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 3));
		add("kandarin", EASY, "Play the Church Organ", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 4));
		add("kandarin", EASY, "Plant Jute", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 5));
		add("kandarin", EASY, "Cup of Tea with Galahad", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 6));
		add("kandarin", EASY, "Defeat Elementals", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 7));
		add("kandarin", EASY, "Get a Pet Fish", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 8));
		add("kandarin", EASY, "Buy Stew", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 9));
		add("kandarin", EASY, "Talk to Sherlock", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 10));
		add("kandarin", EASY, "Log Shortcut", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 11));
		// kandarin elite
		add("kandarin", ELITE, "Level 5 each Role", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 5));
		add("kandarin", ELITE, "Dwarf Weed in Catherby", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 6));
		add("kandarin", ELITE, "5 Sharks Caught and Cooked in Catherby", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 7));
		add("kandarin", ELITE, "Stamina Mix on the Bank", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 8));
		add("kandarin", ELITE, "Smith Rune Hasta", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 9));
		add("kandarin", ELITE, "Magic Pyre Ship", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 10));
		add("kandarin", ELITE, "Teleport to Catherby", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 11));
		// kandarin hard
		add("kandarin", HARD, "Fish a Leaping Sturgeon", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 26));
		add("kandarin", HARD, "Seers' Village Rooftop", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 27));
		add("kandarin", HARD, "Yew Longbow from Scratch", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 28));
		add("kandarin", HARD, "Piety in the Courthouse", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 29));
		add("kandarin", HARD, "Charge Water Orb", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 30));
		add("kandarin", HARD, "Burn Maple logs with a bow", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 31));
		add("kandarin", HARD, "Kill a Shadow Hound", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 0));
		add("kandarin", HARD, "Kill a Mithril Dragon", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 1));
		add("kandarin", HARD, "Purchase Granite Body", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 2));
		add("kandarin", HARD, "Fancy Stone Decoration", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 3));
		add("kandarin", HARD, "Smith an Adamant Spear", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY2, 4));
		// kandarin medium
		add("kandarin", MEDIUM, "Barbarian Agility Course Lap", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 12));
		add("kandarin", MEDIUM, "Mix Superantipoison", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 13));
		add("kandarin", MEDIUM, "Enter the Ranging Guild", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 14));
		add("kandarin", MEDIUM, "Grapple from Water Obelisk", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 15));
		add("kandarin", MEDIUM, "Catch and Cook Bass", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 16));
		add("kandarin", MEDIUM, "Teleport to Camelot", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 17));
		add("kandarin", MEDIUM, "String Maple Shortbow in Seers' Bank", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 18));
		add("kandarin", MEDIUM, "Pick Limpwurt in Catherby", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 19));
		add("kandarin", MEDIUM, "Make a Mind Helm", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 20));
		add("kandarin", MEDIUM, "Kill a Fire Giant", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 21));
		add("kandarin", MEDIUM, "Barbarian Assault Wave", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 22));
		add("kandarin", MEDIUM, "Steal from Hemenster Chest", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 23));
		add("kandarin", MEDIUM, "Fairy Ring to McGrubor's Woods", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 24));
		add("kandarin", MEDIUM, "Mine Coal", varpBit(VarPlayerID.KANDARIN_ACHIEVEMENT_DIARY, 25));
		// karamja easy
		add("karamja", EASY, "Travel to Port Sarim", varbitAtLeast(VarbitID.ATJUN_EASY_BOAT_SARIM, 1));
		add("karamja", EASY, "Pick 5 Bananas", varbitAtLeast(VarbitID.ATJUN_EASY_BANANA, 5));
		add("karamja", EASY, "Fish North of Banana Plantation", varbitAtLeast(VarbitID.ATJUN_EASY_FISHING, 1));
		add("karamja", EASY, "Attempt the Fight Cave or TzHaar Fight Pits", varbitAtLeast(VarbitID.ATJUN_EASY_TZHAAR, 1));
		add("karamja", EASY, "Travel to Ardougne", varbitAtLeast(VarbitID.ATJUN_EASY_BOAT_ARDY, 1));
		add("karamja", EASY, "Mine gold", varbitAtLeast(VarbitID.ATJUN_EASY_GOLD, 1));
		add("karamja", EASY, "Swing Rope to Moss Giant Isle", varbitAtLeast(VarbitID.ATJUN_EASY_SWING, 1));
		add("karamja", EASY, "Pickup 5 Seaweed", varbitAtLeast(VarbitID.ATJUN_EASY_SEAWEED, 5));
		add("karamja", EASY, "Explore Cairn Isle", varbitAtLeast(VarbitID.ATJUN_EASY_CAIRN, 1));
		add("karamja", EASY, "Kill Jogre in Pothole Dungeon", varbitAtLeast(VarbitID.ATJUN_EASY_JOGRE, 1));
		// karamja elite
		add("karamja", ELITE, "Craft 56 Nature Runes", varpBit(VarPlayerID.ATJUN_TASKS_4, 1));
		add("karamja", ELITE, "Equip Fire / Infernal Cape", varpBit(VarPlayerID.ATJUN_TASKS_4, 2));
		add("karamja", ELITE, "Check Palm Tree Health", varpBit(VarPlayerID.ATJUN_TASKS_4, 3));
		add("karamja", ELITE, "Create Antivenom Potion", varpBit(VarPlayerID.ATJUN_TASKS_4, 4));
		add("karamja", ELITE, "Check Calquat Tree Health", varpBit(VarPlayerID.ATJUN_TASKS_4, 5));
		// karamja hard
		add("karamja", HARD, "Fight Pit Champion", varbitAtLeast(VarbitID.ATJUN_HARD_FIGHTPITS, 1));
		add("karamja", HARD, "Kill Ket-Zek", varbitAtLeast(VarbitID.ATJUN_HARD_FIGHTCAVE, 1));
		add("karamja", HARD, "Thoroughly Cook Karambwan", varbitAtLeast(VarbitID.ATJUN_HARD_KARAMBWAN, 1));
		add("karamja", HARD, "Kill Metal Dragon", varbitAtLeast(VarbitID.ATJUN_HARD_DRAGON, 1));
		add("karamja", HARD, "Craft Nature Rune", varbitAtLeast(VarbitID.ATJUN_HARD_NATURE, 1));
		add("karamja", HARD, "Get Task From Duradel", varbitAtLeast(VarbitID.ATJUN_HARD_DURADEL, 1));
		add("karamja", HARD, "Collect 5 Palm Leaves", varbitAtLeast(VarbitID.ATJUN_HARD_PALM, 5));
		add("karamja", HARD, "Kill a Deathwing", varbitAtLeast(VarbitID.ATJUN_HARD_DEATHWING, 1));
		add("karamja", HARD, "Use Crossbow Shortcut", varbitAtLeast(VarbitID.ATJUN_HARD_XBOW, 1));
		add("karamja", HARD, "Eat Oomlie Wrap", varbitAtLeast(VarbitID.ATJUN_HARD_OOMLIE, 1));
		// karamja medium
		add("karamja", MEDIUM, "Grow a Healthy Fruit Tree", varbitAtLeast(VarbitID.ATJUN_MED_FARMING, 1));
		add("karamja", MEDIUM, "Discover Hidden Wall in Volcano", varbitAtLeast(VarbitID.ATJUN_MED_VOLCANO, 1));
		add("karamja", MEDIUM, "Enter Crandor", varbitAtLeast(VarbitID.ATJUN_MED_CRANDOR, 1));
		add("karamja", MEDIUM, "Claim a ticket in The Agility Arena", varbitAtLeast(VarbitID.ATJUN_MED_AGILITY, 1));
		add("karamja", MEDIUM, "Use Vigroy & Hajedy's Cart Service", varbitAtLeast(VarbitID.ATJUN_MED_CART, 1));
		add("karamja", MEDIUM, "Mine Red Topaz", varbitAtLeast(VarbitID.ATJUN_MED_TOPAZ, 1));
		add("karamja", MEDIUM, "Travel to Port Khazard", varbitAtLeast(VarbitID.ATJUN_MED_KHAZARD, 1));
		add("karamja", MEDIUM, "Use Gnome Glider", varbitAtLeast(VarbitID.ATJUN_MED_GLIDER, 1));
		add("karamja", MEDIUM, "Catch a Karambwan", varbitAtLeast(VarbitID.ATJUN_MED_KARAMBWAN, 1));
		add("karamja", MEDIUM, "Charter a Ship in The Shipyard", varbitAtLeast(VarbitID.ATJUN_MED_CHARTER, 1));
		add("karamja", MEDIUM, "Trap a Horned Graahk", varbitAtLeast(VarbitID.ATJUN_MED_GRAAHK, 1));
		add("karamja", MEDIUM, "Earn 100% Favour in Tai Bwo Wannai Cleanup", varbitAtLeast(VarbitID.ATJUN_MED_CLEANUP, 1));
		add("karamja", MEDIUM, "Cook a Spider on Stick", varbitAtLeast(VarbitID.ATJUN_MED_SPIDER, 1));
		add("karamja", MEDIUM, "Cut a Teak Tree", varbitAtLeast(VarbitID.ATJUN_MED_TEAK, 1));
		add("karamja", MEDIUM, "Cut a Mahogany Tree", varbitAtLeast(VarbitID.ATJUN_MED_MAHOGANY, 1));
		add("karamja", MEDIUM, "Exchange Gems with Safta Doc", varbitAtLeast(VarbitID.ATJUN_MED_MACHETTE, 1));
		add("karamja", MEDIUM, "Chop Vines in Brimhaven Dungeon", varbitAtLeast(VarbitID.ATJUN_MED_SHILO_VINES, 1));
		add("karamja", MEDIUM, "Cross The Lava in Brimhaven Dungeon", varbitAtLeast(VarbitID.ATJUN_MED_SHILO_LAVA, 1));
		add("karamja", MEDIUM, "Climb The Stairs in Brimhaven Dungeon", varbitAtLeast(VarbitID.ATJUN_MED_SHILO_STAIRS, 1));
		// kourend_kebos easy
		add("kourend_kebos", EASY, "Mine Iron Ore", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 1));
		add("kourend_kebos", EASY, "Kill Sand Crab", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 2));
		add("kourend_kebos", EASY, "Hand In A Book", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 3));
		add("kourend_kebos", EASY, "Steal Some Fruit", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 4));
		add("kourend_kebos", EASY, "Browse The Warrens Store", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 5));
		add("kourend_kebos", EASY, "Boat To Land's End", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 6));
		add("kourend_kebos", EASY, "Pray At Kourend Castle", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 7));
		add("kourend_kebos", EASY, "Dig Up Some Saltpetre", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 8));
		add("kourend_kebos", EASY, "Hosidius House", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 9));
		add("kourend_kebos", EASY, "Run the Agility Course", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 10));
		add("kourend_kebos", EASY, "Make A Strength Potion", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 11));
		add("kourend_kebos", EASY, "Fish A Trout", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 12));
		// kourend_kebos elite
		add("kourend_kebos", ELITE, "Craft Blood Rune", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 4));
		add("kourend_kebos", ELITE, "Chop Redwood Logs", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 5));
		add("kourend_kebos", ELITE, "Defeat Skotizo", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 6));
		add("kourend_kebos", ELITE, "Catch And Cook Anglerfish", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 7));
		add("kourend_kebos", ELITE, "Kill Hydra", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 8));
		add("kourend_kebos", ELITE, "Ape Atoll Teleport Tablet", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 9));
		add("kourend_kebos", ELITE, "Complete Chambers Of Xeric Raid", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 10));
		add("kourend_kebos", ELITE, "Battlestaff From Scratch", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 11));
		// kourend_kebos hard
		add("kourend_kebos", HARD, "Enter the woodcutting guild", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 26));
		add("kourend_kebos", HARD, "Smelt some adamantite", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 27));
		add("kourend_kebos", HARD, "Kill a lizardman shaman", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 28));
		add("kourend_kebos", HARD, "Mine some lovakite", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 29));
		add("kourend_kebos", HARD, "Kill a zombie in the crypt", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 30));
		add("kourend_kebos", HARD, "Plant some logavano seeds", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 31));
		add("kourend_kebos", HARD, "Teleport to Xeric's Heart", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 0));
		add("kourend_kebos", HARD, "Deliver an artifact", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 1));
		add("kourend_kebos", HARD, "Slay a wyrm", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 2));
		add("kourend_kebos", HARD, "Cast Monster Examine", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY2, 3));
		// kourend_kebos medium
		add("kourend_kebos", MEDIUM, "Kill A Lizardman", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 13));
		add("kourend_kebos", MEDIUM, "Travel With Kharedst's Memoirs", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 14));
		add("kourend_kebos", MEDIUM, "Mine volcanic sulphur", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 15));
		add("kourend_kebos", MEDIUM, "Arceuus Spellbook", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 16));
		add("kourend_kebos", MEDIUM, "Repair Crane", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 17));
		add("kourend_kebos", MEDIUM, "Deliver intelligence", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 18));
		add("kourend_kebos", MEDIUM, "Catch A Bluegill", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 19));
		add("kourend_kebos", MEDIUM, "Subdue the Wintertodt", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 20));
		add("kourend_kebos", MEDIUM, "Enter The Farming Guild", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 21));
		add("kourend_kebos", MEDIUM, "Leap the boulder", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 22));
		add("kourend_kebos", MEDIUM, "Catch A Chinchompa", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 23));
		add("kourend_kebos", MEDIUM, "Chop Mahogany Tree", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 24));
		add("kourend_kebos", MEDIUM, "Fairy Ring To Mount Karuulm", varpBit(VarPlayerID.KOUREND_ACHIEVEMENT_DIARY, 25));
		// lumbridge_draynor easy
		add("lumbridge_draynor", EASY, "Draynor Rooftops", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 1));
		add("lumbridge_draynor", EASY, "Kill Cave Bug", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 2));
		add("lumbridge_draynor", EASY, "Rune Essence Mine", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 3));
		add("lumbridge_draynor", EASY, "Craft Water Runes", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 4));
		add("lumbridge_draynor", EASY, "Learn Age from Hans", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 5));
		add("lumbridge_draynor", EASY, "Pickpocket Man or Woman", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 6));
		add("lumbridge_draynor", EASY, "Chop and Burn Oak Logs", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 7));
		add("lumbridge_draynor", EASY, "Kill Zombie in Draynor Sewers", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 8));
		add("lumbridge_draynor", EASY, "Fish Anchovies in Al-Kharid", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 9));
		add("lumbridge_draynor", EASY, "Cooking Bread", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 10));
		add("lumbridge_draynor", EASY, "Mine Iron in Al-Kharid", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 11));
		add("lumbridge_draynor", EASY, "Enter the HAM Hideout", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 12));
		// lumbridge_draynor elite
		add("lumbridge_draynor", ELITE, "Dorgesh-Kaan Rich Chest", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 4));
		add("lumbridge_draynor", ELITE, "Grapple Dorgesh-Kaan Pylon", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 5));
		add("lumbridge_draynor", ELITE, "Chop Magics", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 6));
		add("lumbridge_draynor", ELITE, "Adamantite Platebody", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 7));
		add("lumbridge_draynor", ELITE, "140 Water Runes", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 8));
		add("lumbridge_draynor", ELITE, "Quest Cape Emote", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 9));
		// lumbridge_draynor hard
		add("lumbridge_draynor", HARD, "Bones to Peaches Palace", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 25));
		add("lumbridge_draynor", HARD, "Jutting Wall", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 26));
		add("lumbridge_draynor", HARD, "56 Cosmic Runes", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 27));
		add("lumbridge_draynor", HARD, "Waka to Edgeville", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 28));
		add("lumbridge_draynor", HARD, "100 Tears", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 29));
		add("lumbridge_draynor", HARD, "Dorgesh Train", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 30));
		add("lumbridge_draynor", HARD, "Barrows Gloves", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 31));
		add("lumbridge_draynor", HARD, "Belladonna", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 0));
		add("lumbridge_draynor", HARD, "Mining Helmet", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 1));
		add("lumbridge_draynor", HARD, "Smite Altar", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 2));
		add("lumbridge_draynor", HARD, "Power Amulet", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY2, 3));
		// lumbridge_draynor medium
		add("lumbridge_draynor", MEDIUM, "Al Kharid Rooftop Course", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 13));
		add("lumbridge_draynor", MEDIUM, "Grapple River Lum", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 14));
		add("lumbridge_draynor", MEDIUM, "Ava's Accumulator", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 15));
		add("lumbridge_draynor", MEDIUM, "Travel to Wizards' Tower by Fairy Ring", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 16));
		add("lumbridge_draynor", MEDIUM, "Teleport to Lumbridge", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 17));
		add("lumbridge_draynor", MEDIUM, "Catch Salmon", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 18));
		add("lumbridge_draynor", MEDIUM, "Craft a coif in the cow pen", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 19));
		add("lumbridge_draynor", MEDIUM, "Chop Willow", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 20));
		add("lumbridge_draynor", MEDIUM, "Pickpocket Master Gardener", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 21));
		add("lumbridge_draynor", MEDIUM, "Slayer Task from Chaeldar", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 22));
		add("lumbridge_draynor", MEDIUM, "Catch Essence or Eclectic Imp", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 23));
		add("lumbridge_draynor", MEDIUM, "Craft Lava Runes", varpBit(VarPlayerID.LUMB_DRAY_ACHIEVEMENT_DIARY, 24));
		// morytania easy
		add("morytania", EASY, "Craft Snelm", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 1));
		add("morytania", EASY, "Cook Thin Snail", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 2));
		add("morytania", EASY, "Mazchna Slayer Task", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 3));
		add("morytania", EASY, "Kill Banshee", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 4));
		add("morytania", EASY, "Sbott Tanning Hide", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 5));
		add("morytania", EASY, "Enter Mort Myre Swamp", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 6));
		add("morytania", EASY, "Kill Ghoul", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 7));
		add("morytania", EASY, "Place Scarecrow", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 8));
		add("morytania", EASY, "Offer Bonemeal", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 9));
		add("morytania", EASY, "Kill Werewolf in Human Form", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 10));
		add("morytania", EASY, "Restore Prayer", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 11));
		// morytania elite
		add("morytania", ELITE, "Grab Shark", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 3));
		add("morytania", ELITE, "Cremate Shade Remains", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 4));
		add("morytania", ELITE, "Fertilize Herb Patch", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 5));
		add("morytania", ELITE, "Craft Black D'hide Body", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 6));
		add("morytania", ELITE, "Kill Abyssal Demon", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 7));
		add("morytania", ELITE, "Barrows Looting", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 8));
		// morytania hard
		add("morytania", HARD, "Kharyrll Portal", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 23));
		add("morytania", HARD, "Advanced Spike Chain", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 24));
		add("morytania", HARD, "Harmony Watermelons", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 25));
		add("morytania", HARD, "Chop and Burn Mahogany", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 26));
		add("morytania", HARD, "Hard Temple Trekk", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 27));
		add("morytania", HARD, "Kill Cave Horror", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 28));
		add("morytania", HARD, "Bittercap Mushrooms", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 29));
		add("morytania", HARD, "Nature Grotto Piety", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 30));
		add("morytania", HARD, "Shortcut Over the Salve", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 1));
		add("morytania", HARD, "Haunted Mithril Ore", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY2, 2));
		// morytania medium
		add("morytania", MEDIUM, "Swamp Lizard", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 12));
		add("morytania", MEDIUM, "Canifis Rooftop Course", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 13));
		add("morytania", MEDIUM, "Hollow Tree", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 14));
		add("morytania", MEDIUM, "Dragontooth Island", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 15));
		add("morytania", MEDIUM, "Terror Dog", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 16));
		add("morytania", MEDIUM, "Trouble Brewing", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 17));
		add("morytania", MEDIUM, "Swamp Boaty", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 18));
		add("morytania", MEDIUM, "Cannonballs", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 19));
		add("morytania", MEDIUM, "Fever Spider", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 20));
		add("morytania", MEDIUM, "Ectophial", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 21));
		add("morytania", MEDIUM, "Guthix Balance", varpBit(VarPlayerID.MORYTANIA_ACHIEVEMENT_DIARY, 22));
		// varrock easy
		add("varrock", EASY, "Browse Thessalia's Store", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 1));
		add("varrock", EASY, "Teleport to Essence Mine", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 2));
		add("varrock", EASY, "Mine Iron South East", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 3));
		add("varrock", EASY, "Make Plank", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 4));
		add("varrock", EASY, "Stronghold Second Floor", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 5));
		add("varrock", EASY, "Jump the Fence", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 6));
		add("varrock", EASY, "Chop Down Dying Tree", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 7));
		add("varrock", EASY, "Buy Newspaper", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 8));
		add("varrock", EASY, "Give a Dog a Bone", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 9));
		add("varrock", EASY, "Spin a Bowl in Barbarian Village", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 10));
		add("varrock", EASY, "Speak to Haig Halen", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 11));
		add("varrock", EASY, "Craft an Earth Rune", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 12));
		add("varrock", EASY, "Fish a Trout", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 13));
		add("varrock", EASY, "Steal from the Tea Stall", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 14));
		// varrock elite
		add("varrock", ELITE, "Make Super Combat", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 7));
		add("varrock", ELITE, "Plank Make", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 8));
		add("varrock", ELITE, "Summer Pie", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 9));
		add("varrock", ELITE, "Smith and Fletch 10 Rune Darts", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 10));
		add("varrock", ELITE, "Craft 100 Earth runes", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 11));
		// varrock hard
		add("varrock", HARD, "Trade for A Spottier Cape", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 29));
		add("varrock", HARD, "Speak with Orlando With 153+ Kudos", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 30));
		add("varrock", HARD, "Edgeville Wakka", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 31));
		add("varrock", HARD, "Teleport to Paddewwa", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 0));
		add("varrock", HARD, "Teleport with Skull Sceptre", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 1));
		add("varrock", HARD, "Cut and Burn Yew Logs Atop the Church", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 2));
		add("varrock", HARD, "Fancy Stone", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 3));
		add("varrock", HARD, "Yew Roots", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 4));
		add("varrock", HARD, "Altar Smited", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 5));
		add("varrock", HARD, "Obstacle Pipe", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY2, 6));
		// varrock medium
		add("varrock", MEDIUM, "Apothecary Strength Potion", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 15));
		add("varrock", MEDIUM, "Enter Champions' Guild", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 16));
		add("varrock", MEDIUM, "Select Cat's Colour", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 18));
		add("varrock", MEDIUM, "Use The Spirit Tree", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 19));
		add("varrock", MEDIUM, "Use 4 Stronghold Emotes", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 20));
		add("varrock", MEDIUM, "Enter The Tolna Dungeon", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 21));
		add("varrock", MEDIUM, "Teleport to The Digsite", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 22));
		add("varrock", MEDIUM, "Teleport to Varrock", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 23));
		add("varrock", MEDIUM, "Slayer Task From Vannaka", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 24));
		add("varrock", MEDIUM, "Make 20 Mahogany Planks", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 25));
		add("varrock", MEDIUM, "Pick a White Fruit", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 26));
		add("varrock", MEDIUM, "Leave Varrock in a Balloon", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 27));
		add("varrock", MEDIUM, "Rooftop Course Lap", varpBit(VarPlayerID.VARROCK_ACHIEVEMENT_DIARY, 28));
		// western_provinces easy
		add("western_provinces", EASY, "Copper Longtail", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 1));
		add("western_provinces", EASY, "Novice Pest Control", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 2));
		add("western_provinces", EASY, "Mine Iron", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 3));
		add("western_provinces", EASY, "Gnome Agility Course", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 4));
		add("western_provinces", EASY, "Gnome Ball Goal", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 5));
		add("western_provinces", EASY, "Chompy Bird Hat", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 6));
		add("western_provinces", EASY, "Teleport to Pest Control", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 7));
		add("western_provinces", EASY, "Collect Swamp Toad", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 8));
		add("western_provinces", EASY, "Brimstail Essence Teleport", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 9));
		add("western_provinces", EASY, "Fletch Oak Shortbow in Gnome Stronghold", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 10));
		add("western_provinces", EASY, "Kill Terrorbird", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 11));
		// western_provinces elite
		add("western_provinces", ELITE, "Magic Longbow In Tirannwn", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 6));
		add("western_provinces", ELITE, "Thermonuclear Smoke Devil", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 7));
		add("western_provinces", ELITE, "Prissy Scilla's Protection", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 8));
		add("western_provinces", ELITE, "Advanced Elven Shortcut", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 9));
		add("western_provinces", ELITE, "Equip Full Void Set", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 12));
		add("western_provinces", ELITE, "Chompy Bird Hat", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 13));
		add("western_provinces", ELITE, "Pickpocket An Elf", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 14));
		// western_provinces hard
		add("western_provinces", HARD, "Kill Elf With Crystal Bow", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 25));
		add("western_provinces", HARD, "Catch And Cook Monkfish", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 26));
		add("western_provinces", HARD, "Veteran Pest Control", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 27));
		add("western_provinces", HARD, "Dashing Kebbit", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 28));
		add("western_provinces", HARD, "Ape Atoll Agility Course", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 29));
		add("western_provinces", HARD, "Mahogany On Ape Atoll", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 30));
		add("western_provinces", HARD, "Mine Adamantite in Tirannwn", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 31));
		add("western_provinces", HARD, "Lletya Palm tree", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 0));
		add("western_provinces", HARD, "Chompy Bird Hat", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 1));
		add("western_provinces", HARD, "Isafdar Painting In POH", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 2));
		add("western_provinces", HARD, "Kill Zulrah", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 3));
		add("western_provinces", HARD, "Teleport To Ape Atoll", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 4));
		add("western_provinces", HARD, "Pickpocket A Gnome", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY2, 5));
		// western_provinces medium
		add("western_provinces", MEDIUM, "Agility Shortcut To Otto", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 12));
		add("western_provinces", MEDIUM, "Spirit Tree To Gnome Stronghold", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 13));
		add("western_provinces", MEDIUM, "Spined Larupia", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 14));
		add("western_provinces", MEDIUM, "Bass On Ape Atoll", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 15));
		add("western_provinces", MEDIUM, "Teaks On Ape Atoll", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 16));
		add("western_provinces", MEDIUM, "Intermediate Pest Control", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 17));
		add("western_provinces", MEDIUM, "Glider To Feldip Hills", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 18));
		add("western_provinces", MEDIUM, "Chompy Bird Hat", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 19));
		add("western_provinces", MEDIUM, "Eagle To Feldip Hills", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 20));
		add("western_provinces", MEDIUM, "Chocolate Bomb", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 21));
		add("western_provinces", MEDIUM, "Gnome Restaurant Delivery", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 22));
		add("western_provinces", MEDIUM, "Crystal Saw", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 23));
		add("western_provinces", MEDIUM, "Gold Under The Grand Tree", varpBit(VarPlayerID.WESTERN_ACHIEVEMENT_DIARY, 24));
		// wilderness easy
		add("wilderness", EASY, "Free Low Alchemy", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 1));
		add("wilderness", EASY, "Wilderness Lever", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 2));
		add("wilderness", EASY, "Pray at Chaos Altar", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 3));
		add("wilderness", EASY, "Chaos RC Altar", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 4));
		add("wilderness", EASY, "Mammoth", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 5));
		add("wilderness", EASY, "Earth Warrior", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 6));
		add("wilderness", EASY, "Demonic Ruins", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 7));
		add("wilderness", EASY, "The Lair", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 8));
		add("wilderness", EASY, "Spider Eggs", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 9));
		add("wilderness", EASY, "Iron Ore", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 10));
		add("wilderness", EASY, "Enter the Abyss", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 11));
		add("wilderness", EASY, "Team Cape", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 12));
		// wilderness elite
		add("wilderness", ELITE, "Three bosses", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 3));
		add("wilderness", ELITE, "Teleport to Ghorrock", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 5));
		add("wilderness", ELITE, "Dark Crab in Resource Area", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 7));
		add("wilderness", ELITE, "Rune Scimitar in Resource Area", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 8));
		add("wilderness", ELITE, "Rogues' Castle Chest", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 9));
		add("wilderness", ELITE, "Spiritual Mage", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 10));
		add("wilderness", ELITE, "Chop and Burn Magic Logs", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 11));
		// wilderness hard
		add("wilderness", HARD, "God Spell on Player", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 25));
		add("wilderness", HARD, "Air Orb", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 26));
		add("wilderness", HARD, "Black Salamander", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 27));
		add("wilderness", HARD, "Adamant Scimitar in Resource Area", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 28));
		add("wilderness", HARD, "Lava Dragon and Bury", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 29));
		add("wilderness", HARD, "Chaos Elemental", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 30));
		add("wilderness", HARD, "Three Bosses", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 31));
		add("wilderness", HARD, "Agility Shortcut", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 0));
		add("wilderness", HARD, "Spiritual Warrior", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 1));
		add("wilderness", HARD, "Fishing a Raw Lava Eel", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY2, 2));
		// wilderness medium
		add("wilderness", MEDIUM, "Mine Mithril", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 13));
		add("wilderness", MEDIUM, "Ent Yew", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 14));
		add("wilderness", MEDIUM, "Enter Wilderness God Wars", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 15));
		add("wilderness", MEDIUM, "Wilderness Agility Course", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 16));
		add("wilderness", MEDIUM, "Kill Green Dragon", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 18));
		add("wilderness", MEDIUM, "Kill Ankou", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 19));
		add("wilderness", MEDIUM, "Earth Orb", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 20));
		add("wilderness", MEDIUM, "Kill Bloodveld in God Wars Dungeon", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 21));
		add("wilderness", MEDIUM, "Emblem Trader", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 22));
		add("wilderness", MEDIUM, "Gold Helmet in Resource Area", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 23));
		add("wilderness", MEDIUM, "Muddy Chest", varpBit(VarPlayerID.WILDERNESS_ACHIEVEMENT_DIARY, 24));
		TASKS = Collections.unmodifiableList(tasks);
		tasks = null;
	}
}
