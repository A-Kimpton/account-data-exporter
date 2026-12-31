package io.kimpton.accountdataexporter.model;

import lombok.Value;

/** Where the player's camera is looking, as opposed to where the character is facing. */
@Value
public class Camera
{
	/** Compass degrees, 0-359: 0 = north, 90 = east, 180 = south, 270 = west. */
	int heading;
}
