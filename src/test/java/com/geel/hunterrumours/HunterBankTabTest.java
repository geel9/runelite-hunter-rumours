package com.geel.hunterrumours;

import com.geel.hunterrumours.HunterRumoursConfig.BankHelperMode;
import com.geel.hunterrumours.enums.Rumour;
import net.runelite.api.*;
import net.runelite.api.events.*;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InterfaceID.Bankmain;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.bank.BankSearch;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class HunterBankTabTest {
    private final Client client = mock(Client.class);
    private final ClientThread thread = mock(ClientThread.class);
    private final BankSearch search = mock(BankSearch.class);
    private final HunterRumoursPlugin plugin = mock(HunterRumoursPlugin.class);
    private final HunterRumoursConfig config = mock(HunterRumoursConfig.class);
    private final ConfigManager configs = mock(ConfigManager.class);
    private final TooltipManager tooltips = new TooltipManager();
    private final HunterBankTab tab = new HunterBankTab(client, thread, search, plugin, config, configs,
            mock(ItemManager.class), tooltips);
    private final EventBus bus = new EventBus(error -> { throw new AssertionError(error); });
    private final Widget root = mock(Widget.class);
    private final Widget button = mock(Widget.class);
    private final Widget container = mock(Widget.class);
    private final Widget title = mock(Widget.class);
    private final ItemContainer bank = mock(ItemContainer.class);
    private final int[] stack = new int[22];
    private JavaScriptCallback click;

    @Before
    public void setup() {
        bus.register(tab);
        when(client.getWidget(Bankmain.UNIVERSE)).thenReturn(root);
        when(client.getWidget(Bankmain.ITEMS)).thenReturn(container);
        when(client.getWidget(Bankmain.TITLE)).thenReturn(title);
        when(client.getItemContainer(InventoryID.BANK)).thenReturn(bank);
        when(bank.getItems()).thenReturn(new Item[0]);
        when(client.getIntStack()).thenReturn(stack);
        when(client.getIntStackSize()).thenReturn(stack.length);
        when(client.getRealSkillLevel(Skill.HUNTER)).thenReturn(80);
        when(root.createChild(WidgetType.GRAPHIC)).thenReturn(button);
        when(container.getChildren()).thenReturn(new Widget[0]);
        when(container.getWidth()).thenReturn(458);
        when(config.enableBankHelper()).thenReturn(true);
        when(config.bankHelperMode()).thenReturn(BankHelperMode.CURRENT);
        when(plugin.getCurrentRumour()).thenReturn(Rumour.RED_CHINCHOMPA);
        WidgetLoaded loaded = new WidgetLoaded();
        loaded.setGroupId(InterfaceID.BANKMAIN);
        bus.post(loaded);
        ArgumentCaptor<JavaScriptCallback> callback = ArgumentCaptor.forClass(JavaScriptCallback.class);
        verify(button).setOnOpListener(callback.capture());
        click = callback.getValue();
    }

    private void select(int op) {
        ScriptEvent event = mock(ScriptEvent.class);
        when(event.getSource()).thenReturn(button);
        when(event.getOp()).thenReturn(op);
        click.run(event);
    }

    private void build() {
        stack[21] = 0;
        ScriptCallbackEvent callback = new ScriptCallbackEvent();
        callback.setEventName("bankBuildTab");
        bus.post(callback);
        bus.post(new ScriptPreFired(ScriptID.BANKMAIN_FINISHBUILDING));
    }

    private MenuOptionClicked menu(String option, int component, int slot, int id) {
        MenuEntry entry = mock(MenuEntry.class);
        when(entry.getOption()).thenReturn(option);
        when(entry.getParam1()).thenReturn(component);
        when(entry.getParam0()).thenReturn(slot);
        when(entry.getItemId()).thenReturn(id);
        MenuOptionClicked event = new MenuOptionClicked(entry);
        bus.post(event);
        return event;
    }

    @Test
    public void realWithdrawalsKeepTheirSlotAndRejectStaleOrPlaceholderTargets() {
        Widget placeholder = mock(Widget.class);
        Widget trap = mock(Widget.class);
        int id = ItemID.HUNTING_BOX_TRAP;
        Item stock = new Item(id, 4);
        when(bank.getItems()).thenReturn(new Item[]{new Item(id, 0), stock});
        when(bank.getItem(1)).thenReturn(stock);
        Widget sibling = mock(Widget.class);
        when(container.getChildren()).thenReturn(new Widget[]{placeholder, trap, sibling});
        when(container.getChild(1)).thenReturn(trap);
        when(trap.getIndex()).thenReturn(1);
        when(trap.getItemId()).thenReturn(id);
        select(1);
        build();
        assertEquals(1, stack[21]);
        verify(placeholder).setHidden(true);
        verifyNoInteractions(sibling);
        verify(trap).setPos(51, 18);
        verify(trap, never()).setItemId(anyInt());
        verify(trap, never()).clearActions();
        verify(container, never()).createChild(anyInt());
        MenuOptionClicked real = menu("Withdraw-X", Bankmain.ITEMS, 1, id);
        assertFalse(real.isConsumed());
        verify(real.getMenuEntry(), never()).setParam0(anyInt());
        assertTrue(menu("Withdraw-1", Bankmain.ITEMS, 0, id).isConsumed());
        assertTrue(menu("Withdraw-All", Bankmain.ITEMS, 1, ItemID.COINS).isConsumed());
        when(bank.getItem(1)).thenReturn(new Item(ItemID.COINS, 1));
        assertTrue(menu("Withdraw-5", Bankmain.ITEMS, 1, id).isConsumed());
        Widget dragged = mock(Widget.class);
        when(client.getDraggedWidget()).thenReturn(dragged);
        when(dragged.getId()).thenReturn(Bankmain.ITEMS);
        bus.post(new WidgetDrag());
        verify(client).setDraggedOnWidget(null);
    }

    @Test
    public void missingGearHasDetailsWithoutBankActionsAndModesSwitchInPlace() {
        select(1);
        build();
        int currentHeight = stack[13];
        when(container.getBounds()).thenReturn(new Rectangle(10, 20, 458, 200));
        when(client.getMouseCanvasPosition()).thenReturn(new Point(68, 51));
        BufferedImage image = new BufferedImage(500, 300, BufferedImage.TYPE_INT_RGB);
        var graphics = image.createGraphics();
        tab.render(graphics);
        graphics.dispose();
        assertTrue(tooltips.getTooltips().get(0).getText().contains("Missing 0 / 5"));
        when(config.bankHelperMode()).thenReturn(BankHelperMode.ALL);
        select(3);
        verify(configs).setConfiguration(HunterRumoursConfig.GROUP, "bankHelperMode", BankHelperMode.ALL);
        build();
        assertTrue(stack[13] > currentHeight);
        verify(title).setText("All Hunter Rumours");
        when(plugin.getCurrentRumour()).thenReturn(Rumour.NONE);
        when(config.bankHelperMode()).thenReturn(BankHelperMode.CURRENT);
        select(2);
        build();
        assertTrue(stack[13] < currentHeight);
        select(1);
        build();
        assertEquals(0, stack[21]);
    }

    @Test
    public void closingCancelsQueuedWorkAndPreservesOtherPluginsChildren() {
        Widget sibling = mock(Widget.class);
        when(root.getChildren()).thenReturn(new Widget[]{button, sibling});
        select(1);
        bus.post(new ItemContainerChanged(InventoryID.BANK, bank));
        bus.post(new ItemContainerChanged(InventoryID.WORN, bank));
        bus.post(new ItemContainerChanged(InventoryID.INV, bank));
        ArgumentCaptor<Runnable> update = ArgumentCaptor.forClass(Runnable.class);
        verify(thread).invokeLater(update.capture());
        bus.post(new WidgetClosed(InterfaceID.BANKMAIN, 0, true));
        update.getValue().run();
        verify(search, never()).layoutBank();
        verify(root, never()).setChildren(any());
        verify(button).setHidden(true);
        tab.sync();
        verify(root, times(2)).createChild(WidgetType.GRAPHIC);
        select(1);
        when(config.enableBankHelper()).thenReturn(false);
        tab.sync();
        verify(search).layoutBank();
        build();
        assertEquals(0, stack[21]);
    }

    @Test
    public void logoutAndShutdownReleaseTheLayout() {
        select(1);
        stack[21] = -1;
        stack[20] = -1;
        ScriptCallbackEvent filter = new ScriptCallbackEvent();
        filter.setEventName("bankSearchFilter");
        bus.post(filter);
        assertEquals(0, stack[20]);
        GameStateChanged logout = new GameStateChanged();
        logout.setGameState(GameState.LOGIN_SCREEN);
        bus.post(logout);
        build();
        assertEquals(0, stack[21]);
        verify(button).setHidden(true);
        tab.sync();
        select(1);
        tab.shutDown();
        verify(search).layoutBank();
        build();
        assertEquals(0, stack[21]);
    }

    @Test
    public void yieldsToNativeAndPluginViews() {
        for (String action : new String[]{"View all items", "View tab 3", "View tag tab", "View tab "}) {
            select(1);
            menu(action, Bankmain.UNIVERSE, 1, -1);
            build();
            assertEquals(0, stack[21]);
        }
        select(1);
        bus.post(new ScriptPreFired(ScriptID.BANKMAIN_SEARCH_TOGGLE));
        build();
        assertEquals(0, stack[21]);
        select(1);
        menu("Potion store", Bankmain.POTIONSTORE_BUTTON, 0, -1);
        when(client.getVarbitValue(VarbitID.BANK_CURRENTTAB)).thenReturn(15);
        select(1);
        build();
        assertEquals(0, stack[21]);
    }
}
