package io.kimpton.accountdataexporter;

import com.google.gson.Gson;
import io.kimpton.accountdataexporter.model.Container;
import io.kimpton.accountdataexporter.model.ItemStack;
import io.kimpton.accountdataexporter.model.Snapshot;
import java.util.Collections;
import org.junit.Assert;
import org.junit.Test;

/** The writer skips unchanged snapshots; a container that is merely re-read (new
 *  lastSeenTimestamp, same items) must not count as a change, or the files get rewritten
 *  every export while it stays open. */
public class SnapshotWriterTest
{
	private final Gson gson = new Gson();

	private static Container container(long lastSeen, int quantity)
	{
		return new Container(true, false, lastSeen, quantity * 10L, 1,
			Collections.singletonList(new ItemStack(0, 143, "Prayer potion(1)", quantity, 10L, quantity * 10L, 1, quantity)));
	}

	private static Snapshot snapshot(long lastSeen, int quantity)
	{
		Container c = container(lastSeen, quantity);
		return Snapshot.builder()
			.rsn("Example")
			.inventory(c).equipment(c).bank(c)
			.seedVault(c).lootingBag(c)
			.seedBox(c).tackleBox(c).forestryKit(c).huntsmansKit(c)
			.potionStorage(c)
			.build();
	}

	@Test
	public void refreshedContainerTimestampsAreNotAChange()
	{
		Assert.assertEquals(
			SnapshotWriter.contentKey(gson, snapshot(1000L, 5)),
			SnapshotWriter.contentKey(gson, snapshot(2000L, 5)));
	}

	@Test
	public void changedContainerContentsAreAChange()
	{
		Assert.assertNotEquals(
			SnapshotWriter.contentKey(gson, snapshot(1000L, 5)),
			SnapshotWriter.contentKey(gson, snapshot(1000L, 6)));
	}
}
