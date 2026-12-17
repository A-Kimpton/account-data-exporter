package io.kimpton.accountdataexporter.exporters;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Assert;
import org.junit.Test;

/** The task table must line up with the per-tier totals the builder reports (OSRS Wiki counts). */
public class DiaryTaskTableTest
{
	private static final Map<String, int[]> WIKI_TOTALS = new HashMap<>();

	static
	{
		WIKI_TOTALS.put("ardougne", new int[]{10, 12, 12, 8});
		WIKI_TOTALS.put("desert", new int[]{11, 12, 10, 6});
		WIKI_TOTALS.put("falador", new int[]{11, 14, 11, 6});
		WIKI_TOTALS.put("fremennik", new int[]{10, 9, 9, 6});
		WIKI_TOTALS.put("kandarin", new int[]{11, 14, 11, 7});
		WIKI_TOTALS.put("karamja", new int[]{10, 19, 10, 5});
		WIKI_TOTALS.put("kourend_kebos", new int[]{12, 13, 10, 8});
		WIKI_TOTALS.put("lumbridge_draynor", new int[]{12, 12, 11, 6});
		WIKI_TOTALS.put("morytania", new int[]{11, 11, 10, 6});
		WIKI_TOTALS.put("varrock", new int[]{14, 13, 10, 5});
		WIKI_TOTALS.put("western_provinces", new int[]{11, 13, 13, 7});
		WIKI_TOTALS.put("wilderness", new int[]{12, 11, 10, 7});
	}

	@Test
	public void everyTierHasItsWikiTaskCount()
	{
		Map<String, int[]> counted = new HashMap<>();
		for (DiaryTaskTable.Task task : DiaryTaskTable.TASKS)
		{
			Assert.assertTrue("unknown region " + task.region, WIKI_TOTALS.containsKey(task.region));
			counted.computeIfAbsent(task.region, k -> new int[4])[task.tier]++;
		}
		for (Map.Entry<String, int[]> e : WIKI_TOTALS.entrySet())
		{
			Assert.assertArrayEquals(e.getKey(), e.getValue(), counted.get(e.getKey()));
		}
		Assert.assertEquals(492, DiaryTaskTable.TASKS.size());
	}

	@Test
	public void taskNamesAreUniqueWithinATier()
	{
		Set<String> seen = new HashSet<>();
		for (DiaryTaskTable.Task task : DiaryTaskTable.TASKS)
		{
			Assert.assertTrue("duplicate " + task.region + "/" + task.tier + "/" + task.name,
				seen.add(task.region + "/" + task.tier + "/" + task.name));
		}
	}
}
