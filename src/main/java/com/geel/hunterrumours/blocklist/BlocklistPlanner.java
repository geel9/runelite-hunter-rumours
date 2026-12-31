package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BlocklistPlanner
{
    public BlocklistPlan plan(CustomBlocklist list, Map<Hunter, Rumour> observed)
    {
        List<BlocklistPlan.Row> rows = new ArrayList<>();
        Hunter active = list.getActiveHunter();
        Rumour activeObserved = value(observed, active);
        rows.add(new BlocklistPlan.Row(active, Rumour.NONE, activeObserved, BlocklistPlan.Row.Status.ACTIVE));

        BlocklistPlan.Row next = null;
        String conflict = null;
        for (Map.Entry<Hunter, Rumour> entry : list.getBlocks().entrySet())
        {
            Hunter holder = entry.getKey();
            Rumour desired = entry.getValue();
            Rumour actual = value(observed, holder);
            BlocklistPlan.Row.Status status;
            Hunter other = otherHolder(observed, holder, desired);
            if (other != Hunter.NONE)
            {
                status = BlocklistPlan.Row.Status.CONFLICT;
                if (conflict == null)
                {
                    conflict = actual == desired
                            ? "Check " + other.getCommonName() + " and " + holder.getCommonName()
                                + ". Both show " + desired.getName() + "."
                            : "Check " + other.getCommonName() + ". Finish " + desired.getName()
                                + " there before trying to get it from " + holder.getCommonName() + ".";
                }
            }
            else if (actual == Rumour.NONE)
            {
                status = BlocklistPlan.Row.Status.UNKNOWN;
            }
            else if (actual == desired)
            {
                status = BlocklistPlan.Row.Status.COMPLETE;
            }
            else
            {
                status = BlocklistPlan.Row.Status.NEEDS_REROLL;
            }
            BlocklistPlan.Row row = new BlocklistPlan.Row(holder, desired, actual, status);
            rows.add(row);
            if (next == null && status != BlocklistPlan.Row.Status.COMPLETE)
            {
                next = row;
            }
        }

        if (conflict != null)
        {
            return new BlocklistPlan(rows, false, conflict);
        }

        if (next == null)
        {
            if (activeObserved == Rumour.NONE)
            {
                return new BlocklistPlan(rows, false, "Check " + active.getCommonName() + "'s current rumour.");
            }
            return new BlocklistPlan(rows, true, "Tracked rumours match. Verify any individual resets before using "
                    + active.getCommonName() + ".");
        }
        if (next.getStatus() == BlocklistPlan.Row.Status.UNKNOWN)
        {
            return new BlocklistPlan(rows, false, "Check " + next.getHunter().getCommonName()
                    + "'s current rumour. Aim for " + next.getDesired().getName() + ".");
        }
        return new BlocklistPlan(rows, false, "Complete rumours for " + next.getHunter().getCommonName()
                + " until they assign " + next.getDesired().getName() + ".");
    }

    // A target held by another hunter cannot be assigned again until released.
    private static Hunter otherHolder(Map<Hunter, Rumour> observed, Hunter holder, Rumour target)
    {
        for (Hunter other : Hunter.allValues())
        {
            if (other != holder && value(observed, other) == target)
            {
                return other;
            }
        }
        return Hunter.NONE;
    }

    private static Rumour value(Map<Hunter, Rumour> observed, Hunter hunter)
    {
        Rumour value = observed == null ? null : observed.get(hunter);
        return value == null ? Rumour.NONE : HunterAssignments.canonical(value);
    }
}
