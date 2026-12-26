package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** One lost schematic. {@code lockboxIsland} and {@code lockboxOpened} are null for the two
 *  schematics given by NPCs instead of a lockbox. */
@Value
public class LostSchematic
{
	String name;
	boolean learned;
	String lockboxIsland;
	Boolean lockboxOpened;
}
