package io.kimpton.accountdataexporter.exporters;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import io.kimpton.accountdataexporter.model.FoundryMould;
import io.kimpton.accountdataexporter.model.GiantsFoundry;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Assert;
import org.junit.Test;

public class GiantsFoundryBuilderTest
{
	@Test
	public void tableHasFiveMouldsPerTypeWithUniqueNamesAndVarbits()
	{
		Assert.assertEquals(15, GiantsFoundryBuilder.MOULDS.size());
		Map<String, Integer> perType = new HashMap<>();
		Set<String> names = new HashSet<>();
		Set<Integer> varbits = new HashSet<>();
		for (GiantsFoundryBuilder.Mould mould : GiantsFoundryBuilder.MOULDS)
		{
			perType.merge(mould.type, 1, Integer::sum);
			Assert.assertTrue("duplicate name " + mould.name, names.add(mould.name));
			Assert.assertTrue("duplicate varbit " + mould.varbit, varbits.add(mould.varbit));
		}
		Assert.assertEquals(Integer.valueOf(5), perType.get("forte"));
		Assert.assertEquals(Integer.valueOf(5), perType.get("blade"));
		Assert.assertEquals(Integer.valueOf(5), perType.get("tip"));
	}

	@Test
	public void lockedMouldsRoundTripAsFalse()
	{
		Gson gson = new Gson();
		GiantsFoundry original = new GiantsFoundry(1383, 1, 15, Arrays.asList(
			new FoundryMould("Stiletto Forte", "forte", true),
			new FoundryMould("Flamberge Blade", "blade", false)));

		JsonObject json = gson.toJsonTree(original).getAsJsonObject();
		Assert.assertFalse(json.getAsJsonArray("moulds").get(1).getAsJsonObject().get("unlocked").getAsBoolean());
		Assert.assertEquals(original, gson.fromJson(json, GiantsFoundry.class));
	}
}
