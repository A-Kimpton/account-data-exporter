package io.kimpton.accountdataexporter.model;

import java.util.List;
import lombok.Value;

/** Observed status effects: poison/venom, antifire protection and active prayers. Read straight
 *  from client vars each export; nothing is inferred from timers, inventory or animations. */
@Value
public class Effects
{
	PoisonStatus poison;
	AntifireStatus antifire;
	/** {@code Prayer} enum names; an empty list means the prayers were read and none are on. */
	List<String> activePrayers;
}
