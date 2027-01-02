package com.geel.hunterrumours;

import com.geel.hunterrumours.HunterGearCatalog.Gear;
import net.runelite.api.widgets.Widget;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

import java.awt.*;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class HunterBankLayout {
    private static final int LEFT = 51;
    private static final int ROW = 48;
    private static final int HEADER = 18;
    private final Map<Point, String> headings = new LinkedHashMap<>();
    private final Map<Point, Gear> cells = new LinkedHashMap<>();
    private final Map<Integer, Gear> bankSlots = new HashMap<>();
    final int height;

    HunterBankLayout(Map<String, List<Gear>> sections, int width) {
        // Use the bank's eight columns. Small method groups share a row in the all-rumours view.
        int step = (width - LEFT - 35 - 36) / 7;
        int column = 0;
        int y = 0;
        if (sections.isEmpty()) {
            headings.put(new Point(LEFT, 24), "No current rumour. Right-click the Hunter icon to show all.");
        } else if (sections.size() == 1 && sections.containsKey("Recommended")) {
            headings.put(new Point(LEFT, 13), "No gear required");
            y += HEADER;
        }
        for (var section : sections.entrySet()) {
            List<Gear> gear = section.getValue();
            int span = Math.max(2, gear.size());
            if (column > 0 && column + span > 8) {
                column = 0;
                y += HEADER + ROW;
            }
            headings.put(new Point(LEFT + step * column, y + 13), section.getKey());
            for (int i = 0; i < gear.size(); i++) {
                Gear item = gear.get(i);
                cells.put(new Point(LEFT + step * (column + i % 8), y + HEADER + i / 8 * ROW), item);
                if (item.slot >= 0) {
                    bankSlots.put(item.slot, item);
                }
            }
            column += span;
            y += (gear.size() - 1) / 8 * ROW;
        }
        height = y + HEADER + ROW;
    }

    boolean matches(int index, int id) {
        Gear gear = bankSlots.get(index);
        return gear != null && gear.id == id;
    }

    void position(Widget container, int bankSize) {
        // Never reassign a widget's item, actions or child index. Only move matching native slots.
        Widget[] children = container.getChildren();
        for (int i = 0; i < Math.min(bankSize, children.length); i++) {
            Widget child = children[i];
            if (child != null && !child.isSelfHidden() && !matches(child.getIndex(), child.getItemId())) {
                child.setHidden(true);
            }
        }
        cells.forEach((point, gear) -> {
            if (gear.slot >= 0) {
                Widget child = container.getChild(gear.slot);
                if (child != null && child.getItemId() == gear.id) {
                    child.setPos(point.x, point.y);
                    child.revalidate();
                }
            }
        });
    }

    void draw(Graphics2D graphics, ItemManager items, TooltipManager tooltips, Point mouse) {
        graphics.setFont(FontManager.getRunescapeSmallFont());
        headings.forEach((p, text) -> label(graphics, text, p.x, p.y, new Color(0xffb83f)));
        cells.forEach((p, gear) -> {
            // Missing and carried-only items are pixels, never actionable bank children.
            if (gear.slot < 0) {
                Composite old = graphics.getComposite();
                graphics.setComposite(AlphaComposite.SrcOver.derive(gear.owned > 0 ? 0.85f : 0.6f));
                graphics.drawImage(items.getImage(gear.id), p.x, p.y, null);
                graphics.setComposite(old);
            }
            boolean enough = gear.owned >= gear.quantity;
            Color color = enough ? new Color(0x82ef83) : new Color(0xff8877);
            String count = Math.min(gear.owned, gear.quantity) + "/" + gear.quantity;
            int x = p.x + 18 - graphics.getFontMetrics().stringWidth(count) / 2;
            label(graphics, count, x, p.y + 43, color);
            if (mouse != null && new Rectangle(p.x, p.y, 36, 45).contains(mouse)) {
                String status = gear.owned == 0 ? "Missing" : gear.slot < 0 ? "Carried" : "Owned";
                tooltips.add(new Tooltip(gear.name + "</br>" + status + " " + gear.owned + " / " + gear.quantity));
            }
        });
    }

    private static void label(Graphics2D g, String text, int x, int y, Color color) {
        g.setColor(Color.BLACK);
        g.drawString(text, x + 1, y + 1);
        g.setColor(color);
        g.drawString(text, x, y);
    }
}
