package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** Decoded poison varp. {@code state} is clear/poisoned/venomed; {@code immunity} is
 *  none/antipoison/antivenom (only possible while clear); {@code raw} is the varp itself. */
@Value
public class PoisonStatus
{
	String state;
	String immunity;
	int raw;
}
