package com.geel.hunterrumours.enums;

import lombok.Getter;
import net.runelite.api.gameval.ItemID;

import java.util.Arrays;
import java.util.Set;

import static com.geel.hunterrumours.enums.Hunter.*;

public enum Rumour
{
	// Assignment pools from https://oldschool.runescape.wiki/w/Special:PermanentLink/15440953#List_of_rumours
	NONE(Creature.BARB_TAILED_KEBBIT, "Unknown", ItemID.COINS),

	TROPICAL_WAGTAIL(Creature.TROPICAL_WAGTAIL, "Tropical Wagtail", ItemID.HG_TAILFEATHER, NOVICE_GILMAN),
	WILD_KEBBIT(Creature.WILD_KEBBIT, "Wild Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN),
	SAPPHIRE_GLACIALIS(Creature.SAPPHIRE_GLACIALIS, "Sapphire Glacialis", ItemID.HG_BUTTERFLYWING_BLUE, NOVICE_GILMAN),

	SWAMP_LIZARD(Creature.SWAMP_LIZARD, "Swamp Lizard", ItemID.HG_LIZARDCLAW, NOVICE_GILMAN, ADEPT_CERVUS),
	SPINED_LARUPIA(Creature.SPINED_LARUPIA, "Spined Larupia", ItemID.HG_LARUPIA_EAR, NOVICE_GILMAN, ADEPT_ORNUS),
	BARB_TAILED_KEBBIT(Creature.BARB_TAILED_KEBBIT, "Barb-tailed Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN),
	SNOWY_KNIGHT(Creature.SNOWY_KNIGHT, "Snowy Knight", ItemID.HG_BUTTERFLYWING_WHITE, NOVICE_GILMAN, ADEPT_ORNUS),
	PRICKLY_KEBBIT(Creature.PRICKLY_KEBBIT, "Prickly Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN),
	EMBERTAILED_JERBOA(Creature.EMBERTAILED_JERBOA, "Embertailed Jerboa", ItemID.HG_JERBOATAIL_LARGE, NOVICE_GILMAN, ADEPT_ORNUS),
	HORNED_GRAAHK(Creature.HORNED_GRAAHK, "Horned Graahk", ItemID.HG_GRAAHK_HORN, NOVICE_GILMAN, ADEPT_CERVUS),
	SPOTTED_KEBBIT(Creature.SPOTTED_KEBBIT, "Spotted Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN, ADEPT_CERVUS, ADEPT_ORNUS),
	BLACK_WARLOCK(Creature.BLACK_WARLOCK, "Black Warlock", ItemID.HG_BUTTERFLYWING_BLACK, NOVICE_GILMAN, ADEPT_CERVUS),

	ORANGE_SALAMANDER(Creature.ORANGE_SALAMANDER, "Orange Salamander", ItemID.HG_LIZARDCLAW_ORANGE, NOVICE_GILMAN, ADEPT_CERVUS, ADEPT_ORNUS, EXPERT_ACO),
	RAZOR_BACKED_KEBBIT(Creature.RAZOR_BACKED_KEBBIT, "Razor-backed Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN, ADEPT_CERVUS),
	SABRE_TOOTHED_KEBBIT(Creature.SABRE_TOOTHED_KEBBIT, "Sabre-toothed Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN, ADEPT_CERVUS, ADEPT_ORNUS, EXPERT_ACO, EXPERT_TECO),
	GREY_CHINCHOMPA(Creature.GREY_CHINCHOMPA, "Grey Chinchompa", ItemID.HG_CHINCHOMPATUFT, NOVICE_GILMAN, ADEPT_CERVUS, EXPERT_ACO, EXPERT_TECO),
	SABRE_TOOTHED_KYATT(Creature.SABRE_TOOTHED_KYATT, "Sabre-toothed Kyatt", ItemID.HG_KYATTTOOTH, NOVICE_GILMAN, ADEPT_ORNUS, EXPERT_ACO, EXPERT_TECO),
	DARK_KEBBIT(Creature.DARK_KEBBIT, "Dark Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN, ADEPT_CERVUS, EXPERT_ACO, EXPERT_TECO),
	PYRE_FOX(Creature.PYRE_FOX, "Pyre Fox", ItemID.HG_FOXFLUFF, NOVICE_GILMAN, ADEPT_CERVUS, ADEPT_ORNUS),
	RED_SALAMANDER(Creature.RED_SALAMANDER, "Red Salamander", ItemID.HG_LIZARDCLAW_RED, NOVICE_GILMAN, ADEPT_ORNUS, EXPERT_ACO, EXPERT_TECO, MASTER_WOLF),
	WYRMSCRAIG_GOAT(Creature.WYRMSCRAIG_GOAT, "Wyrmscraig Goat", ItemID.HG_GOAT_PIT_HOOF, NOVICE_GILMAN, ADEPT_CERVUS, EXPERT_TECO),
	RED_CHINCHOMPA(Creature.RED_CHINCHOMPA, "Carnivorous Chinchompa", ItemID.HG_CHINCHOMPATUFT_RED, NOVICE_GILMAN, ADEPT_CERVUS, ADEPT_ORNUS, EXPERT_ACO, EXPERT_TECO, MASTER_WOLF),
	RED_CHINCHOMPA_2(RED_CHINCHOMPA, "Red Chinchompa"),
	SUNLIGHT_MOTH(Creature.SUNLIGHT_MOTH, "Sunlight Moth", ItemID.HG_MOTHWING_SUN, NOVICE_GILMAN, ADEPT_CERVUS, EXPERT_TECO),
	DASHING_KEBBIT(Creature.DASHING_KEBBIT, "Dashing Kebbit", ItemID.HG_KEBBITTUFT, NOVICE_GILMAN, EXPERT_ACO, EXPERT_TECO, MASTER_WOLF),
	SUNLIGHT_ANTELOPE(Creature.SUNLIGHT_ANTELOPE, "Sunlight Antelope", ItemID.HG_ANTELOPEHOOF_SUN, NOVICE_GILMAN, EXPERT_ACO, EXPERT_TECO, MASTER_WOLF),
	MOONLIGHT_MOTH(Creature.MOONLIGHT_MOTH, "Moonlight Moth", ItemID.HG_MOTHWING_MOON, NOVICE_GILMAN, EXPERT_ACO, MASTER_WOLF),
	TECU_SALAMANDER(Creature.TECU_SALAMANDER, "Tecu Salamander", ItemID.HG_LIZARDCLAW_MOUNTAIN, NOVICE_GILMAN, EXPERT_ACO, MASTER_WOLF),
	HERBIBOAR(Creature.HERBIBOAR, "Herbiboar", ItemID.HG_HERBYTUFT, NOVICE_GILMAN, EXPERT_TECO, MASTER_WOLF),
	MOONLIGHT_ANTELOPE(Creature.MOONLIGHT_ANTELOPE, "Moonlight Antelope", ItemID.HG_ANTELOPEHOOF_MOON, NOVICE_GILMAN, MASTER_WOLF);

	@Getter
    private final Creature TargetCreature;

	@Getter
	private final String Name;

	@Getter
	private final int RumourItemID;

	@Getter
	private final Set<Hunter> hunters;

	Rumour(Creature creature, String name, int itemId, Hunter... hunters)
	{
		this.TargetCreature = creature;
		this.Name = name;
		this.RumourItemID = itemId;
		this.hunters = Set.of(hunters);
	}

	Rumour(Rumour original, String alias)
	{
		this.TargetCreature = original.TargetCreature;
		this.Name = alias;
		this.RumourItemID = original.RumourItemID;
		this.hunters = original.hunters;
	}

	public static Rumour[] allValues()
	{
		return Arrays.stream(Rumour.values()).filter(rumour -> rumour.getTargetCreature().getHunterLevel() != 0).toArray(Rumour[]::new);
	}

	public Trap getTrap() {
	    return getTargetCreature().getTrap();
    }

	public String getFullName()
	{
		// Don't show the trap if it's NONE
		if (this == NONE)
		{
			return this.getName();
		}

		return this.getName() + " (" + this.getTargetCreature().getTrap().getName() + ")";
	}
}
