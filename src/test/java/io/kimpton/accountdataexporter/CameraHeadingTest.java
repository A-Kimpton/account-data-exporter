package io.kimpton.accountdataexporter;

import org.junit.Assert;
import org.junit.Test;

/** Camera yaw runs anticlockwise from north in 1/16384ths of a turn; the export is clockwise degrees. */
public class CameraHeadingTest
{
	@Test
	public void compassPoints()
	{
		Assert.assertEquals(0, SnapshotService.cameraHeading(0));
		Assert.assertEquals(270, SnapshotService.cameraHeading(4096));
		Assert.assertEquals(180, SnapshotService.cameraHeading(8192));
		Assert.assertEquals(90, SnapshotService.cameraHeading(12288));
	}

	@Test
	public void staysBelow360WhenRoundingUpToNorth()
	{
		Assert.assertEquals(0, SnapshotService.cameraHeading(1));
		Assert.assertEquals(0, SnapshotService.cameraHeading(16383));
	}
}
