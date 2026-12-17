package io.kimpton.accountdataexporter.exporters;

import io.kimpton.accountdataexporter.model.FoundryMould;
import io.kimpton.accountdataexporter.model.GiantsFoundry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;

/** Reputation is a varp; each purchasable mould has its own unlock varbit. Each part (ricasso =
 *  forte, blade, tip) has 6 free moulds then 5 bought ones, matching the _7.._11 varbit suffixes.
 *  Names are assigned in ascending Smithing level, the order of Kovac's shop and of Easy Giants'
 *  Foundry's Mould enum; the IDs are from gameval, the ID-to-name pairing is inferred. */
public class GiantsFoundryBuilder
{
	static final class Mould
	{
		final String name;
		final String type;
		final int varbit;

		Mould(String name, String type, int varbit)
		{
			this.name = name;
			this.type = type;
			this.varbit = varbit;
		}
	}

	static final List<Mould> MOULDS = Collections.unmodifiableList(Arrays.asList(
		new Mould("Stiletto Forte", "forte", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_RICASSO_7),
		new Mould("Defender Base", "forte", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_RICASSO_8),
		new Mould("Juggernaut Forte", "forte", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_RICASSO_9),
		new Mould("Chopper Forte +1", "forte", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_RICASSO_10),
		new Mould("Spiker!", "forte", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_RICASSO_11),
		new Mould("Flamberge Blade", "blade", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_BLADE_7),
		new Mould("Serpent Blade", "blade", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_BLADE_8),
		new Mould("Claymore Blade", "blade", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_BLADE_9),
		new Mould("Fleur de Blade", "blade", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_BLADE_10),
		new Mould("Choppa!", "blade", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_BLADE_11),
		new Mould("Corrupted Point", "tip", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_TIP_7),
		new Mould("Defenders Tip", "tip", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_TIP_8),
		new Mould("Serrated Tip", "tip", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_TIP_9),
		new Mould("Needle Point", "tip", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_TIP_10),
		new Mould("The Point!", "tip", VarbitID.GIANTS_FOUNDRY_UNLOCKED_MOULD_TIP_11)));

	@Inject
	private Client client;

	public GiantsFoundry build()
	{
		List<FoundryMould> moulds = new ArrayList<>(MOULDS.size());
		int unlocked = 0;
		for (Mould mould : MOULDS)
		{
			boolean has = client.getVarbitValue(mould.varbit) != 0;
			unlocked += has ? 1 : 0;
			moulds.add(new FoundryMould(mould.name, mould.type, has));
		}
		return new GiantsFoundry(client.getVarpValue(VarPlayerID.GIANTS_FOUNDRY_REWARD_SHOP_POINTS),
			unlocked, MOULDS.size(), moulds);
	}
}
