package com.geel.hunterrumours;

import com.geel.hunterrumours.HunterRumoursConfig.BankHelperMode;
import com.geel.hunterrumours.enums.Rumour;
import com.geel.hunterrumours.enums.Trap;
import lombok.AllArgsConstructor;
import net.runelite.api.Item;

import java.util.*;
import java.util.function.IntUnaryOperator;

import static net.runelite.api.gameval.ItemID.*;

final class HunterGearCatalog {
    @AllArgsConstructor
    static class Gear {
        final String name;
        final int id;
        final int slot;
        final int quantity;
        final long owned;
    }

    private final Map<Integer, Integer> slots = new HashMap<>();
    private final Map<Integer, Long> counts = new HashMap<>();

    private final boolean canEquipSpear;

    HunterGearCatalog(Item[] bank, Item[] inventory, Item[] equipment, IntUnaryOperator canonicalize,
                      boolean canEquipSpear) {
        this.canEquipSpear = canEquipSpear;
        // Keep exact bank IDs and indexes. Placeholders have zero quantity and are never withdrawal targets.
        for (int i = 0; i < bank.length; i++) {
            Item item = bank[i];
            if (item.getId() > 0 && item.getQuantity() > 0) {
                slots.putIfAbsent(item.getId(), i);
                counts.merge(item.getId(), (long) item.getQuantity(), Long::sum);
            }
        }
        // Normalize worn variants only. Inventory notes cannot be used as hunting gear.
        countCarried(inventory, IntUnaryOperator.identity());
        countCarried(equipment, canonicalize);
    }

    private void countCarried(Item[] carried, IntUnaryOperator normalize) {
        for (Item item : carried) {
            if (item.getId() > 0 && item.getQuantity() > 0) {
                counts.merge(normalize.applyAsInt(item.getId()), (long) item.getQuantity(), Long::sum);
            }
        }
    }

    private Gear gear(String name, int quantity, int... alternatives) {
        int display = alternatives[0];
        long owned = 0;
        for (int id : alternatives) {
            long count = counts.getOrDefault(id, 0L);
            if (count > 0 && (owned == 0 || (!slots.containsKey(display) && slots.containsKey(id)))) {
                display = id;
            }
            owned += count;
        }
        return new Gear(name, display, slots.getOrDefault(display, -1), quantity, owned);
    }

