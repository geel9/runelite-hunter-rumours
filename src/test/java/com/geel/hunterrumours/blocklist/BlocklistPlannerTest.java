package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import org.junit.Test;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BlocklistPlannerTest
{
    @Test
    public void laterConflictStaysVisibleWithoutSkippingGilman()
    {
        Map<Hunter, Rumour> observed = Map.of(Hunter.ADEPT_CERVUS, Rumour.SABRE_TOOTHED_KEBBIT);
        BlocklistPlan plan = new BlocklistPlanner().plan(BlocklistPreset.ADEPT_CERVUS.resolve(observed), observed);
        assertTrue(plan.getNextAction().startsWith("Check Gilman"));
        assertEquals(BlocklistPlan.Row.Status.CONFLICT, plan.getRows().get(2).getStatus());
    }

    @Test
    public void keepsLaterTargetsEvenWhenAnEarlierTargetCouldUseTheirHolder()
    {
        Map<Hunter, Rumour> observed = Map.of(Hunter.NOVICE_GILMAN, Rumour.GREY_CHINCHOMPA,
                Hunter.EXPERT_TECO, Rumour.SUNLIGHT_ANTELOPE, Hunter.MASTER_WOLF, Rumour.RED_CHINCHOMPA_2);
        CustomBlocklist list = BlocklistPreset.EXPERT_ACO_91.resolve(observed);

        assertEquals(Rumour.GREY_CHINCHOMPA, list.getBlocks().get(Hunter.NOVICE_GILMAN));
        assertEquals(Rumour.SUNLIGHT_ANTELOPE, list.getBlocks().get(Hunter.EXPERT_TECO));
        assertEquals(Rumour.RED_CHINCHOMPA, list.getBlocks().get(Hunter.MASTER_WOLF));

        BlocklistPlan.Row wolf = new BlocklistPlanner().plan(list, observed).getRows().stream()
                .filter(row -> row.getHunter() == Hunter.MASTER_WOLF).findFirst().orElseThrow();
        assertEquals(BlocklistPlan.Row.Status.COMPLETE, wolf.getStatus());
        assertEquals(wolf.getDesired(), wolf.getObserved());
    }

    @Test
    public void guidesFromGilmanUpThroughTheTiersForEveryPreset()
    {
        for (BlocklistPreset preset : BlocklistPreset.values())
        {
            for (Hunter active : preset.getActiveHunters())
            {
                Map<Hunter, Rumour> observed = new EnumMap<>(Hunter.class);
                observed.put(active, Rumour.DARK_KEBBIT);
                for (Hunter holder : Arrays.asList(Hunter.NOVICE_GILMAN, Hunter.ADEPT_CERVUS,
                        Hunter.ADEPT_ORNUS, Hunter.EXPERT_ACO, Hunter.EXPERT_TECO, Hunter.MASTER_WOLF))
                {
                    CustomBlocklist list = preset.resolve(active, observed);
                    if (list.getBlocks().containsKey(holder))
                    {
                        BlocklistPlan plan = new BlocklistPlanner().plan(list, observed);
                        assertFalse(plan.isComplete());
                        assertTrue(plan.getNextAction(), plan.getNextAction().startsWith("Check " + holder.getCommonName()));
                        observed.put(holder, list.getBlocks().get(holder));
                    }
                }
                assertTrue(new BlocklistPlanner().plan(preset.resolve(active, observed), observed).isComplete());
            }
        }
    }

    @Test
    public void checksTheActiveHunterAndFlagsATargetAlreadyHeldElsewhere()
    {
        CustomBlocklist list = BlocklistPreset.ADEPT_CERVUS.resolve(Map.of());
        Map<Hunter, Rumour> observed = new EnumMap<>(list.getBlocks());
        BlocklistPlanner planner = new BlocklistPlanner();
        assertFalse(planner.plan(list, observed).isComplete());

        observed.put(Hunter.ADEPT_CERVUS, Rumour.PYRE_FOX);
        assertFalse(planner.plan(list, observed).isComplete());
        assertTrue(planner.plan(list, observed).getNextAction().contains("Cervus"));

        observed.remove(Hunter.NOVICE_GILMAN);
        observed.put(Hunter.ADEPT_CERVUS, list.getBlocks().get(Hunter.NOVICE_GILMAN));
        assertTrue(planner.plan(list, observed).getNextAction().contains("Cervus"));
    }

    @Test
    public void preservesExistingPresetBlocksWhenResolving()
    {
        Map<Hunter, Rumour> observed = new EnumMap<>(Hunter.class);
        observed.put(Hunter.ADEPT_ORNUS, Rumour.PYRE_FOX);

        CustomBlocklist resolved = BlocklistPreset.ADEPT_CERVUS.resolve(observed);

        assertTrue(resolved.getBlocks().containsValue(Rumour.PYRE_FOX));
        assertTrue(resolved.getBlocks().containsValue(Rumour.SABRE_TOOTHED_KEBBIT));
        assertTrue(resolved.getBlocks().get(Hunter.ADEPT_ORNUS) == Rumour.PYRE_FOX);
    }

    @Test
    public void reportsACompletedList()
    {
        CustomBlocklist list = BlocklistPreset.ADEPT_CERVUS.resolve(new EnumMap<>(Hunter.class));
        Map<Hunter, Rumour> observed = new EnumMap<>(Hunter.class);
        observed.putAll(list.getBlocks());
        observed.put(Hunter.ADEPT_CERVUS, Rumour.DARK_KEBBIT);

        BlocklistPlan plan = new BlocklistPlanner().plan(list, observed);

        assertTrue(plan.isComplete());
        assertTrue(plan.getNextAction().contains("Cervus"));
    }

    @Test
    public void everyPresetHasAValidAssignment()
    {
        for (BlocklistPreset preset : BlocklistPreset.values())
        {
            for (Hunter activeHunter : preset.getActiveHunters())
            {
                CustomBlocklist list = preset.resolve(activeHunter, new EnumMap<>(Hunter.class));
                assertFalse(list.getBlocks().containsKey(activeHunter));
                assertEquals(preset.getTargets().size(), list.getBlocks().size());
                assertEquals(preset.getMinimumLevel(), list.minimumLevel());
            }
        }
    }
}
