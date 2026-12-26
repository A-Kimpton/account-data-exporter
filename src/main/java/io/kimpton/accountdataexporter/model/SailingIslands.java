package io.kimpton.accountdataexporter.model;

import java.util.List;
import lombok.Value;

/** Sailing island progress: every buildable amenity and every lost schematic, incomplete ones
 *  included. */
@Value
public class SailingIslands
{
	int amenitiesBuilt;
	int amenitiesTotal;
	List<IslandAmenity> amenities;
	int schematicsLearned;
	int schematicsTotal;
	List<LostSchematic> schematics;
}
