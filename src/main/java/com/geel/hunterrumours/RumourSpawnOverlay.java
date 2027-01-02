package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Creature;
import com.geel.hunterrumours.enums.Rumour;
import com.geel.hunterrumours.enums.RumourLocation;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Perspective;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

import javax.inject.Inject;
import java.awt.*;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

class RumourSpawnOverlay extends Overlay {
    // Both names for red chinchompas share spawns, but their location lists differ.
    private static final Map<Creature, Set<WorldPoint>> SPAWNS = Arrays.stream(RumourLocation.values())
            .collect(Collectors.groupingBy(location -> location.getRumour().getTargetCreature(),
                    Collectors.mapping(RumourLocation::getWorldPoint, Collectors.toSet())));

    private final Client client;
    private final HunterRumoursPlugin plugin;
    private final HunterRumoursConfig config;

    @Inject
    RumourSpawnOverlay(Client client, HunterRumoursPlugin plugin, HunterRumoursConfig config) {
        super(plugin);
        this.client = client;
        this.plugin = plugin;
        this.config = config;
        setPosition(OverlayPosition.DYNAMIC);
        setLayer(OverlayLayer.ABOVE_SCENE);
    }

    @Override
    public Dimension render(Graphics2D graphics) {
        if (!config.showSpawnTiles() || client.getGameState() != GameState.LOGGED_IN
                || plugin.getIsCurrentHunterRumourCompleted()) {
            return null;
        }

        Rumour rumour = plugin.getCurrentRumour();
        if (rumour == null || rumour == Rumour.NONE) {
            return null;
        }

        var spawns = SPAWNS.get(rumour.getTargetCreature());
        var view = client.getTopLevelWorldView();
        if (spawns == null || view == null || view.isInstance()) {
            return null;
        }

        Color color = config.hunterNPCHighlightColor();
        for (WorldPoint spawn : spawns) {
            LocalPoint local = LocalPoint.fromWorld(view, spawn);
            if (local != null) {
                Polygon tile = Perspective.getCanvasTilePoly(client, local);
                if (tile != null) {
                    OverlayUtil.renderPolygon(graphics, tile, color);
                }
            }
        }
        return null;
    }
}
