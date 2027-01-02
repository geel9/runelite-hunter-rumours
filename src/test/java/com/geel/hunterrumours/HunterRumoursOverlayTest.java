package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.Assert.*;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class HunterRumoursOverlayTest {
    @Mock private Client client;
    @Mock private HunterRumoursPlugin plugin;
    @Mock private HunterRumoursConfig config;
    @Mock private ItemContainer inventory;
    @InjectMocks private HunterRumoursOverlay overlay;

    @Test
    public void fullInventoryWarningFollowsCurrentState() {
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(plugin.getCurrentRumour()).thenReturn(Rumour.PRICKLY_KEBBIT);
        when(client.getItemContainer(InventoryID.INV)).thenReturn(inventory);
        when(inventory.count()).thenReturn(28);
        when(config.showFullInventoryWarning()).thenReturn(true);

        Dimension warning = render();
        assertNotNull(warning);
        assertEquals(warning, render());
        when(inventory.count()).thenReturn(27);
        assertNull(render());
        when(inventory.count()).thenReturn(28);
        assertEquals(warning, render());

        when(plugin.getIsCurrentHunterRumourCompleted()).thenReturn(true);
        assertNull(render());
        when(plugin.getIsCurrentHunterRumourCompleted()).thenReturn(false);
        when(plugin.getCurrentRumour()).thenReturn(Rumour.NONE);
        assertNull(render());
        when(plugin.getCurrentRumour()).thenReturn(Rumour.PRICKLY_KEBBIT);
        when(config.showFullInventoryWarning()).thenReturn(false);
        assertNull(render());
        when(config.showFullInventoryWarning()).thenReturn(true);
        when(client.getGameState()).thenReturn(GameState.LOGIN_SCREEN);
        assertNull(render());
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getItemContainer(InventoryID.INV)).thenReturn(null);
        assertNull(render());
    }

    @Test
    public void guildPanelRemainsVisibleWhenSpaceOpens() {
        plugin.currentHunter = Hunter.MASTER_WOLF;
        when(plugin.getConfig()).thenReturn(config);
        when(plugin.isInBurrows()).thenReturn(true);
        when(config.showOverlay()).thenReturn(true);
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(plugin.getCurrentRumour()).thenReturn(Rumour.PRICKLY_KEBBIT);
        when(client.getItemContainer(InventoryID.INV)).thenReturn(inventory);
        when(config.showFullInventoryWarning()).thenReturn(true);
        when(inventory.count()).thenReturn(27);

        Dimension guild = render();
        when(inventory.count()).thenReturn(28);
        assertTrue(render().height > guild.height);
        when(inventory.count()).thenReturn(27);
        assertEquals(guild, render());
    }

    private Dimension render() {
        BufferedImage image = new BufferedImage(480, 240, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            // RuneLite sizes the panel using the previous frame's layout.
            overlay.render(graphics);
            return overlay.render(graphics);
        } finally {
            graphics.dispose();
        }
    }
}
