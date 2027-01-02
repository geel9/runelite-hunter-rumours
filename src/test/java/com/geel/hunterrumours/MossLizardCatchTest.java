package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Rumour;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.StatChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.npcoverlay.NpcOverlayService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MossLizardCatchTest {
    @Mock private Client client;
    @Mock private Player player;
    @Mock private ConfigManager configManager;
    @Mock private HunterRumoursConfig config;
    @Mock private NpcOverlayService npcOverlayService;
    @Spy @InjectMocks private HunterRumoursPlugin plugin;

    @Test
    public void ignoresMossLizardsAndCountsTheNextBlackWarlock() {
        when(plugin.getCurrentRumour()).thenReturn(Rumour.BLACK_WARLOCK);
        when(client.getLocalPlayer()).thenReturn(player);
        when(player.getWorldLocation()).thenReturn(new WorldPoint(1380, 9683, 0));

        // The lizard traps in #116 awarded 109 XP followed by 54 XP.
        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 299_894, 60, 60));
        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 300_003, 60, 60));
        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 300_057, 60, 60));
        verifyNoInteractions(configManager);

        when(player.getWorldLocation()).thenReturn(new WorldPoint(2563, 2920, 0));
        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 300_111, 60, 60));
        verify(configManager).setRSProfileConfiguration(HunterRumoursConfig.GROUP, "current.rumour.caught", 1);
    }

    @Test
    public void ignoresTheNorthernTrapsButCountsMoonlightMothsAtCamp() {
        when(plugin.getCurrentRumour()).thenReturn(Rumour.MOONLIGHT_MOTH);
        when(client.getLocalPlayer()).thenReturn(player);
        // Walk west from the northern trap to the camp, crossing from 15 to 16 tiles away.
        when(player.getWorldLocation()).thenReturn(new WorldPoint(1376, 9709, 0));

        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 7_500_000, 93, 93));
        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 7_500_084, 93, 93));
        verifyNoInteractions(configManager);

        when(player.getWorldLocation()).thenReturn(new WorldPoint(1375, 9709, 0));
        plugin.onStatChanged(new StatChanged(Skill.HUNTER, 7_500_168, 93, 93));
        verify(configManager).setRSProfileConfiguration(HunterRumoursConfig.GROUP, "current.rumour.caught", 1);
    }
}
