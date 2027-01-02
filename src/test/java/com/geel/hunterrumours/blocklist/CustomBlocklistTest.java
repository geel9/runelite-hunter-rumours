package com.geel.hunterrumours.blocklist;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import org.junit.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class CustomBlocklistTest
{
    @Test
    public void customPlansAccountForMothAndWolfRequirements()
    {
        CustomBlocklist moth = CustomBlocklist.create("Moth", Hunter.ADEPT_CERVUS,
                Map.of(Hunter.NOVICE_GILMAN, Rumour.SUNLIGHT_MOTH));
        assertEquals(75, moth.minimumLevel());
        CustomBlocklist wolf = CustomBlocklist.create("Wolf", Hunter.MASTER_WOLF,
                Map.of(Hunter.EXPERT_TECO, Rumour.HERBIBOAR));
        assertEquals(91, wolf.minimumLevel());
        assertTrue(wolf.requirements().contains("At First Light"));
        assertTrue(wolf.requirements().contains("Bone Voyage"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateRedChinchompaAliases()
    {
        CustomBlocklist.create("No duplicates", Hunter.MASTER_WOLF,
                Map.of(Hunter.NOVICE_GILMAN, Rumour.RED_CHINCHOMPA, Hunter.ADEPT_CERVUS, Rumour.RED_CHINCHOMPA_2));
    }

    @Test
    public void createsAndEditsAValidCervusList()
    {
        Map<Hunter, Rumour> blocks = new EnumMap<>(Hunter.class);
        blocks.put(Hunter.NOVICE_GILMAN, Rumour.PYRE_FOX);
        blocks.put(Hunter.ADEPT_ORNUS, Rumour.SABRE_TOOTHED_KEBBIT);

        CustomBlocklist list = CustomBlocklist.create("No deadfalls", Hunter.ADEPT_CERVUS, blocks);
        CustomBlocklist renamed = list.edited("Cervus fast list", blocks);

        assertEquals(list.getId(), renamed.getId());
        assertEquals("Cervus fast list", renamed.getName());
        assertEquals(Rumour.PYRE_FOX, renamed.getBlocks().get(Hunter.NOVICE_GILMAN));
        assertNotEquals(list.getId(), CustomBlocklist.create("Copy", list.getActiveHunter(), blocks).getId());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsRumourTheActiveHunterCannotReceive()
    {
        Map<Hunter, Rumour> blocks = new EnumMap<>(Hunter.class);
        blocks.put(Hunter.ADEPT_ORNUS, Rumour.RED_SALAMANDER);
        CustomBlocklist.create("Invalid", Hunter.ADEPT_CERVUS, blocks);
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsDuplicateBlocks()
    {
        Map<Hunter, Rumour> blocks = new EnumMap<>(Hunter.class);
        blocks.put(Hunter.NOVICE_GILMAN, Rumour.PYRE_FOX);
        blocks.put(Hunter.ADEPT_ORNUS, Rumour.PYRE_FOX);
        CustomBlocklist.create("Invalid", Hunter.ADEPT_CERVUS, blocks);
    }
}
