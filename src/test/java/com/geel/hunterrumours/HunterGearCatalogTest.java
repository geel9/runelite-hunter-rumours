package com.geel.hunterrumours;

import com.geel.hunterrumours.HunterGearCatalog.Gear;
import com.geel.hunterrumours.enums.Rumour;
import net.runelite.api.Item;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.geel.hunterrumours.HunterRumoursConfig.BankHelperMode.*;
import static com.geel.hunterrumours.enums.Rumour.*;
import static net.runelite.api.gameval.ItemID.*;
import static org.junit.Assert.*;

public class HunterGearCatalogTest {
    private static final Item[] EMPTY = {};
    private final HunterGearCatalog catalog = new HunterGearCatalog(EMPTY, EMPTY, EMPTY, id -> id, false);

    @Test
    public void currentUsesTheActualMethodForEveryRumour() {
        assertTrue(catalog.resolve(NONE, CURRENT, 80).isEmpty());
        for (Rumour rumour : Rumour.values()) {
            if (rumour == NONE) {
                continue;
            }

            Map<String, List<Gear>> sections = catalog.resolve(rumour, CURRENT, 1);
            assertTrue(rumour.getName(), sections.containsKey("Recommended"));
            List<Integer> required = sections.getOrDefault("Required", List.of()).stream()
                    .map(g -> g.id).collect(Collectors.toList());
            switch (rumour.getTrap()) {
                case SNARE:
                    assertEquals(List.of(HUNTING_OJIBWAY_BIRD_SNARE), required);
                    break;
                case BOX_TRAP:
                    assertEquals(List.of(HUNTING_BOX_TRAP), required);
                    break;
                case NET_TRAP:
                    assertEquals(List.of(NET_TRAP), required);
                    break;
                case DEADFALL:
                    assertEquals(List.of(KNIFE, LOGS), required);
                    break;
                case PIT:
                    assertEquals(List.of(KNIFE, LOGS, HUNTING_TEASING_STICK), required);
                    break;
                case NOOSE:
                    assertEquals(List.of(NOOSE_WAND), required);
                    break;
                case NOOSE_HERBIBOAR:
                    assertTrue(required.isEmpty());
                    break;
                case GOAT_PIT:
                    assertEquals(List.of(CATTLEPROD), required);
                    break;
                case FALCONRY:
                    assertEquals(List.of(COINS), required);
                    assertEquals(500, sections.get("Required").get(0).quantity);
                    break;
                case BUTTERFLY:
                    boolean moth = rumour == SUNLIGHT_MOTH || rumour == MOONLIGHT_MOTH;
                    assertEquals(moth ? List.of() : List.of(HUNTING_BUTTERFLY_NET), required);
                    break;
                default:
                    fail("Missing equipment rule for " + rumour);
            }
        }
    }

    @Test
    public void usesRealTrapLimitsAndBarehandThresholds() {
        for (int level : new int[]{1, 19, 20, 39, 40, 59, 60, 79, 80, 99}) {
            int traps = level < 40 ? 2 : level < 60 ? 3 : level < 80 ? 4 : 5;
            for (Rumour rumour : List.of(TROPICAL_WAGTAIL, GREY_CHINCHOMPA, SWAMP_LIZARD)) {
                assertEquals(traps, catalog.resolve(rumour, CURRENT, level).get("Required").get(0).quantity);
            }
        }
        for (Rumour butterfly : List.of(SAPPHIRE_GLACIALIS, SNOWY_KNIGHT, BLACK_WARLOCK)) {
            int barehanded = butterfly.getTargetCreature().getHunterLevel() + 10;
            assertTrue(catalog.resolve(butterfly, CURRENT, barehanded - 1).containsKey("Required"));
            assertFalse(catalog.resolve(butterfly, CURRENT, barehanded).containsKey("Required"));
        }
    }

