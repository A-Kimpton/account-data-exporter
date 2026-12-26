package io.kimpton.accountdataexporter.exporters;

import io.kimpton.accountdataexporter.model.IslandAmenity;
import io.kimpton.accountdataexporter.model.LostSchematic;
import io.kimpton.accountdataexporter.model.SailingIslands;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.IntUnaryOperator;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarbitID;

/** Every island amenity, lost schematic and lockbox has its own varbit. The IDs are from gameval,
 *  the island and schematic names from the OSRS Wiki (the dragon helm's varbit is named TILLER). */
public class SailingIslandsBuilder
{
	static final class Amenity
	{
		final String island;
		final String name;
		final int varbit;

		Amenity(String island, String name, int varbit)
		{
			this.island = island;
			this.name = name;
			this.varbit = varbit;
		}
	}

	static final class Schematic
	{
		final String name;
		final int learnedVarbit;
		final String lockboxIsland;
		final Integer lockboxVarbit;

		Schematic(String name, int learnedVarbit, String lockboxIsland, Integer lockboxVarbit)
		{
			this.name = name;
			this.learnedVarbit = learnedVarbit;
			this.lockboxIsland = lockboxIsland;
			this.lockboxVarbit = lockboxVarbit;
		}
	}

	static final List<Amenity> AMENITIES = Collections.unmodifiableList(Arrays.asList(
		new Amenity("Chinchompa Island", "Cooking pot", VarbitID.AMENITY_COOKING_POT_CHINCHOMPA),
		new Amenity("Vatrachos Island", "Potter's wheel", VarbitID.AMENITY_POTTERY_WHEEL_VATRACHOS),
		new Amenity("Vatrachos Island", "Pottery oven", VarbitID.AMENITY_POTTERY_OVEN_VATRACHOS),
		new Amenity("Vatrachos Island", "Rowboat", VarbitID.AMENITY_ROWBOAT_VATRACHOS),
		new Amenity("Vatrachos Island", "Water pump", VarbitID.AMENITY_WATER_PUMP_VATRACHOS),
		new Amenity("The Onyx Crest", "Bank chest", VarbitID.AMENITY_BANKCHEST_ONYX_CREST),
		new Amenity("The Onyx Crest", "Furnace", VarbitID.AMENITY_FURNACE_ONYX_CREST),
		new Amenity("The Onyx Crest", "Water pump", VarbitID.AMENITY_WATER_PUMP_ONYX_CREST),
		new Amenity("Anglers' Retreat", "Cooking pot", VarbitID.AMENITY_COOKING_POT_ANGLERS),
		new Amenity("Anglers' Retreat", "Rowboat", VarbitID.AMENITY_ROWBOAT_ANGLERS),
		new Amenity("Anglers' Retreat", "Spinning wheel", VarbitID.AMENITY_SPINNING_WHEEL_ANGLERS),
		new Amenity("Laguna Aurorae", "Cooking pot", VarbitID.AMENITY_COOKING_POT_LAGUNA_AURORAE),
		new Amenity("Laguna Aurorae", "Loom", VarbitID.AMENITY_LOOM_LAGUNA_AURORAE),
		new Amenity("Laguna Aurorae", "Water pump", VarbitID.AMENITY_WATER_PUMP_LAGUNA_AURORAE),
		new Amenity("Charred Island", "Anvil", VarbitID.AMENITY_ANVIL_CHARRED_ISLAND),
		new Amenity("Charred Island", "Bank chest", VarbitID.AMENITY_BANKCHEST_CHARRED_ISLAND),
		new Amenity("Tear of the Soul", "Rowboat", VarbitID.AMENITY_ROWBOAT_SOUL_TEAR),
		new Amenity("Wyrmscraig", "Bank chest", VarbitID.AMENITY_BANKCHEST_WYRMSCRAIG),
		new Amenity("The Crown Jewel", "Cooking pot", VarbitID.AMENITY_COOKING_POT_CROWN_JEWEL),
		new Amenity("Deepfin Point", "Bank chest 1", VarbitID.AMENITY_BANKCHEST_DEEPFIN_1),
		new Amenity("Deepfin Point", "Bank chest 2", VarbitID.AMENITY_BANKCHEST_DEEPFIN_2),
		new Amenity("Sunbleak Island", "Bank chest", VarbitID.AMENITY_BANKCHEST_SUNBLEAK),
		new Amenity("Sunbleak Island", "Cooking pot", VarbitID.AMENITY_COOKING_POT_SUNBLEAK),
		new Amenity("Sunbleak Island", "Water pump", VarbitID.AMENITY_WATER_PUMP_SUNBLEAK),
		new Amenity("Ynysdail", "Rowboat", VarbitID.AMENITY_ROWBOAT_YNYSDAIL),
		new Amenity("Buccaneers' Haven", "Anvil", VarbitID.AMENITY_ANVIL_BUCCANEERS),
		new Amenity("Buccaneers' Haven", "Bank chest", VarbitID.AMENITY_BANKCHEST_BUCCANEERS),
		new Amenity("Buccaneers' Haven", "Furnace", VarbitID.AMENITY_FURNACE_BUCCANEERS),
		new Amenity("Buccaneers' Haven", "Rowboat", VarbitID.AMENITY_ROWBOAT_BUCCANEERS)));

