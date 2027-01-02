package com.geel.hunterrumours.enums;

import lombok.AllArgsConstructor;

@AllArgsConstructor
enum LocationMetric
{
	BIRDS("bird", "birds"),
	CHINCHOMPAS("chinchompa", "chinchompas"),
	JERBOAS("jerboa", "jerboas"),
	KEBBITS("kebbit", "kebbits"),
	BUTTERFLIES("butterfly", "butterflies"),
	MOTHS("moth", "moths"),
	YOUNG_TREES("young tree", "young trees"),
	DEADFALL_SITES("deadfall site", "deadfall sites"),
	PITS("pit", "pits"),
	GOAT_PITS("goat pit", "goat pits"),
	TRACK_STARTS("starting burrow", "starting burrows"),
	STARTING_AREAS("starting area", "starting areas");

	private final String singular;
	private final String plural;

	String format(int count)
	{
		return count + " " + (count == 1 ? singular : plural);
	}
}
