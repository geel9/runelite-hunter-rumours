package com.geel.hunterrumours;

import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import com.google.inject.Guice;
import com.google.inject.Injector;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import org.junit.Test;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class BlocklistPanelTest
{
    @Test
    public void displayedTabReceivesSnapshotsAndBothTabsKeepTheirScrollPanes() throws Exception
    {
        Injector injector = Guice.createInjector(binder ->
        {
            binder.bind(ConfigManager.class).toInstance(mock(ConfigManager.class));
            binder.bind(PreferredLocationPreferences.class).toInstance(mock(PreferredLocationPreferences.class));
            binder.bind(ItemManager.class).toInstance(mock(ItemManager.class));
        });
        SwingUtilities.invokeAndWait(() ->
        {
            HunterRumoursPanel sidebar = injector.getInstance(HunterRumoursPanel.class);
            BlocklistPanel panel = injector.getInstance(BlocklistPanel.class);
            assertTrue(SwingUtilities.isDescendingFrom(panel, sidebar));
            assertNotNull(SwingUtilities.getAncestorOfClass(JScrollPane.class, panel));
            assertNotNull(SwingUtilities.getAncestorOfClass(JScrollPane.class,
                    find(sidebar, PreferredLocationPreferencesPanel.class::isInstance)));

            Map<Hunter, Rumour> state = new EnumMap<>(Hunter.class);
            state.put(Hunter.NOVICE_GILMAN, Rumour.PYRE_FOX);
            panel.refresh(state, 57);
            state.clear();
        });

        SwingUtilities.invokeAndWait(() ->
        {
            BlocklistPanel panel = injector.getInstance(BlocklistPanel.class);
            assertNotNull(find(panel, withText("Check Ornus")));
            panel.refresh(Map.of(), 56);
        });
        SwingUtilities.invokeAndWait(() ->
                assertNotNull(find(injector.getInstance(BlocklistPanel.class), withText("Locked until Hunter level 57"))));
    }

    private static Component find(Container parent, Predicate<Component> predicate)
    {
        for (Component child : parent.getComponents())
        {
            if (predicate.test(child))
            {
                return child;
            }
            if (child instanceof Container)
            {
                Component match = find((Container) child, predicate);
                if (match != null)
                {
                    return match;
                }
            }
        }
        return null;
    }

    private static Predicate<Component> withText(String text)
    {
        return component -> component instanceof JLabel && ((JLabel) component).getText().contains(text);
    }
}