	static final List<Schematic> SCHEMATICS = Collections.unmodifiableList(Arrays.asList(
		new Schematic("Salvaging station", VarbitID.LOST_SCHEMATIC_SALVAGING_STATION,
			"Chinchompa Island", VarbitID.LOST_SCHEMATIC_CHINCHOMPA_UNLOCKED),
		new Schematic("Gale catcher", VarbitID.LOST_SCHEMATIC_GALE_CATCHER,
			"Anglers' Retreat", VarbitID.LOST_SCHEMATIC_ANGLERS_UNLOCKED),
		new Schematic("Rosewood hull", VarbitID.LOST_SCHEMATIC_ROSEWOOD_HULL,
			"Shimmering Atoll", VarbitID.LOST_SCHEMATIC_SHIMMERING_UNLOCKED),
		new Schematic("Rosewood cargo hold", VarbitID.LOST_SCHEMATIC_ROSEWOOD_CARGO_HOLD,
			"The Crown Jewel", VarbitID.LOST_SCHEMATIC_CROWNJEWEL_UNLOCKED),
		new Schematic("Dragon cannon", VarbitID.LOST_SCHEMATIC_DRAGON_CANNON,
			"Deepfin Point", VarbitID.LOST_SCHEMATIC_DEEPFIN_UNLOCKED),
		new Schematic("Dragon helm", VarbitID.LOST_SCHEMATIC_DRAGON_TILLER,
			"Sunbleak Island", VarbitID.LOST_SCHEMATIC_SUNBLEAK_UNLOCKED),
		new Schematic("Dragon salvaging hook", VarbitID.LOST_SCHEMATIC_DRAGON_SALVAGING_HOOK,
			"Lledrith Island", VarbitID.LOST_SCHEMATIC_LLEDRITH_UNLOCKED),
		new Schematic("Eternal brazier", VarbitID.LOST_SCHEMATIC_ETERNAL_BRAZIER,
			"Buccaneers' Haven", VarbitID.LOST_SCHEMATIC_BUCCANEERS_UNLOCKED),
		new Schematic("Rosewood & cotton sails", VarbitID.LOST_SCHEMATIC_ROSEWOOD_SAIL,
			"Brittle Isle", VarbitID.LOST_SCHEMATIC_BRITTLE_UNLOCKED),
		new Schematic("Dragon keel", VarbitID.LOST_SCHEMATIC_DRAGON_KEEL,
			"Grimstone", VarbitID.LOST_SCHEMATIC_GRIMSTONE_UNLOCKED),
		new Schematic("Ballistic attractor", VarbitID.LOST_SCHEMATIC_BALLISTIC_ATTRACTOR, null, null),
		new Schematic("Bosun's workbench", VarbitID.LOST_SCHEMATIC_BOSUNS_WORKBENCH, null, null)));

	@Inject
	private Client client;

	public SailingIslands build()
	{
		return build(client::getVarbitValue);
	}

	static SailingIslands build(IntUnaryOperator varbits)
	{
		List<IslandAmenity> amenities = new ArrayList<>(AMENITIES.size());
		int built = 0;
		for (Amenity amenity : AMENITIES)
		{
			boolean has = varbits.applyAsInt(amenity.varbit) != 0;
			built += has ? 1 : 0;
			amenities.add(new IslandAmenity(amenity.island, amenity.name, has));
		}

		List<LostSchematic> schematics = new ArrayList<>(SCHEMATICS.size());
		int learned = 0;
		for (Schematic schematic : SCHEMATICS)
		{
			boolean has = varbits.applyAsInt(schematic.learnedVarbit) != 0;
			learned += has ? 1 : 0;
			Boolean opened = null;
			if (schematic.lockboxVarbit != null)
			{
				opened = varbits.applyAsInt(schematic.lockboxVarbit) != 0;
			}
			schematics.add(new LostSchematic(schematic.name, has, schematic.lockboxIsland, opened));
		}

		return new SailingIslands(built, AMENITIES.size(), amenities,
			learned, SCHEMATICS.size(), schematics);
	}
}
