package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** One buildable amenity hotspot on a Sailing island. */
@Value
public class IslandAmenity
{
	String island;
	String name;
	boolean built;
}
