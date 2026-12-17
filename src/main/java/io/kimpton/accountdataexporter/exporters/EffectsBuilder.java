package io.kimpton.accountdataexporter.exporters;

import io.kimpton.accountdataexporter.model.AntifireStatus;
import io.kimpton.accountdataexporter.model.Effects;
import io.kimpton.accountdataexporter.model.PoisonStatus;
import java.util.ArrayList;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.Prayer;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;

/** Mappings follow RuneLite's own Poison, Timers & Buffs and Prayer plugins. */
public class EffectsBuilder
{
	/** Poison varp at or above this is venom. */
	static final int VENOM_THRESHOLD = 1_000_000;
	/** Negative poison varp is immunity: -38..-1 antipoison, below -38 antivenom. */
	static final int ANTIVENOM_CUTOFF = -38;

	@Inject
	private Client client;

	public Effects build()
	{
		return new Effects(
			classifyPoison(client.getVarpValue(VarPlayerID.POISON)),
			new AntifireStatus(
				client.getVarbitValue(VarbitID.ANTIFIRE_POTION) > 0,
				client.getVarbitValue(VarbitID.SUPER_ANTIFIRE_POTION) > 0),
			activePrayers());
	}

	public static PoisonStatus classifyPoison(int raw)
	{
		if (raw >= VENOM_THRESHOLD)
		{
			return new PoisonStatus("venomed", "none", raw);
		}
		if (raw > 0)
		{
			return new PoisonStatus("poisoned", "none", raw);
		}
		if (raw == 0)
		{
			return new PoisonStatus("clear", "none", raw);
		}
		return new PoisonStatus("clear", raw < ANTIVENOM_CUTOFF ? "antivenom" : "antipoison", raw);
	}

	/** Reads each prayer's own varbit rather than the deprecated {@code isPrayerActive}, which
	 *  can't tell Deadeye from Eagle Eye or Mystic Vigour from Mystic Might. Those pairs share a
	 *  prayer-book slot, so either varbit counts as the slot being on, and (as RuneLite's prayer
	 *  plugin does) it is named as the upgrade when that is unlocked and the player isn't in LMS. */
	private List<String> activePrayers()
	{
		boolean inLms = client.getVarbitValue(VarbitID.BR_INGAME) != 0;
		boolean deadeye = !inLms && client.getVarbitValue(VarbitID.PRAYER_DEADEYE_UNLOCKED) != 0;
		boolean vigour = !inLms && client.getVarbitValue(VarbitID.PRAYER_MYSTIC_VIGOUR_UNLOCKED) != 0;

		List<String> active = new ArrayList<>();
		for (Prayer prayer : Prayer.values())
		{
			if (prayer == Prayer.DEADEYE || prayer == Prayer.MYSTIC_VIGOUR)
			{
				continue; // reported via their base slot below
			}
			if (prayer == Prayer.EAGLE_EYE)
			{
				if (isOn(Prayer.EAGLE_EYE) || isOn(Prayer.DEADEYE))
				{
					active.add((deadeye ? Prayer.DEADEYE : Prayer.EAGLE_EYE).name());
				}
			}
			else if (prayer == Prayer.MYSTIC_MIGHT)
			{
				if (isOn(Prayer.MYSTIC_MIGHT) || isOn(Prayer.MYSTIC_VIGOUR))
				{
					active.add((vigour ? Prayer.MYSTIC_VIGOUR : Prayer.MYSTIC_MIGHT).name());
				}
			}
			else if (isOn(prayer))
			{
				active.add(prayer.name());
			}
		}
		return active;
	}

	private boolean isOn(Prayer prayer)
	{
		return client.getVarbitValue(prayer.getVarbit()) != 0;
	}
}
