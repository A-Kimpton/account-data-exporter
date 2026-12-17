package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** One diary task. {@code name} is a short label (e.g. "Steal Cake"), not the journal's full text. */
@Value
public class DiaryTask
{
	String name;
	boolean completed;
}