    Map<String, List<Gear>> resolve(Rumour current, BankHelperMode mode, int level) {
        Map<String, List<Gear>> sections = new LinkedHashMap<>();
        boolean all = mode == BankHelperMode.ALL;
        Set<Trap> methods = EnumSet.noneOf(Trap.class);
        boolean needsNet = false;
        for (Rumour r : all ? Rumour.allValues() : new Rumour[]{current}) {
            if (r == Rumour.NONE) {
                continue;
            }
            methods.add(r.getTrap());
            if (r.getTrap() == Trap.BUTTERFLY && r != Rumour.SUNLIGHT_MOTH && r != Rumour.MOONLIGHT_MOTH
                    && level < r.getTargetCreature().getHunterLevel() + 10) {
                needsNet = true;
            }
        }
        if (methods.isEmpty()) {
            return sections;
        }

        List<Gear> recommended = new ArrayList<>(List.of(
                gear("Guild hunter headwear", 1, HG_HUNTER_HOOD),
                gear("Guild hunter top", 1, HG_HUNTER_TOP),
                gear("Guild hunter legs", 1, HG_HUNTER_LEGS),
                gear("Guild hunter boots", 1, HG_HUNTER_BOOTS),
                gear("Quetzal whistle, Hunter cape or Max cape", 1, HG_QUETZALWHISTLE_BASIC,
                        HG_QUETZALWHISTLE_ENHANCED, HG_QUETZALWHISTLE_PERFECTED, HG_QUETZALWHISTLE_PERFECTED_INFINITE,
                        SKILLCAPE_HUNTING, SKILLCAPE_HUNTING_TRIMMED, SKILLCAPE_MAX, SKILLCAPE_MAX_WORN),
                gear("Huntsman's kit", 1, HUNTSMANS_KIT),
                gear("Meat pouch", 1, HG_MEATPOUCH_SMALL, HG_MEATPOUCH_SMALL_OPEN,
                        HG_MEATPOUCH_LARGE, HG_MEATPOUCH_LARGE_OPEN),
                gear("Fur pouch", 1, HG_FURPOUCH_SMALL, HG_FURPOUCH_SMALL_OPEN, HG_FURPOUCH_MED,
                        HG_FURPOUCH_MED_OPEN, HG_FURPOUCH_LARGE, HG_FURPOUCH_LARGE_OPEN),
                gear("Bonecrusher or bonecrusher necklace", 1, BONECRUSHER, BONECRUSHER_NECKLACE),
                gear("Ring of endurance", 1, RING_OF_ENDURANCE)));

        int traps = Math.max(2, Math.min(5, 1 + level / 20));
        for (Trap method : methods) {
            String title = all ? method.getName() : "Required";
            switch (method) {
                case SNARE:
                    sections.put(title, List.of(gear("Bird snare", traps, HUNTING_OJIBWAY_BIRD_SNARE)));
                    break;
                case BOX_TRAP:
                    sections.put(title, List.of(gear("Box trap", traps, HUNTING_BOX_TRAP)));
                    break;
                case NET_TRAP:
                    Gear net = gear("Net trap", traps, NET_TRAP);
                    sections.put(title, List.of(net));
                    if (net.owned < traps) {
                        int missing = traps - (int) net.owned;
                        sections.put("Make " + missing + (missing == 1 ? " trap" : " traps"),
                                List.of(gear("Small fishing net", missing, NET), gear("Rope", missing, ROPE)));
                    }
                    break;
                case DEADFALL:
                case PIT:
                    Gear lure = canEquipSpear
                            ? gear("Teasing stick or equipped hunter's spear", 1, HUNTING_TEASING_STICK, HG_HUNTER_SPEAR)
                            : gear("Teasing stick", 1, HUNTING_TEASING_STICK);
                    if (method == Trap.PIT && all) {
                        sections.put(title, List.of(lure));
                        break;
                    }
                    List<Gear> tools = new ArrayList<>();
                    tools.add(gear("Knife or fletching knife", 1, KNIFE, FLETCHING_KNIFE));
                    tools.add(gear("Logs for the trap", 1, LOGS, OAK_LOGS, WILLOW_LOGS, MAPLE_LOGS,
                            TEAK_LOGS, MAHOGANY_LOGS, YEW_LOGS, MAGIC_LOGS));
                    if (method == Trap.PIT) {
                        tools.add(lure);
                    }
                    sections.put(all ? "Deadfall & pit" : title, tools);
                    recommended.add(gear("Axe for extra logs", 1, BRONZE_AXE, IRON_AXE, STEEL_AXE, BLACK_AXE,
                            MITHRIL_AXE, ADAMANT_AXE, RUNE_AXE, DRAGON_AXE, INFERNAL_AXE, CRYSTAL_AXE,
                            BRONZE_AXE_2H, IRON_AXE_2H, STEEL_AXE_2H, BLACK_AXE_2H, MITHRIL_AXE_2H,
                            ADAMANT_AXE_2H, RUNE_AXE_2H, DRAGON_AXE_2H, CRYSTAL_AXE_2H));
                    recommended.add(gear("Log basket", 1, LOG_BASKET_CLOSED, LOG_BASKET_OPEN,
                            FORESTRY_BASKET_CLOSED, FORESTRY_BASKET_OPEN));
                    break;
                case GOAT_PIT:
                    sections.put(title, List.of(gear("Cattleprod (prod and spikes available at the pit)", 1, CATTLEPROD)));
                    break;
                case FALCONRY:
                    sections.put(title, List.of(gear("Coins unless you have permanent access", 500, COINS)));
                    break;
                case BUTTERFLY:
                    if (needsNet) {
                        sections.put(title, List.of(gear("Butterfly net or magic butterfly net", 1,
                                HUNTING_BUTTERFLY_NET, II_MAGIC_BUTTERFLY_NET)));
                    }
                    recommended.add(gear("Butterfly jar", 1, BUTTERFLY_JAR));
                    break;
                case NOOSE:
                    sections.put(title, List.of(gear("Noose wand", 1, NOOSE_WAND)));
                    recommended.add(gear("Ring of pursuit", 1, RING_OF_PURSUIT));
                    break;
                case NOOSE_HERBIBOAR:
                    recommended.add(gear("Magic secateurs", 1, FAIRY_ENCHANTED_SECATEURS));
                    recommended.add(gear("Herb sack", 1, SLAYER_HERB_SACK, SLAYER_HERB_SACK_OPEN,
                            SLAYER_HERB_SACK_SILK, SLAYER_HERB_SACK_SILK_OPEN));
                    break;
            }
        }
        if (all || current == Rumour.SUNLIGHT_ANTELOPE || current == Rumour.MOONLIGHT_ANTELOPE
                || current == Rumour.RAZOR_BACKED_KEBBIT || current == Rumour.PRICKLY_KEBBIT) {
            recommended.add(gear("Chisel", 1, CHISEL));
        }
        sections.put("Recommended", recommended);
        return sections;
    }
}
