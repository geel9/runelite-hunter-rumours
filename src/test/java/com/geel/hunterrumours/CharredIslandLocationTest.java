package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Creature;
import com.geel.hunterrumours.enums.Rumour;
import com.geel.hunterrumours.enums.RumourLocation;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.config.ConfigManager;
import org.junit.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class CharredIslandLocationTest
{
    @Test
    public void offersOneIslandDestinationAndKeepsOuraniaAsDefault()
    {
        PreferredLocationPreferences preferences = new PreferredLocationPreferences(mock(ConfigManager.class));
        assertEquals(RumourLocation.RED_SALAMANDER_OURANIA_HUNTER_AREA_1,
                preferences.getPreferredLocation(Rumour.RED_SALAMANDER));

        List<RumourLocation> island = preferences.getLocations(Creature.RED_SALAMANDER).stream()
                .filter(location -> location.getLocationName().equals("Charred Island"))
                .collect(Collectors.toList());
        assertEquals(1, island.size());
        assertTrue(RumourLocation.getCollapsedLocationsForRumour(Rumour.RED_SALAMANDER).contains(island.get(0)));
        preferences.setPreferredLocation(Creature.RED_SALAMANDER, island.get(0));
        assertEquals(new WorldPoint(2644, 2404, 0), preferences.getPreferredLocation(Rumour.RED_SALAMANDER).getWorldPoint());
    }

    @Test
    public void mapsTheSixYoungTreesAndShowsTheirFootprint()
    {
        Set<WorldPoint> trees = RumourLocation.getLocationsForRumour(Rumour.RED_SALAMANDER).stream()
                .filter(location -> location.getLocationName().equals("Charred Island"))
                .map(RumourLocation::getWorldPoint)
                .collect(Collectors.toSet());
        assertEquals(Set.of(new WorldPoint(2644, 2404, 0), new WorldPoint(2648, 2402, 0),
                new WorldPoint(2642, 2401, 0), new WorldPoint(2643, 2398, 0),
                new WorldPoint(2648, 2398, 0), new WorldPoint(2646, 2396, 0)), trees);
        assertTrue(RumourLocation.getLocationInfo(Rumour.RED_SALAMANDER)
                .anyMatch("Charred Island (6 young trees in 7x9 tiles)"::equals));
    }
}
