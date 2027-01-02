package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Rumour;
import com.geel.hunterrumours.enums.RumourLocation;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

public class TlatiRainforestTest {
    @Test
    public void tropicalWagtails() {
        checkTlati(Rumour.TROPICAL_WAGTAIL, 7, "7 birds", new WorldPoint(1261, 3104, 0));
    }

    @Test
    public void blackWarlocks() {
        checkTlati(Rumour.BLACK_WARLOCK, 17, "17 butterflies", new WorldPoint(1287, 3153, 0));
    }

    private static void checkTlati(Rumour rumour, int count, String details, WorldPoint first) {
        var points = RumourLocation.getLocationsForRumour(rumour).stream()
                .filter(location -> location.getLocationName().equals("Tlati Rainforest"))
                .map(RumourLocation::getWorldPoint)
                .collect(Collectors.toList());
        assertEquals(count, points.size());
        assertEquals(count, points.stream().distinct().count());
        assertEquals(List.of(first), RumourLocation.getCollapsedLocationsForRumour(rumour).stream()
                .filter(location -> location.getLocationName().equals("Tlati Rainforest"))
                .map(RumourLocation::getWorldPoint)
                .collect(Collectors.toList()));
        assertEquals(List.of("Tlati Rainforest (" + details + ")"), RumourLocation.getLocationInfo(rumour)
                .filter(line -> line.startsWith("Tlati Rainforest"))
                .collect(Collectors.toList()));
    }
}
