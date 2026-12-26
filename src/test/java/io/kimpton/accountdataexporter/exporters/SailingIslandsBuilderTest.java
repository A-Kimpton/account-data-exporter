package io.kimpton.accountdataexporter.exporters;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.kimpton.accountdataexporter.model.IslandAmenity;
import io.kimpton.accountdataexporter.model.LostSchematic;
import io.kimpton.accountdataexporter.model.SailingIslands;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.runelite.api.gameval.VarbitID;
import org.junit.Assert;
import org.junit.Test;

public class SailingIslandsBuilderTest
{
	private static SailingIslands buildWith(Integer... setVarbits)
	{
		Set<Integer> set = new HashSet<>(Arrays.asList(setVarbits));
		return SailingIslandsBuilder.build(id -> set.contains(id) ? 1 : 0);
	}

	@Test
	public void tablesAreCompleteWithUniqueNamesAndVarbits()
	{
		Assert.assertEquals(29, SailingIslandsBuilder.AMENITIES.size());
		Assert.assertEquals(12, SailingIslandsBuilder.SCHEMATICS.size());

		Set<String> names = new HashSet<>();
		Set<Integer> varbits = new HashSet<>();
		for (SailingIslandsBuilder.Amenity amenity : SailingIslandsBuilder.AMENITIES)
		{
			String key = amenity.island + "/" + amenity.name;
			Assert.assertTrue("duplicate amenity " + key, names.add(key));
			Assert.assertTrue("duplicate varbit for " + key, varbits.add(amenity.varbit));
		}
		int lockboxes = 0;
		for (SailingIslandsBuilder.Schematic schematic : SailingIslandsBuilder.SCHEMATICS)
		{
			Assert.assertTrue("duplicate schematic " + schematic.name, names.add(schematic.name));
			Assert.assertTrue("duplicate varbit for " + schematic.name, varbits.add(schematic.learnedVarbit));
			Assert.assertEquals(schematic.name, schematic.lockboxIsland == null, schematic.lockboxVarbit == null);
			if (schematic.lockboxVarbit != null)
			{
				lockboxes++;
				Assert.assertTrue("duplicate lockbox varbit for " + schematic.name, varbits.add(schematic.lockboxVarbit));
			}
		}
		Assert.assertEquals(10, lockboxes);
	}

	@Test
	public void onlySetVarbitsCountAsBuilt()
	{
		SailingIslands islands = buildWith(VarbitID.AMENITY_LOOM_LAGUNA_AURORAE, VarbitID.AMENITY_BANKCHEST_WYRMSCRAIG);

		Assert.assertEquals(2, islands.getAmenitiesBuilt());
		Assert.assertEquals(29, islands.getAmenitiesTotal());
		Assert.assertEquals(
			Arrays.asList(
				new IslandAmenity("Laguna Aurorae", "Loom", true),
				new IslandAmenity("Wyrmscraig", "Bank chest", true)),
			islands.getAmenities().stream().filter(IslandAmenity::isBuilt).collect(Collectors.toList()));
	}

	@Test
	public void lockboxStateIsSeparateFromLearnedState()
	{
		SailingIslands islands = buildWith(VarbitID.LOST_SCHEMATIC_ANGLERS_UNLOCKED, VarbitID.LOST_SCHEMATIC_BALLISTIC_ATTRACTOR);

		Assert.assertEquals(1, islands.getSchematicsLearned());
		Assert.assertEquals(12, islands.getSchematicsTotal());
		Assert.assertTrue(islands.getSchematics().contains(
			new LostSchematic("Gale catcher", false, "Anglers' Retreat", true)));
		Assert.assertTrue(islands.getSchematics().contains(
			new LostSchematic("Ballistic attractor", true, null, null)));
	}

	@Test
	public void npcSchematicsOmitLockboxKeysAndRoundTrip()
	{
		Gson gson = new Gson();
		SailingIslands original = buildWith(VarbitID.LOST_SCHEMATIC_BOSUNS_WORKBENCH);

		JsonObject json = gson.toJsonTree(original).getAsJsonObject();
		JsonObject first = json.getAsJsonArray("schematics").get(0).getAsJsonObject();
		Assert.assertFalse(first.get("lockboxOpened").getAsBoolean());
		JsonObject last = json.getAsJsonArray("schematics").get(11).getAsJsonObject();
		Assert.assertTrue(last.get("learned").getAsBoolean());
		Assert.assertFalse(last.has("lockboxIsland"));
		Assert.assertFalse(last.has("lockboxOpened"));
		Assert.assertEquals(original, gson.fromJson(json, SailingIslands.class));
	}
}
