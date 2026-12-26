package io.kimpton.accountdataexporter.model;

import java.util.List;
import java.util.Map;
import lombok.Builder;
import lombok.Value;

/** Top-level export document written to disk. Sections are nullable: a section disabled in config
 *  is omitted entirely (the consumer should treat an absent key as "not exported"). */
@Value
@Builder
public class Snapshot
{
	String schemaVersion; // semver: major=breaking, minor=new content block, patch=added fields
	String exportVersion;
	long timestamp;
	String timestampIso;

	String rsn;
	int world;
	String gameState;
	int combatLevel;
	int totalLevel;
	long totalXp;
	int accountType;
	String accountTypeName;

	int fps;
	int exportIntervalTicks;
	String exportDirectory;

	Status status;
	Effects effects;
	Location location;
	Animation animation;
	CombatState combat;

	long carriedValue;
	long knownAccountValue;
	long grandExchangeAccountValueEstimate;
	long knownAccountValueWithGeEstimate;

	Map<String, SkillStat> skills;
	Container inventory;
	Container equipment;
	Container bank;
	Container seedVault;
	Container lootingBag;
	Container seedBox;
	Container tackleBox;
	Container forestryKit;
	Container huntsmansKit;
	Container potionStorage;
	List<Integer> bankTabSizes;
	GrandExchange grandExchange;
	Quests quests;
	AchievementDiaries achievementDiaries;
	CombatAchievements combatAchievements;
	SlayerState slayer;
	HunterRumours hunterRumours;
	GiantsFoundry giantsFoundry;
	SailingIslands sailingIslands;
	BankTags bankTags;
	InventorySetups inventorySetups;
}
