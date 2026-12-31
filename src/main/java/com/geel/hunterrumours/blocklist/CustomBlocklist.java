package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

/** A named desired blocklist. This never represents observed in-game state. */
@Getter
public final class CustomBlocklist
{
    public static final int CURRENT_VERSION = 1;
    public static final int MAX_NAME_LENGTH = 60;

    private final int version;
    private final String id;
    private final String name;
    private final Hunter activeHunter;
    private final Map<Hunter, Rumour> blocks;

    public CustomBlocklist(String id, String name, Hunter activeHunter, Map<Hunter, Rumour> blocks)
    {
        this(CURRENT_VERSION, id, name, activeHunter, blocks);
    }

    public CustomBlocklist(int version, String id, String name, Hunter activeHunter, Map<Hunter, Rumour> blocks)
    {
        this(version, id, name, activeHunter, blocks, HunterAssignments.getBlockHolders(activeHunter));
    }

    // Level 91 presets can use Wolf in addition to the usual same- or lower-tier slots.
    CustomBlocklist(int version, String id, String name, Hunter activeHunter, Map<Hunter, Rumour> blocks,
                    List<Hunter> holders)
    {
        this.version = version;
        this.id = normalizeId(id);
        this.name = normalizeName(name);
        if (version != CURRENT_VERSION)
        {
            throw new IllegalArgumentException("Unsupported blocklist version: " + version);
        }
        if (activeHunter == null || activeHunter == Hunter.NONE)
        {
            throw new IllegalArgumentException("Active hunter cannot be unknown");
        }
        this.activeHunter = activeHunter;
        this.blocks = validateBlocks(activeHunter, blocks, holders);
    }

    public static CustomBlocklist create(String name, Hunter activeHunter, Map<Hunter, Rumour> blocks)
    {
        return new CustomBlocklist(UUID.randomUUID().toString(), name, activeHunter, blocks);
    }

    public CustomBlocklist edited(String newName, Map<Hunter, Rumour> newBlocks)
    {
        return new CustomBlocklist(version, id, newName, activeHunter, newBlocks);
    }

    public CustomBlocklist copy(String newName)
    {
        return create(newName, activeHunter, blocks);
    }

    public Map<Hunter, Rumour> getBlocks()
    {
        return Collections.unmodifiableMap(blocks);
    }

    private boolean usesWolf()
    {
        return activeHunter == Hunter.MASTER_WOLF || blocks.containsKey(Hunter.MASTER_WOLF);
    }

    public int minimumLevel()
    {
        if (usesWolf())
        {
            return 91;
        }
        int level;
        switch (activeHunter.getTier())
        {
            case EXPERT: level = 72; break;
            case ADEPT: level = 57; break;
            default: level = 46;
        }
        for (Rumour target : blocks.values())
        {
            // Moths only become assignments at their barehanded catching level.
            int required = target == Rumour.SUNLIGHT_MOTH ? 75 : target == Rumour.MOONLIGHT_MOTH ? 85
                    : target.getTargetCreature().getHunterLevel();
            level = Math.max(level, required);
        }
        return level;
    }

    public String requirements()
    {
        List<String> needed = new ArrayList<>();
        if (usesWolf())
        {
            needed.add("At First Light for Wolf");
        }
        if (blocks.containsValue(Rumour.GREY_CHINCHOMPA) || blocks.containsValue(Rumour.RED_CHINCHOMPA)
                || blocks.containsValue(Rumour.EMBERTAILED_JERBOA))
        {
            needed.add("Eagles' Peak");
        }
        if (blocks.containsValue(Rumour.HERBIBOAR))
        {
            needed.add("Bone Voyage and 31 Herblore");
        }
        if (blocks.containsValue(Rumour.WYRMSCRAIG_GOAT))
        {
            needed.add("Sheep Herder and 62 Sailing");
        }
        if (blocks.containsValue(Rumour.SWAMP_LIZARD))
        {
            needed.add("Priest in Peril");
        }
        return needed.isEmpty() ? "" : "Requires " + String.join(", ", needed) + ".";
    }

    @Override
    public String toString()
    {
        return name;
    }

    private static String normalizeId(String id)
    {
        if (id == null || id.trim().isEmpty())
        {
            throw new IllegalArgumentException("Blocklist id is required");
        }
        return id.trim();
    }

    private static String normalizeName(String name)
    {
        String normalized = name == null ? "" : name.trim();
        if (normalized.isEmpty())
        {
            throw new IllegalArgumentException("Blocklist name is required");
        }
        if (normalized.chars().anyMatch(Character::isISOControl) || normalized.regionMatches(true, 0, "<html>", 0, 6))
        {
            throw new IllegalArgumentException("Use a single line of plain text for the name");
        }
        if (normalized.length() > MAX_NAME_LENGTH)
        {
            throw new IllegalArgumentException("Blocklist names cannot exceed " + MAX_NAME_LENGTH + " characters");
        }
        return normalized;
    }

    private static Map<Hunter, Rumour> validateBlocks(Hunter activeHunter, Map<Hunter, Rumour> requested,
                                                      List<Hunter> holders)
    {
        Map<Hunter, Rumour> result = new TreeMap<>(HunterAssignments.SETUP_ORDER);
        Set<Rumour> used = EnumSet.noneOf(Rumour.class);
        if (requested == null)
        {
            return result;
        }

        for (Map.Entry<Hunter, Rumour> entry : requested.entrySet())
        {
            Hunter holder = entry.getKey();
            Rumour rumour = HunterAssignments.canonical(entry.getValue());
            if (holder == null || rumour == null || rumour == Rumour.NONE)
            {
                throw new IllegalArgumentException("A block must specify a hunter and a rumour");
            }
            if (!holders.contains(holder))
            {
                throw new IllegalArgumentException(holder.getCommonName() + " cannot hold a block for " + activeHunter.getCommonName());
            }
            if (!HunterAssignments.canAssign(activeHunter, rumour) || !HunterAssignments.canAssign(holder, rumour))
            {
                throw new IllegalArgumentException(rumour.getName() + " is not shared by "
                        + activeHunter.getCommonName() + " and " + holder.getCommonName());
            }
            if (!used.add(rumour))
            {
                throw new IllegalArgumentException(rumour.getName() + " is selected more than once");
            }
            result.put(holder, rumour);
        }
        return result;
    }
}
