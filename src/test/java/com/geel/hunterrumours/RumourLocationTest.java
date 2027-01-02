package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Rumour;
import com.geel.hunterrumours.enums.RumourLocation;
import net.runelite.api.ItemComposition;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.game.ItemManager;
import org.junit.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RumourLocationTest {

    private static String tooltip(Rumour rumour) {
        ItemManager items = mock(ItemManager.class);
        when(items.getItemComposition(anyInt())).thenReturn(mock(ItemComposition.class));
        return new RumourInfoBox(rumour, mock(HunterRumoursPlugin.class), items, new RuneLiteConfig() {}).getTooltip();
    }

    @Test
    public void showsTreeCountsAndLayoutsForNetTraps() {
        String orange = tooltip(Rumour.ORANGE_SALAMANDER);
        assertThat(orange, containsString("AKP, 5 young trees in 6x5 tiles"));
        assertThat(orange, containsString("DLQ, 12 young trees, 3 close together in the south"));
        assertThat(orange, containsString("CJQ, 5 young trees in 7x7 tiles"));

        String swamp = tooltip(Rumour.SWAMP_LIZARD);
        assertThat(swamp, containsString("Canifis Hunter Area (ALQ, 14 young trees)"));
        assertThat(swamp, containsString("North-west of Slepe (13 young trees)"));
        assertThat(tooltip(Rumour.RED_SALAMANDER), containsString("12 young trees, 6 south and 6 north-east"));
        assertThat(tooltip(Rumour.TECU_SALAMANDER), containsString("5 young trees"));
    }

    @Test
    public void showsTrapSitesAndTrackingStartsIndependentlyOfMapMarkers() {
        assertThat(tooltip(Rumour.WILD_KEBBIT), containsString("AKQ, 10 deadfall sites"));
        assertThat(tooltip(Rumour.HORNED_GRAAHK), containsString("CKR, 5 pits"));
        assertThat(tooltip(Rumour.WYRMSCRAIG_GOAT), containsString("(1 goat pit)"));
        assertThat(tooltip(Rumour.RAZOR_BACKED_KEBBIT), containsString("3 starting burrows"));
        assertThat(tooltip(Rumour.HERBIBOAR), containsString("5 starting areas"));
    }

    @Test
    public void showsOneCountPerHuntingAreaEvenWithPartialOrDuplicateMarkers() {
        assertThat(tooltip(Rumour.TROPICAL_WAGTAIL), containsString("AKS, 12 birds"));
        assertThat(tooltip(Rumour.GREY_CHINCHOMPA), containsString("BJP, 5 chinchompas"));
        assertThat(tooltip(Rumour.BLACK_WARLOCK), containsString("CJQ, 25 butterflies"));
        assertThat(tooltip(Rumour.SUNLIGHT_MOTH), containsString("Neypotzli (4 moths)"));
        assertThat(tooltip(Rumour.SPOTTED_KEBBIT), containsString("7 kebbits"));
        String red = tooltip(Rumour.RED_CHINCHOMPA_2);
        assertThat(red, containsString("CJQ, 8 chinchompas"));
        assertThat(red, containsString("AKS, 11 chinchompas"));
        assertEquals(red.indexOf("AKS"), red.lastIndexOf("AKS"));
    }

    @Test
    public void everyListedLocationHasAHuntingCount() {
        for (Rumour rumour : Rumour.values()) {
            RumourLocation.getLocationInfo(rumour).forEach(line -> {
                assertFalse(line, line.contains("spawn"));
                assertTrue(line, line.chars().anyMatch(Character::isDigit));
            });
        }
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
