package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Rumour;
import com.geel.hunterrumours.enums.RumourLocation;

import static org.junit.Assert.fail;
import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RumourLocationTest {

    @Test
    public void snowyKnightUpperLevelUsesPlaneOne() {
        assertEquals(1, RumourLocation.SNOWY_KNIGHT_RELLEKKA_HUNTER_AREA_UPPER_1.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SNOWY_KNIGHT_RELLEKKA_HUNTER_AREA_UPPER_2.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SNOWY_KNIGHT_RELLEKKA_HUNTER_AREA_UPPER_3.getWorldPoint().getPlane());
    }

    @Test
    public void sapphireGlacialisRellekkaUsesPlaneOne() {
        assertEquals(1, RumourLocation.SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_1.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_2.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_3.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_4.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_5.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SAPPHIRE_GLACIALIS_RELLEKKA_HUNTER_AREA_6.getWorldPoint().getPlane());
    }

    @Test
    public void sunlightMothNeypotzliUsesPlaneOne() {
        assertEquals(1, RumourLocation.SUNLIGHT_MOTH_AVIUM_NEYPOTZLI_1.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SUNLIGHT_MOTH_AVIUM_NEYPOTZLI_2.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SUNLIGHT_MOTH_AVIUM_NEYPOTZLI_3.getWorldPoint().getPlane());
        assertEquals(1, RumourLocation.SUNLIGHT_MOTH_AVIUM_NEYPOTZLI_4.getWorldPoint().getPlane());
    }

    @Test
    public void rumourLocationTests() {
        for (RumourLocation location : RumourLocation.values()) {
            if (location.getLocationName() == null || location.getLocationName().isBlank()) {
                fail("Invalid location name for rumour location: " + location.name());
            }

            if (location.getRumour() == null || location.getRumour() == Rumour.NONE) {
                fail("You must set a rumour for rumour location: " + location.name());
            }

            if (location.getFairyRingCode() == null) {
                fail("Invalid fairy ring code for rumour location: " + location.name());
            }

            if (location.getWorldPoint() == null) {
                fail("You must set a world point for rumour location: " + location.name());
            }
        }
    }
}
