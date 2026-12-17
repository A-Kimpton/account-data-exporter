package io.kimpton.accountdataexporter.exporters;

import io.kimpton.accountdataexporter.model.AchievementDiaries;
import io.kimpton.accountdataexporter.model.DiaryRegion;
import io.kimpton.accountdataexporter.model.DiaryTask;
import io.kimpton.accountdataexporter.model.DiaryTier;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarbitID;

/** Per tier: the reward varbit (non-zero once the reward is claimed), the "all tasks done" varbit,
 *  and the completed-task count varbit. Task totals aren't held client-side, so they're the fixed
 *  per-tier counts from the OSRS Wiki (492 tasks overall); update them if Jagex adds tasks. */
public class AchievementDiaryBuilder
{
	/** Marks a tier with no "all tasks done" varbit; its done flag comes from count >= total. */
	private static final int NO_DONE_VARBIT = -1;

	@Inject
	private Client client;

	// Set per build(); only read on the client thread during that call.
	private boolean includeTasks;

	/** Reward, done and count varbits plus the task total for one tier. */
	private static final class Tier
	{
		final int reward;
		final int done;
		final int count;
		final int total;

		Tier(int reward, int done, int count, int total)
		{
			this.reward = reward;
			this.done = done;
			this.count = count;
			this.total = total;
		}
	}

