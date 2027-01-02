package com.geel.hunterrumours;

import com.geel.hunterrumours.HunterRumoursConfig.BankHelperMode;
import com.geel.hunterrumours.enums.Rumour;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.ScriptID;
import net.runelite.api.Skill;
import net.runelite.api.events.*;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InterfaceID.Bankmain;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.SpriteID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.JavaScriptCallback;
import net.runelite.api.widgets.Widget;
import net.runelite.api.widgets.WidgetType;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.bank.BankSearch;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

import javax.inject.Inject;
import java.awt.*;
import java.util.Arrays;

final class HunterBankTab extends Overlay {
    private static final int POTION_STORE = 15;
    private static final int SCROLL_HEIGHT_FROM_END = 9;
    private final Client client;
    private final ClientThread thread;
    private final BankSearch search;
    private final HunterRumoursPlugin plugin;
    private final HunterRumoursConfig config;
    private final ConfigManager configs;
    private final ItemManager items;
    private final TooltipManager tooltips;
    private Widget root;
    private Widget button;
    private boolean active;
    private boolean pending;
    private HunterBankLayout layout;

    @Inject
    HunterBankTab(Client client, ClientThread thread, BankSearch search, HunterRumoursPlugin plugin,
                  HunterRumoursConfig config, ConfigManager configs, ItemManager items, TooltipManager tooltips) {
        super(plugin);
        this.client = client;
        this.thread = thread;
        this.search = search;
        this.plugin = plugin;
        this.config = config;
        this.configs = configs;
        this.items = items;
        this.tooltips = tooltips;
        setLayer(OverlayLayer.MANUAL);
        setPosition(OverlayPosition.DYNAMIC);
        drawAfterLayer(Bankmain.ITEMS);
    }

    void sync() {
        Widget bank = client.getWidget(Bankmain.UNIVERSE);
        if (!config.enableBankHelper()) {
            shutDown();
            return;
        }
        if (bank == null || bank.isHidden() || bank == root) {
            return;
        }
        removeButton();
        root = bank;
        button = root.createChild(WidgetType.GRAPHIC);
        button.setPos(378, 5);
        button.setSize(24, 24);
        button.setSpriteId(SpriteID.ICON_HUNTER);
        button.setName("Hunter Rumours");
        // The View tab prefix also tells Bank Tags and Quest Helper to release their layouts.
        button.setAction(0, "View tab");
        button.setAction(1, "View tab (current rumour)");
        button.setAction(2, "View tab (all rumours)");
        button.setHasListener(true);
        button.setOnOpListener((JavaScriptCallback) event -> {
            Widget container = client.getWidget(Bankmain.ITEMS);
            if (event.getSource() != button || container == null || container.isHidden()
                    || client.getVarbitValue(VarbitID.BANK_CURRENTTAB) == POTION_STORE) {
                return;
            }
            if (event.getOp() == 1 && active) {
                close();
                search.layoutBank();
                return;
            }
            if (event.getOp() != 1) {
                BankHelperMode mode = event.getOp() == 2 ? BankHelperMode.CURRENT : BankHelperMode.ALL;
                configs.setConfiguration(HunterRumoursConfig.GROUP, "bankHelperMode", mode);
            }
            client.setVarbit(VarbitID.BANK_CURRENTTAB, 0);
            active = true;
            button.setBorderType(2);
            button.setAction(0, "Close tab");
            container.setScrollY(0);
            search.reset(true);
        });
        button.revalidate();
    }

    private void close() {
        active = false;
        layout = null;
        pending = false;
        if (button != null) {
            button.setBorderType(0);
            button.setAction(0, "View tab");
        }
    }

    private void removeButton() {
        close();
        if (button != null) {
            button.setHidden(true);
            button.clearActions();
            button.setOnOpListener((Object[]) null);
            Widget[] children = root.getChildren();
            if (children != null && children.length > 0 && children[children.length - 1] == button) {
                root.setChildren(Arrays.copyOf(children, children.length - 1));
            }
            root = button = null;
        }
    }

    void shutDown() {
        boolean restore = active && root == client.getWidget(Bankmain.UNIVERSE);
        removeButton();
        if (restore) {
            search.layoutBank();
        }
    }

    @Subscribe
    public void onWidgetLoaded(WidgetLoaded event) {
        if (event.getGroupId() == InterfaceID.BANKMAIN) {
            sync();
        }
    }

    @Subscribe
    public void onWidgetClosed(WidgetClosed event) {
        if (event.getGroupId() == InterfaceID.BANKMAIN) {
            removeButton();
        }
    }

