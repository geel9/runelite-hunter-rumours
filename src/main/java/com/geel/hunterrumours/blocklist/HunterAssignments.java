package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** Block holders are visited from novice to master, independent of NPC or enum order. */
public final class HunterAssignments
{
    static final Comparator<Hunter> SETUP_ORDER = Comparator.comparing(Hunter::getTier)
            .thenComparing(Hunter::getCommonName);

    private HunterAssignments()
    {
    }

    public static boolean canAssign(Hunter hunter, Rumour rumour)
    {
        return hunter != null && rumour != null && rumour.getHunters().contains(hunter);
    }

    public static List<Hunter> getBlockHolders(Hunter activeHunter)
    {
        if (activeHunter == null || activeHunter == Hunter.NONE)
        {
            return Collections.emptyList();
        }
        return Arrays.stream(Hunter.allValues())
                .filter(hunter -> hunter != activeHunter && hunter.getTier().compareTo(activeHunter.getTier()) <= 0)
                .sorted(SETUP_ORDER)
                .collect(Collectors.toList());
    }

    public static List<Rumour> getValidBlocks(Hunter activeHunter, Hunter blockHolder)
    {
        return Arrays.stream(Rumour.values())
                .filter(rumour -> rumour == canonical(rumour))
                .filter(rumour -> canAssign(activeHunter, rumour) && canAssign(blockHolder, rumour))
                .sorted(Comparator.comparing(Rumour::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    public static Rumour canonical(Rumour rumour)
    {
        return rumour == Rumour.RED_CHINCHOMPA_2 ? Rumour.RED_CHINCHOMPA : rumour;
    }
}