	public AchievementDiaries build(boolean includeTasks)
	{
		this.includeTasks = includeTasks;
		List<DiaryRegion> regions = new ArrayList<>();

		regions.add(region("ardougne", "Ardougne",
			new Tier(VarbitID.ARDOUGNE_EASY_REWARD, VarbitID.ARDOUGNE_DIARY_EASY_COMPLETE, VarbitID.ARDOUGNE_EASY_COUNT, 10),
			new Tier(VarbitID.ARDOUGNE_MEDIUM_REWARD, VarbitID.ARDOUGNE_DIARY_MEDIUM_COMPLETE, VarbitID.ARDOUGNE_MED_COUNT, 12),
			new Tier(VarbitID.ARDOUGNE_HARD_REWARD, VarbitID.ARDOUGNE_DIARY_HARD_COMPLETE, VarbitID.ARDOUGNE_HARD_COUNT, 12),
			new Tier(VarbitID.ARDOUGNE_ELITE_REWARD, VarbitID.ARDOUGNE_DIARY_ELITE_COMPLETE, VarbitID.ARDOUGNE_ELITE_COUNT, 8)));
		regions.add(region("desert", "Desert",
			new Tier(VarbitID.DESERT_EASY_REWARD, VarbitID.DESERT_DIARY_EASY_COMPLETE, VarbitID.DESERT_EASY_COUNT, 11),
			new Tier(VarbitID.DESERT_MEDIUM_REWARD, VarbitID.DESERT_DIARY_MEDIUM_COMPLETE, VarbitID.DESERT_MED_COUNT, 12),
			new Tier(VarbitID.DESERT_HARD_REWARD, VarbitID.DESERT_DIARY_HARD_COMPLETE, VarbitID.DESERT_HARD_COUNT, 10),
			new Tier(VarbitID.DESERT_ELITE_REWARD, VarbitID.DESERT_DIARY_ELITE_COMPLETE, VarbitID.DESERT_ELITE_COUNT, 6)));
		regions.add(region("falador", "Falador",
			new Tier(VarbitID.FALADOR_EASY_REWARD, VarbitID.FALADOR_DIARY_EASY_COMPLETE, VarbitID.FALADOR_EASY_COUNT, 11),
			new Tier(VarbitID.FALADOR_MEDIUM_REWARD, VarbitID.FALADOR_DIARY_MEDIUM_COMPLETE, VarbitID.FALADOR_MED_COUNT, 14),
			new Tier(VarbitID.FALADOR_HARD_REWARD, VarbitID.FALADOR_DIARY_HARD_COMPLETE, VarbitID.FALADOR_HARD_COUNT, 11),
			new Tier(VarbitID.FALADOR_ELITE_REWARD, VarbitID.FALADOR_DIARY_ELITE_COMPLETE, VarbitID.FALADOR_ELITE_COUNT, 6)));
		regions.add(region("fremennik", "Fremennik",
			new Tier(VarbitID.FREMENNIK_EASY_REWARD, VarbitID.FREMENNIK_DIARY_EASY_COMPLETE, VarbitID.FREMENNIK_EASY_COUNT, 10),
			new Tier(VarbitID.FREMENNIK_MEDIUM_REWARD, VarbitID.FREMENNIK_DIARY_MEDIUM_COMPLETE, VarbitID.FREMENNIK_MED_COUNT, 9),
			new Tier(VarbitID.FREMENNIK_HARD_REWARD, VarbitID.FREMENNIK_DIARY_HARD_COMPLETE, VarbitID.FREMENNIK_HARD_COUNT, 9),
			new Tier(VarbitID.FREMENNIK_ELITE_REWARD, VarbitID.FREMENNIK_DIARY_ELITE_COMPLETE, VarbitID.FREMENNIK_ELITE_COUNT, 6)));
		regions.add(region("kandarin", "Kandarin",
			new Tier(VarbitID.KANDARIN_EASY_REWARD, VarbitID.KANDARIN_DIARY_EASY_COMPLETE, VarbitID.KANDARIN_EASY_COUNT, 11),
			new Tier(VarbitID.KANDARIN_MEDIUM_REWARD, VarbitID.KANDARIN_DIARY_MEDIUM_COMPLETE, VarbitID.KANDARIN_MED_COUNT, 14),
			new Tier(VarbitID.KANDARIN_HARD_REWARD, VarbitID.KANDARIN_DIARY_HARD_COMPLETE, VarbitID.KANDARIN_HARD_COUNT, 11),
			new Tier(VarbitID.KANDARIN_ELITE_REWARD, VarbitID.KANDARIN_DIARY_ELITE_COMPLETE, VarbitID.KANDARIN_ELITE_COUNT, 7)));
		// Karamja predates the shared diary system and has no "all tasks done" varbit for easy-hard
		// (ATJUN_*_DONE is set mid-tier, e.g. at 4/10 hard), so those tiers fall back to count >= total.
		regions.add(region("karamja", "Karamja",
			new Tier(VarbitID.ATJUN_EASY_REWARD, NO_DONE_VARBIT, VarbitID.KARAMJA_EASY_COUNT, 10),
			new Tier(VarbitID.ATJUN_MED_REWARD, NO_DONE_VARBIT, VarbitID.KARAMJA_MED_COUNT, 19),
			new Tier(VarbitID.ATJUN_HARD_REWARD, NO_DONE_VARBIT, VarbitID.KARAMJA_HARD_COUNT, 10),
			new Tier(VarbitID.KARAMJA_ELITE_REWARD, VarbitID.KARAMJA_DIARY_ELITE_COMPLETE, VarbitID.KARAMJA_ELITE_COUNT, 5)));
		regions.add(region("kourend_kebos", "Kourend & Kebos",
			new Tier(VarbitID.KOUREND_EASY_REWARD, VarbitID.KOUREND_DIARY_EASY_COMPLETE, VarbitID.KOUREND_EASY_COUNT, 12),
			new Tier(VarbitID.KOUREND_MEDIUM_REWARD, VarbitID.KOUREND_DIARY_MEDIUM_COMPLETE, VarbitID.KOUREND_MED_COUNT, 13),
			new Tier(VarbitID.KOUREND_HARD_REWARD, VarbitID.KOUREND_DIARY_HARD_COMPLETE, VarbitID.KOUREND_HARD_COUNT, 10),
			new Tier(VarbitID.KOUREND_ELITE_REWARD, VarbitID.KOUREND_DIARY_ELITE_COMPLETE, VarbitID.KOUREND_ELITE_COUNT, 8)));
		regions.add(region("lumbridge_draynor", "Lumbridge & Draynor",
			new Tier(VarbitID.LUMBRIDGE_EASY_REWARD, VarbitID.LUMBRIDGE_DIARY_EASY_COMPLETE, VarbitID.LUMBRIDGE_EASY_COUNT, 12),
			new Tier(VarbitID.LUMBRIDGE_MEDIUM_REWARD, VarbitID.LUMBRIDGE_DIARY_MEDIUM_COMPLETE, VarbitID.LUMBRIDGE_MED_COUNT, 12),
			new Tier(VarbitID.LUMBRIDGE_HARD_REWARD, VarbitID.LUMBRIDGE_DIARY_HARD_COMPLETE, VarbitID.LUMBRIDGE_HARD_COUNT, 11),
			new Tier(VarbitID.LUMBRIDGE_ELITE_REWARD, VarbitID.LUMBRIDGE_DIARY_ELITE_COMPLETE, VarbitID.LUMBRIDGE_ELITE_COUNT, 6)));
		regions.add(region("morytania", "Morytania",
			new Tier(VarbitID.MORYTANIA_EASY_REWARD, VarbitID.MORYTANIA_DIARY_EASY_COMPLETE, VarbitID.MORYTANIA_EASY_COUNT, 11),
			new Tier(VarbitID.MORYTANIA_MEDIUM_REWARD, VarbitID.MORYTANIA_DIARY_MEDIUM_COMPLETE, VarbitID.MORYTANIA_MED_COUNT, 11),
			new Tier(VarbitID.MORYTANIA_HARD_REWARD, VarbitID.MORYTANIA_DIARY_HARD_COMPLETE, VarbitID.MORYTANIA_HARD_COUNT, 10),
			new Tier(VarbitID.MORYTANIA_ELITE_REWARD, VarbitID.MORYTANIA_DIARY_ELITE_COMPLETE, VarbitID.MORYTANIA_ELITE_COUNT, 6)));
		regions.add(region("varrock", "Varrock",
			new Tier(VarbitID.VARROCK_EASY_REWARD, VarbitID.VARROCK_DIARY_EASY_COMPLETE, VarbitID.VARROCK_EASY_COUNT, 14),
			new Tier(VarbitID.VARROCK_MEDIUM_REWARD, VarbitID.VARROCK_DIARY_MEDIUM_COMPLETE, VarbitID.VARROCK_MED_COUNT, 13),
			new Tier(VarbitID.VARROCK_HARD_REWARD, VarbitID.VARROCK_DIARY_HARD_COMPLETE, VarbitID.VARROCK_HARD_COUNT, 10),
			new Tier(VarbitID.VARROCK_ELITE_REWARD, VarbitID.VARROCK_DIARY_ELITE_COMPLETE, VarbitID.VARROCK_ELITE_COUNT, 5)));
		regions.add(region("western_provinces", "Western Provinces",
			new Tier(VarbitID.WESTERN_EASY_REWARD, VarbitID.WESTERN_DIARY_EASY_COMPLETE, VarbitID.WESTERN_EASY_COUNT, 11),
			new Tier(VarbitID.WESTERN_MEDIUM_REWARD, VarbitID.WESTERN_DIARY_MEDIUM_COMPLETE, VarbitID.WESTERN_MED_COUNT, 13),
			new Tier(VarbitID.WESTERN_HARD_REWARD, VarbitID.WESTERN_DIARY_HARD_COMPLETE, VarbitID.WESTERN_HARD_COUNT, 13),
			new Tier(VarbitID.WESTERN_ELITE_REWARD, VarbitID.WESTERN_DIARY_ELITE_COMPLETE, VarbitID.WESTERN_ELITE_COUNT, 7)));
		regions.add(region("wilderness", "Wilderness",
			new Tier(VarbitID.WILDERNESS_EASY_REWARD, VarbitID.WILDERNESS_DIARY_EASY_COMPLETE, VarbitID.WILDERNESS_EASY_COUNT, 12),
			new Tier(VarbitID.WILDERNESS_MEDIUM_REWARD, VarbitID.WILDERNESS_DIARY_MEDIUM_COMPLETE, VarbitID.WILDERNESS_MED_COUNT, 11),
			new Tier(VarbitID.WILDERNESS_HARD_REWARD, VarbitID.WILDERNESS_DIARY_HARD_COMPLETE, VarbitID.WILDERNESS_HARD_COUNT, 10),
			new Tier(VarbitID.WILDERNESS_ELITE_REWARD, VarbitID.WILDERNESS_DIARY_ELITE_COMPLETE, VarbitID.WILDERNESS_ELITE_COUNT, 7)));

		int completedTiers = 0;
		int tasksCompleted = 0;
		int tasksTotal = 0;
		for (DiaryRegion region : regions)
		{
			completedTiers += region.getCompletedTierCount();
			tasksCompleted += region.getTasksCompleted();
			tasksTotal += region.getTasksTotal();
		}
		int totalTiers = regions.size() * 4;
		double completionPercent = totalTiers > 0 ? (completedTiers * 100.0) / totalTiers : 0.0;

		return new AchievementDiaries(completedTiers, totalTiers, completionPercent, regions, tasksCompleted, tasksTotal);
	}