    @Subscribe
    public void onGameStateChanged(GameStateChanged event) {
        if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING) {
            removeButton();
        }
    }

    void refresh() {
        if (active && !pending) {
            pending = true;
            Widget owner = button;
            thread.invokeLater(() -> {
                if (owner == button && pending) {
                    pending = false;
                    search.layoutBank();
                }
            });
        }
    }

    @Subscribe
    public void onItemContainerChanged(ItemContainerChanged event) {
        int id = event.getContainerId();
        if (id == InventoryID.INV || id == InventoryID.WORN || id == InventoryID.BANK) {
            refresh();
        }
    }

    @Subscribe
    public void onStatChanged(StatChanged event) {
        if (event.getSkill() == Skill.HUNTER || event.getSkill() == Skill.RANGED || event.getSkill() == Skill.STRENGTH) {
            refresh();
        }
    }

    @Subscribe(priority = -2)
    public void onScriptCallbackEvent(ScriptCallbackEvent event) {
        if (!active) {
            return;
        }
        String name = event.getEventName();
        if ("bankSearchFilter".equals(name)) {
            // The single-tab build also visits unused slots past the end of the bank container.
            int top = client.getIntStackSize() - 1;
            int[] stack = client.getIntStack();
            if (stack[top] == -1) {
                stack[top - 1] = 0;
            }
        } else if ("bankBuildTab".equals(name) || "getSearchingTagTab".equals(name)) {
            int top = client.getIntStackSize() - 1;
            int[] stack = client.getIntStack();
            if (stack[top] != 0 || client.getVarbitValue(VarbitID.BANK_CURRENTTAB) == POTION_STORE) {
                close();
                return;
            }
            // Ask RuneLite to build a single tab without separators, retaining native bank indexes.
            stack[top] = 1;
        }
    }

    private Item[] contents(int id) {
        ItemContainer container = client.getItemContainer(id);
        return container == null ? new Item[0] : container.getItems();
    }

    @Subscribe(priority = -2)
    public void onScriptPreFired(ScriptPreFired event) {
        if (!active) {
            return;
        }
        if (event.getScriptId() == ScriptID.BANKMAIN_SEARCH_TOGGLE) {
            close();
        } else if (event.getScriptId() == ScriptID.BANKMAIN_FINISHBUILDING) {
            Widget container = client.getWidget(Bankmain.ITEMS);
            if (container == null || container.getChildren() == null
                    || client.getVarbitValue(VarbitID.BANK_CURRENTTAB) != 0) {
                close();
                return;
            }
            Item[] bank = contents(InventoryID.BANK);
            HunterGearCatalog catalog = new HunterGearCatalog(bank,
                    contents(InventoryID.INV), contents(InventoryID.WORN), items::canonicalize,
                    client.getRealSkillLevel(Skill.RANGED) >= 55 && client.getRealSkillLevel(Skill.STRENGTH) >= 30);
            Rumour current = plugin.getCurrentRumour();
            BankHelperMode mode = config.bankHelperMode();
            layout = new HunterBankLayout(catalog.resolve(current, mode, client.getRealSkillLevel(Skill.HUNTER)),
                    container.getWidth());
            layout.position(container, bank.length);
            // The finish-building script sets scroll size and updates the scrollbar from argument 13.
            client.getIntStack()[client.getIntStackSize() - SCROLL_HEIGHT_FROM_END] = layout.height;
            Widget title = client.getWidget(Bankmain.TITLE);
            if (title != null) {
                title.setText(mode == BankHelperMode.ALL ? "All Hunter Rumours" : "Hunter Rumours - " + current.getName());
            }
        }
    }

    @Subscribe(priority = 1)
    public void onWidgetDrag(WidgetDrag event) {
        if (active && client.getDraggedWidget() != null && client.getDraggedWidget().getId() == Bankmain.ITEMS) {
            client.setDraggedOnWidget(null);
        }
    }

    @Subscribe(priority = -2)
    public void onMenuOptionClicked(MenuOptionClicked event) {
        if (!active || event.getWidget() == button) {
            return;
        }
        int component = event.getParam1();
        String option = event.getMenuOption();
        if (component == Bankmain.ITEMS && option.startsWith("Withdraw")) {
            int slot = event.getParam0();
            ItemContainer bank = client.getItemContainer(InventoryID.BANK);
            Item item = bank == null ? null : bank.getItem(slot);
            if (layout == null || item == null || item.getQuantity() <= 0 || !layout.matches(slot, item.getId())
                    || event.getItemId() != item.getId()) {
                event.consume();
            }
        } else if (component == Bankmain.TABS || component == Bankmain.POTIONSTORE_BUTTON
                || component == Bankmain.GIM_STORAGE || option.startsWith("View tab")
                || option.startsWith("View tag tab") || option.equals("View all items")) {
            close();
            search.layoutBank();
        }
    }

    @Override
    public Dimension render(Graphics2D graphics) {
        if (layout == null) {
            return null;
        }
        Widget container = client.getWidget(Bankmain.ITEMS);
        Rectangle bounds = container.getBounds();
        Graphics2D g = (Graphics2D) graphics.create();
        g.clip(bounds);
        int top = bounds.y - container.getScrollY();
        g.translate(bounds.x, top);
        net.runelite.api.Point cursor = client.getMouseCanvasPosition();
        Point mouse = !client.isMenuOpen() && bounds.contains(cursor.getX(), cursor.getY())
                ? new Point(cursor.getX() - bounds.x, cursor.getY() - top) : null;
        layout.draw(g, items, tooltips, mouse);
        g.dispose();
        return null;
    }
}
