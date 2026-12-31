package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// Experience presets from https://oldschool.runescape.wiki/w/Special:PermanentLink/15326217#Recommended_block_lists
public enum BlocklistPreset
{
    ADEPT_CERVUS("Adept 57-72", 57, List.of(Hunter.ADEPT_CERVUS),
            Rumour.PYRE_FOX, Rumour.SABRE_TOOTHED_KEBBIT),
    EXPERT_72("Expert 72-90", 72, List.of(Hunter.EXPERT_ACO, Hunter.EXPERT_TECO),
            Rumour.SABRE_TOOTHED_KEBBIT, Rumour.GREY_CHINCHOMPA,
            Rumour.SABRE_TOOTHED_KYATT, Rumour.SUNLIGHT_ANTELOPE),
    EXPERT_ACO_91("Expert Aco 91+", 91, List.of(Hunter.EXPERT_ACO),
            Rumour.SABRE_TOOTHED_KEBBIT, Rumour.GREY_CHINCHOMPA,
            Rumour.SABRE_TOOTHED_KYATT, Rumour.RED_CHINCHOMPA, Rumour.SUNLIGHT_ANTELOPE),
    EXPERT_TECO_91("Expert Teco 91+", 91, List.of(Hunter.EXPERT_TECO),
            Rumour.SABRE_TOOTHED_KEBBIT, Rumour.GREY_CHINCHOMPA,
            Rumour.SABRE_TOOTHED_KYATT, Rumour.RED_CHINCHOMPA, Rumour.SUNLIGHT_ANTELOPE);

    @Getter
    private final String displayName;
    @Getter
    private final int minimumLevel;
    @Getter
    private final List<Hunter> activeHunters;
    @Getter
    private final List<Rumour> targets;
    private final Map<Hunter, List<CustomBlocklist>> layouts = new EnumMap<>(Hunter.class);

    BlocklistPreset(String displayName, int minimumLevel, List<Hunter> activeHunters, Rumour... targets)
    {
        this.displayName = displayName;
        this.minimumLevel = minimumLevel;
        this.activeHunters = activeHunters;
        this.targets = List.of(targets);
        for (Hunter active : activeHunters)
        {
            List<Hunter> holders = HunterAssignments.getBlockHolders(active);
            if (minimumLevel == 91)
            {
                holders.add(Hunter.MASTER_WOLF);
            }
            layouts.put(active, new ArrayList<>());
            buildLayouts(active, holders, new EnumMap<>(Hunter.class));
        }
    }

    // At most five slots. Enumerate once so a greedy choice can't displace a later, valid block.
    private void buildLayouts(Hunter active, List<Hunter> holders, Map<Hunter, Rumour> blocks)
    {
        if (blocks.size() == holders.size())
        {
            layouts.get(active).add(new CustomBlocklist(CustomBlocklist.CURRENT_VERSION,
                    "preset-" + name(), displayName, active, blocks, holders));
            return;
        }
        Hunter holder = holders.get(blocks.size());
        for (Rumour target : targets)
        {
            if (!blocks.containsValue(target) && HunterAssignments.canAssign(holder, target))
            {
                blocks.put(holder, target);
                buildLayouts(active, holders, blocks);
                blocks.remove(holder);
            }
        }
    }

    public CustomBlocklist resolve(Map<Hunter, Rumour> observed)
    {
        return resolve(activeHunters.get(0), observed);
    }

    public CustomBlocklist resolve(Hunter activeHunter, Map<Hunter, Rumour> observed)
    {
        if (!layouts.containsKey(activeHunter))
        {
            throw new IllegalArgumentException("Invalid active hunter for " + displayName);
        }
        return layouts.get(activeHunter).stream()
                .max(Comparator.comparingLong(list -> list.getBlocks().entrySet().stream()
                        .filter(entry -> HunterAssignments.canonical(observed.get(entry.getKey())) == entry.getValue())
                        .count()))
                .orElseThrow(() -> new IllegalStateException("No valid assignment for " + displayName));
    }

    @Override
    public String toString()
    {
        return displayName;
    }
}
