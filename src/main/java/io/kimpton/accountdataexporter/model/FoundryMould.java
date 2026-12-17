package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** One purchasable Giants' Foundry mould. {@code type} is forte, blade or tip. */
@Value
public class FoundryMould
{
	String name;
	String type;
	boolean unlocked;
}