	private DiaryRegion region(String key, String name, Tier easy, Tier medium, Tier hard, Tier elite)
	{
		DiaryTier[] tiers = {tier(key, DiaryTaskTable.EASY, easy), tier(key, DiaryTaskTable.MEDIUM, medium),
			tier(key, DiaryTaskTable.HARD, hard), tier(key, DiaryTaskTable.ELITE, elite)};

		int completed = 0;
		int tasksCompleted = 0;
		int tasksTotal = 0;
		for (DiaryTier t : tiers)
		{
			completed += t.isComplete() ? 1 : 0;
			tasksCompleted += t.getTasksCompleted();
			tasksTotal += t.getTasksTotal();
		}

		return new DiaryRegion(key, name, tiers[0], tiers[1], tiers[2], tiers[3],
			completed, 4, completed == 4, tasksCompleted, tasksTotal);
	}

	private DiaryTier tier(String region, int tierIndex, Tier tier)
	{
		int reward = client.getVarbitValue(tier.reward);
		int count = client.getVarbitValue(tier.count);
		boolean allDone = tier.done == NO_DONE_VARBIT ? count >= tier.total : client.getVarbitValue(tier.done) > 0;
		return new DiaryTier(reward > 0, reward, allDone, count, tier.total,
			includeTasks ? tasks(region, tierIndex) : null);
	}

	private List<DiaryTask> tasks(String region, int tierIndex)
	{
		List<DiaryTask> out = new ArrayList<>();
		for (DiaryTaskTable.Task task : DiaryTaskTable.TASKS)
		{
			if (task.tier == tierIndex && task.region.equals(region))
			{
				out.add(new DiaryTask(task.name, task.done.test(client)));
			}
		}
		return out;
	}
}