    @Test
    public void allCoversEveryMethodOnceAndOnlyOffersMaterialsForUnmadeTraps() {
        Item[] bank = {new Item(NET_TRAP, 2), new Item(NET, 10)};
        Item[] inventory = {new Item(NET_TRAP, 1)};
        HunterGearCatalog stored = new HunterGearCatalog(bank, inventory, EMPTY, id -> id, false);
        Map<String, List<Gear>> sections = stored.resolve(NONE, ALL, 80);
        List<Gear> recipe = sections.get("Make 2 traps");
        assertEquals(2, recipe.size());
        assertEquals(NET, recipe.get(0).id);
        assertEquals(ROPE, recipe.get(1).id);
        assertTrue(recipe.stream().allMatch(g -> g.quantity == 2));
        assertEquals(2, stored.resolve(TECU_SALAMANDER, CURRENT, 40).size());

        List<Integer> ids = sections.values().stream().flatMap(List::stream).map(g -> g.id).collect(Collectors.toList());
        assertEquals(ids.size(), ids.stream().distinct().count());
        assertTrue(ids.containsAll(List.of(HUNTING_OJIBWAY_BIRD_SNARE, HUNTING_BOX_TRAP, NET_TRAP,
                KNIFE, LOGS, HUNTING_TEASING_STICK, NOOSE_WAND, CATTLEPROD, COINS, HG_HUNTER_BOOTS,
                FAIRY_ENCHANTED_SECATEURS, RING_OF_PURSUIT, CHISEL)));
        assertFalse(ids.contains(FALCON_GLOVES));
    }

    @Test
    public void combinesCarriedAndBankedAlternativesButKeepsTheActualBankSlot() {
        Item[] bank = {new Item(KNIFE, 0), new Item(-1, 0), new Item(FLETCHING_KNIFE, 1),
                new Item(OAK_LOGS, 4), new Item(OAK_LOGS, 1), new Item(HG_HUNTER_SPEAR, 2)};
        int notedOak = 1522;
        Item[] inventory = {new Item(KNIFE, 1), new Item(notedOak, 3)};
        Item[] equipment = {new Item(HG_HUNTER_HOOD, 1), new Item(HG_HUNTER_TOP, 1),
                new Item(HG_HUNTER_LEGS, 1), new Item(HG_HUNTER_BOOTS, 1), new Item(SKILLCAPE_HUNTING, 1)};
        HunterGearCatalog stored = new HunterGearCatalog(bank, inventory, equipment,
                id -> id == notedOak ? OAK_LOGS : id, true);

        Map<String, List<Gear>> sections = stored.resolve(SUNLIGHT_ANTELOPE, CURRENT, 80);
        List<Gear> required = sections.get("Required");
        assertEquals(3, required.size());
        assertEquals(FLETCHING_KNIFE, required.get(0).id);
        assertEquals(2, required.get(0).slot);
        assertEquals(2, required.get(0).owned);
        assertEquals(OAK_LOGS, required.get(1).id);
        assertEquals(3, required.get(1).slot);
        assertEquals(5, required.get(1).owned);
        assertEquals(HG_HUNTER_SPEAR, required.get(2).id);
        List<Gear> worn = sections.get("Recommended").stream().filter(g -> g.owned > 0).collect(Collectors.toList());
        assertEquals(5, worn.size());
        assertTrue(worn.stream().allMatch(g -> g.slot == -1));
        assertTrue(worn.stream().anyMatch(g -> g.id == SKILLCAPE_HUNTING));
    }

    @Test
    public void notesAndAnUnusableSpearDoNotSatisfyRequirements() {
        Item[] bank = {new Item(HG_HUNTER_SPEAR, 1)};
        Item[] inventory = {new Item(CERT_HUNTING_BOX_TRAP, 5)};
        HunterGearCatalog stored = new HunterGearCatalog(bank, inventory, EMPTY, id -> HUNTING_BOX_TRAP, false);
        assertEquals(0, stored.resolve(GREY_CHINCHOMPA, CURRENT, 80).get("Required").get(0).owned);
        Gear lure = stored.resolve(SPINED_LARUPIA, CURRENT, 80).get("Required").get(2);
        assertEquals(HUNTING_TEASING_STICK, lure.id);
        assertEquals(0, lure.owned);
        assertEquals(-1, lure.slot);
    }
}
