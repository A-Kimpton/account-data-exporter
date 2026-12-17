package io.kimpton.accountdataexporter;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.kimpton.accountdataexporter.exporters.EffectsBuilder;
import io.kimpton.accountdataexporter.model.AntifireStatus;
import io.kimpton.accountdataexporter.model.Effects;
import io.kimpton.accountdataexporter.model.PoisonStatus;
import java.util.Collections;
import org.junit.Assert;
import org.junit.Test;

/** Poison varp decoding at every boundary, and the "empty list is a real answer" contract. */
public class EffectsBuilderTest
{
	private static void assertPoison(int raw, String state, String immunity)
	{
		PoisonStatus p = EffectsBuilder.classifyPoison(raw);
		Assert.assertEquals("state for " + raw, state, p.getState());
		Assert.assertEquals("immunity for " + raw, immunity, p.getImmunity());
		Assert.assertEquals(raw, p.getRaw());
	}

	@Test
	public void clear()
	{
		assertPoison(0, "clear", "none");
	}

	@Test
	public void poisoned()
	{
		assertPoison(1, "poisoned", "none");
		assertPoison(30, "poisoned", "none");
		assertPoison(999_999, "poisoned", "none");
	}

	@Test
	public void venomed()
	{
		assertPoison(1_000_000, "venomed", "none");
		assertPoison(1_000_004, "venomed", "none");
	}

	@Test
	public void antipoisonImmunity()
	{
		assertPoison(-1, "clear", "antipoison");
		assertPoison(-38, "clear", "antipoison");
	}

	@Test
	public void antivenomImmunity()
	{
		assertPoison(-39, "clear", "antivenom");
		assertPoison(-400, "clear", "antivenom");
	}

	@Test
	public void emptyPrayerListIsSerializedNotOmitted()
	{
		Effects effects = new Effects(EffectsBuilder.classifyPoison(0),
			new AntifireStatus(false, false), Collections.emptyList());
		JsonObject json = new Gson().toJsonTree(effects).getAsJsonObject();
		Assert.assertTrue(json.has("activePrayers"));
		Assert.assertEquals(0, json.getAsJsonArray("activePrayers").size());
	}
}
