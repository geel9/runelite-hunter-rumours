package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Rumour;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Perspective;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import org.junit.Test;

import java.awt.*;
import java.awt.image.BufferedImage;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RumourSpawnOverlayTest {
    private final Client client = mock(Client.class);
    private final WorldView view = mock(WorldView.class);
    private final HunterRumoursPlugin plugin = mock(HunterRumoursPlugin.class);
    private final HunterRumoursConfig config = mock(HunterRumoursConfig.class, CALLS_REAL_METHODS);
    private final RumourSpawnOverlay overlay = new RumourSpawnOverlay(client, plugin, config);

    @Test
    public void marksIndividualFeldipSpawnsOnlyWhileActive() {
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getTopLevelWorldView()).thenReturn(view);
        when(view.getBaseX()).thenReturn(2480);
        when(view.getBaseY()).thenReturn(2880);
        when(view.getSizeX()).thenReturn(104);
        when(view.getSizeY()).thenReturn(104);
        when(plugin.getCurrentRumour()).thenReturn(Rumour.TROPICAL_WAGTAIL);

        try (var projection = mockStatic(Perspective.class)) {
            projection.when(() -> Perspective.getCanvasTilePoly(eq(client), any(LocalPoint.class)))
                    .thenAnswer(call -> {
                        LocalPoint point = call.getArgument(1);
                        int x = point.getSceneX() * 10;
                        int y = point.getSceneY() * 10;
                        return new Polygon(new int[]{x, x + 8, x + 8, x}, new int[]{y, y, y + 8, y + 8}, 4);
                    });
            assertEquals(0, render().getRGB(459, 594));
            when(config.showSpawnTiles()).thenReturn(true);
            var frame = render();
            assertEquals(config.hunterNPCHighlightColor().getRGB(), frame.getRGB(459, 594));
            assertEquals(config.hunterNPCHighlightColor().getRGB(), frame.getRGB(309, 344));
            projection.verify(() -> Perspective.getCanvasTilePoly(eq(client), any(LocalPoint.class)), times(4));

            when(plugin.getCurrentRumour()).thenReturn(Rumour.WILD_KEBBIT);
            assertEquals(0, render().getRGB(459, 594));
            when(plugin.getCurrentRumour()).thenReturn(Rumour.NONE);
            assertEquals(0, render().getRGB(459, 594));
            when(plugin.getCurrentRumour()).thenReturn(Rumour.TROPICAL_WAGTAIL);
            when(plugin.getIsCurrentHunterRumourCompleted()).thenReturn(true);
            assertEquals(0, render().getRGB(459, 594));
            when(plugin.getIsCurrentHunterRumourCompleted()).thenReturn(false);
            when(view.getPlane()).thenReturn(1);
            assertEquals(0, render().getRGB(459, 594));
            when(view.getPlane()).thenReturn(0);
            when(view.isInstance()).thenReturn(true);
            assertEquals(0, render().getRGB(459, 594));
            when(view.isInstance()).thenReturn(false);
            when(client.getGameState()).thenReturn(GameState.LOGIN_SCREEN);
            assertEquals(0, render().getRGB(459, 594));
        }
    }

    @Test
    public void carnivorousChinchompaIncludesTlatiSpawnsListedUnderRedChinchompa() {
        when(client.getGameState()).thenReturn(GameState.LOGGED_IN);
        when(client.getTopLevelWorldView()).thenReturn(view);
        when(view.getBaseX()).thenReturn(1280);
        when(view.getBaseY()).thenReturn(3120);
        when(view.getSizeX()).thenReturn(104);
        when(view.getSizeY()).thenReturn(104);
        when(config.showSpawnTiles()).thenReturn(true);
        when(plugin.getCurrentRumour()).thenReturn(Rumour.RED_CHINCHOMPA);

        try (var projection = mockStatic(Perspective.class)) {
            render();
            projection.verify(() -> Perspective.getCanvasTilePoly(eq(client), any(LocalPoint.class)), times(6));
        }
    }

    private BufferedImage render() {
        var image = new BufferedImage(1040, 1040, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            overlay.render(graphics);
            return image;
        } finally {
            graphics.dispose();
        }
    }
}
