package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** Dragonfire potion protection. {@code antifire} covers antifire and extended antifire;
 *  {@code superAntifire} covers super and extended super antifire (each pair shares a varbit).
 *  Shields and other non-potion dragonfire protection are not reflected here. */
@Value
public class AntifireStatus
{
	boolean antifire;
	boolean superAntifire;
}
