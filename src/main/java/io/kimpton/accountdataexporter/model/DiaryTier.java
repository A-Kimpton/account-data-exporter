package io.kimpton.accountdataexporter.model;

import java.util.List;
import lombok.Value;

/** One diary tier. {@code complete} means the reward has been claimed ({@code value} is the raw
 *  reward varbit); {@code allTasksDone} means every task is done, claimed or not. */
@Value
public class DiaryTier
{
	boolean complete;
	int value;
	boolean allTasksDone;
	int tasksCompleted;
	int tasksTotal;
	/** Per-task state, or null (omitted) when the diary task list toggle is off. */
	List<DiaryTask> tasks;
}
