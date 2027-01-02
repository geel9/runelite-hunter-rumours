package com.geel.hunterrumours.enums;

import java.util.Map;
import java.util.StringJoiner;

import static com.geel.hunterrumours.enums.LocationMetric.*;
import static com.geel.hunterrumours.enums.RumourLocation.*;
import static java.util.Map.entry;

/** Each area uses its first declared marker as a key. Its marker count is independent of its hunting details. */
final class RumourLocationInfo
{
	private static final Map<RumourLocation, String> DETAILS = Map.ofEntries(
		// Trap sites and tracking starts from the December 2026 game map. Tree dimensions include the outer tiles.
		entry(SWAMP_LIZARD_CANIFIS_HUNTER_AREA, YOUNG_TREES.format(14)),
		entry(SWAMP_LIZARD_NORTH_WEST_OF_SLEPE, YOUNG_TREES.format(13)),
		entry(ORANGE_SALAMANDER_NECROPOLIS_HUNTER_1, YOUNG_TREES.format(5) + " in 6x5 tiles"),
		entry(ORANGE_SALAMANDER_UZER_HUNTER_AREA_1, YOUNG_TREES.format(12) + ", 3 close together in the south"),
		entry(ORANGE_SALAMANDER_THE_GREAT_CONCH_1, YOUNG_TREES.format(5) + " in 7x7 tiles"),
		entry(RED_SALAMANDER_OURANIA_HUNTER_AREA_1, YOUNG_TREES.format(12) + ", 6 south and 6 north-east"),
		entry(TECU_SALAMANDER_RALOS_RISE_1, YOUNG_TREES.format(5)),

		entry(WILD_KEBBIT_PISCATORIS_HUNTER_AREA_1, DEADFALL_SITES.format(10)),
		entry(WILD_KEBBIT_AUBURNVALE_1, DEADFALL_SITES.format(6)),
		entry(BARB_TAILED_KEBBIT_FELDIP_HUNTER_AREA_1, DEADFALL_SITES.format(8)),
		entry(PRICKLY_KEBBIT_PISCATORIS_HUNTER_AREA_1, DEADFALL_SITES.format(10)),
		entry(SABRE_TOOTHED_KEBBIT_RELLEKKA_HUNTER_AREA_1, DEADFALL_SITES.format(10)),
		entry(PYRE_FOX_AVIUM_SAVANNAH_1, DEADFALL_SITES.format(5)),

		entry(SPINED_LARUPIA_FELDIP_HUNTER_AREA_1, PITS.format(5)),
		entry(HORNED_GRAAHK_KARAMJA_HUNTER_AREA_1, PITS.format(5)),
		entry(SABRE_TOOTHED_KYAT_RELLEKKA_HUNTER_AREA_1, PITS.format(6)),
		entry(SUNLIGHT_ANTELOPE_AVIUM_SAVANNAH_1, PITS.format(5)),
		entry(MOONLIGHT_ANTELOPE_HUNTERS_GUILD_1, PITS.format(4)),
		entry(WYRMSCRAIG_GOAT_WYRMSCRAIG_1, GOAT_PITS.format(1)),
		entry(RAZOR_BACKED_KEBBIT_PISCATORIS_HUNTER_AREA_1, TRACK_STARTS.format(3)),
		entry(HERBIBOAR_MUSHROOM_FOREST_FOSSIL_ISLAND_1, STARTING_AREAS.format(5)),

		// OSRS Wiki location tables (December 2026). Some areas have just one marker.
		entry(TROPICAL_WAGTAIL_FELDIP_HUNTER_AREA_1, BIRDS.format(12)),
		entry(TROPICAL_WAGTAIL_THE_GREAT_CONCH_1, BIRDS.format(9)),
		entry(TROPICAL_WAGTAIL_TLATI_RAINFOREST_1, BIRDS.format(7)),
		entry(EMBERTAILED_JERBOA_WEST_OF_HUNTER_GUILD_1, JERBOAS.format(11)),
		entry(EMBERTAILED_JERBOA_NORTH_WEST_OF_THE_LOCUS_OASIS_1, JERBOAS.format(8)),
		entry(GREY_CHINCHOMPA_PISCATORIS_HUNTER_AREA_1, CHINCHOMPAS.format(22)),
		entry(GREY_CHINCHOMPA_KOUREND_WOODLAND, CHINCHOMPAS.format(4)),
		entry(GREY_CHINCHOMPA_ISLE_OF_SOULS, CHINCHOMPAS.format(5)),
		entry(RED_CHINCHOMPA_GWENITH_HUNTER_AREA_1, CHINCHOMPAS.format(9)),
		entry(RED_CHINCHOMPA_FELDIP_HUNTER_AREA_1, CHINCHOMPAS.format(11)),
		entry(RED_CHINCHOMPA_THE_GREAT_CONCH_1, CHINCHOMPAS.format(8)),
		entry(RED_CHINCHOMPA_2_GWENITH_HUNTER_AREA_1, CHINCHOMPAS.format(9)),
		entry(RED_CHINCHOMPA_2_FELDIP_HUNTER_AREA_1, CHINCHOMPAS.format(11)),
		entry(RED_CHINCHOMPA_2_TLATI_RAINFOREST_1, CHINCHOMPAS.format(6)),
		entry(RED_CHINCHOMPA_2_CHINCHOMPA_ISLAND_1, CHINCHOMPAS.format(5)),

		entry(SPOTTED_KEBBIT_PISCATORIS_FALCONRY_AREA_1, KEBBITS.format(7) + ", 3 in the south-east"),
		entry(DARK_KEBBIT_PISCATORIS_FALCONRY_AREA_1, KEBBITS.format(7) + ", closest pair on the west edge"),
		entry(DASHING_KEBBIT_PISCATORIS_FALCONRY_AREA_1, KEBBITS.format(3)),

		entry(SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_1, BUTTERFLIES.format(12) + ", 6 on the upper level"),
		entry(SAPPHIRE_GLACIALIS_FARMING_GUILD_1, BUTTERFLIES.format(2)),
		entry(SAPPHIRE_GLACIALIS_MONS_GRATIA_1, BUTTERFLIES.format(7)),
		entry(SNOWY_KNIGHT_WEISS_1, BUTTERFLIES.format(4)),
		entry(SNOWY_KNIGHT_RELLEKKA_HUNTER_AREA_UPPER_1, BUTTERFLIES.format(3)),
		entry(SNOWY_KNIGHT_RELLEKKA_HUNTER_AREA_1, BUTTERFLIES.format(6)),
		entry(SNOWY_KNIGHT_FARMING_GUILD_1, BUTTERFLIES.format(2)),
		entry(SNOWY_KNIGHT_MONS_GRATIA_1, BUTTERFLIES.format(6)),
		entry(SNOWY_KNIGHT_BRITTLE_ISLE_1, BUTTERFLIES.format(5)),
		entry(BLACK_WARLOCK_FELDIP_HUNTER_AREA_1, BUTTERFLIES.format(7)),
		entry(BLACK_WARLOCK_IN_AND_AROUND_THE_FARMING_GUILD_1, BUTTERFLIES.format(5)),
		entry(BLACK_WARLOCK_THE_GREAT_CONCH, BUTTERFLIES.format(25)),
		entry(BLACK_WARLOCK_TLATI_RAINFOREST_1, BUTTERFLIES.format(17)),
		entry(SUNLIGHT_MOTH_AVIUM_SAVANNAH_1, MOTHS.format(82)),
		entry(SUNLIGHT_MOTH_AVIUM_NEYPOTZLI_1, MOTHS.format(4)),
		entry(MOONLIGHT_MOTH_HUNTER_GUILD_1, MOTHS.format(8)),
		entry(MOONLIGHT_MOTH_NEYPOTZLI_1, MOTHS.format(62) + " across 3 areas")
	);

	static String format(RumourLocation location)
	{
		StringJoiner details = new StringJoiner(", ", " (", ")").setEmptyValue("");
		if (!location.getFairyRingCode().isEmpty())
		{
			details.add(location.getFairyRingCode());
		}
		String info = DETAILS.get(location);
		if (info != null)
		{
			details.add(info);
		}
		return location.getLocationName() + details;
	}
}
