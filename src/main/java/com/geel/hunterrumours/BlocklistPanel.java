package com.geel.hunterrumours;

import com.geel.hunterrumours.blocklist.BlocklistPlan;
import com.geel.hunterrumours.blocklist.BlocklistPlanner;
import com.geel.hunterrumours.blocklist.BlocklistPreset;
import com.geel.hunterrumours.blocklist.CustomBlocklist;
import com.geel.hunterrumours.blocklist.CustomBlocklistStore;
import com.geel.hunterrumours.blocklist.HunterAssignments;
import com.geel.hunterrumours.enums.Hunter;
import com.geel.hunterrumours.enums.Rumour;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static com.geel.hunterrumours.HunterRumoursConfig.GROUP;

/** Editor and live setup guide for preset and named custom blocklists. */
@Singleton
public class BlocklistPanel extends PluginPanel
{
    private static final String MODE_KEY = "blocklist.mode";
    private static final String PRESET_KEY = "blocklist.preset";
    private static final String PRESET_HUNTER_KEY = "blocklist.presetHunter";
    private static final String SELECTED_LIST_KEY = "blocklist.selected";
    private static final String SELECTED_HUNTER_KEY = "blocklist.selectedHunter";
    private static final Color MUTED = new Color(185, 185, 185);
    private static final Color GOLD = new Color(234, 184, 82);

    private enum Mode
    {
        PRESET("Preset"), CUSTOM("Custom");
        private final String name;
        Mode(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }

    private final CustomBlocklistStore store;
    private final ConfigManager configManager;
    private final BlocklistPlanner planner = new BlocklistPlanner();
    private final JComboBox<Mode> mode = new JComboBox<>(Mode.values());
    private final JComboBox<BlocklistPreset> preset = new JComboBox<>(BlocklistPreset.values());
    private final JComboBox<Hunter> presetHunter = new JComboBox<>();
    private final JComboBox<Hunter> activeHunter = new JComboBox<>(Hunter.allValues());
    private final JComboBox<CustomBlocklist> savedLists = new JComboBox<>();
    private final JPanel presetField = field("Preset", preset);
    private final JPanel presetHunterField = field("Active hunter", presetHunter);
    private final JTextField name = new JTextField();
    private final JPanel blockFields = verticalPanel();
    private final JPanel customEditor = verticalPanel();
    private final JPanel progress = verticalPanel();
    private final JLabel nextAction = text("", GOLD);
    private final Map<Hunter, JComboBox<RumourChoice>> blockChoices = new EnumMap<>(Hunter.class);
    private Map<Hunter, Rumour> observed = new EnumMap<>(Hunter.class);
    private int hunterLevel;
    private boolean syncing;

    @Inject
    public BlocklistPanel(CustomBlocklistStore store, ConfigManager configManager)
    {
        this.store = store;
        this.configManager = configManager;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        getScrollPane().getVerticalScrollBar().setUnitIncrement(32);
        setComboRenderer(activeHunter);
        setComboRenderer(presetHunter);

        add(heading("BLOCKLIST HELPER"));
        add(field("Mode", mode));
        add(presetField);
        add(presetHunterField);
        customEditor.add(field("Active hunter", activeHunter));
        customEditor.add(field("Saved list", savedLists));
        customEditor.add(field("Name", name));
        customEditor.add(blockFields);
        customEditor.add(buttonRow());
        add(customEditor);

        add(Box.createVerticalStrut(8));
        add(heading("NEXT STEP"));
        add(nextAction);
        add(Box.createVerticalStrut(8));
        add(progress);
        add(text("Keep Gilman's old rumour to avoid resetting all blocks. After an individual reset, "
                + "get two consecutive rumours from the same hunter.", MUTED));

        rebuildPresetHunters(null);
        rebuildBlockFields(Map.of());
        updateMode();
        installListeners();
    }

    void refresh(Map<Hunter, Rumour> hunterRumours, int level)
    {
        Map<Hunter, Rumour> snapshot = Map.copyOf(hunterRumours);
        SwingUtilities.invokeLater(() ->
        {
            if (level != hunterLevel || !observed.equals(snapshot))
            {
                observed = snapshot;
                hunterLevel = level;
                renderPlan();
            }
        });
    }

    void reloadSelection()
    {
        SwingUtilities.invokeLater(() ->
        {
            syncing = true;
            Mode selectedMode = configManager.getRSProfileConfiguration(GROUP, MODE_KEY, Mode.class);
            mode.setSelectedItem(selectedMode == null ? Mode.PRESET : selectedMode);
            BlocklistPreset selected = configManager.getRSProfileConfiguration(GROUP, PRESET_KEY, BlocklistPreset.class);
            preset.setSelectedItem(selected == null ? BlocklistPreset.ADEPT_CERVUS : selected);
            rebuildPresetHunters(configManager.getRSProfileConfiguration(GROUP, PRESET_HUNTER_KEY, Hunter.class));
            Hunter hunter = configManager.getRSProfileConfiguration(GROUP, SELECTED_HUNTER_KEY, Hunter.class);
            activeHunter.setSelectedItem(hunter == null || hunter == Hunter.NONE ? Hunter.MASTER_WOLF : hunter);
            reloadLibrary(configManager.getRSProfileConfiguration(GROUP, SELECTED_LIST_KEY));
            syncing = false;
            updateMode();
        });
    }

    private void saveSelection()
    {
        if (configManager.getRSProfileKey() == null)
        {
            return;
        }
        configManager.setRSProfileConfiguration(GROUP, MODE_KEY, mode.getSelectedItem());
        if (mode.getSelectedItem() == Mode.PRESET)
        {
            configManager.setRSProfileConfiguration(GROUP, PRESET_KEY, preset.getSelectedItem());
            configManager.setRSProfileConfiguration(GROUP, PRESET_HUNTER_KEY, presetHunter.getSelectedItem());
        }
        else
        {
            configManager.setRSProfileConfiguration(GROUP, SELECTED_HUNTER_KEY, activeHunter.getSelectedItem());
            CustomBlocklist selected = (CustomBlocklist) savedLists.getSelectedItem();
            if (selected == null)
            {
                configManager.unsetRSProfileConfiguration(GROUP, SELECTED_LIST_KEY);
            }
            else
            {
                configManager.setRSProfileConfiguration(GROUP, SELECTED_LIST_KEY, selected.getId());
            }
        }
    }

    private void installListeners()
    {
        mode.addActionListener(event ->
        {
            if (!syncing)
            {
                updateMode();
                saveSelection();
            }
        });
        preset.addActionListener(event ->
        {
            if (!syncing)
            {
                rebuildPresetHunters((Hunter) presetHunter.getSelectedItem());
                updateMode();
                saveSelection();
            }
        });
        presetHunter.addActionListener(event ->
        {
            if (!syncing)
            {
                renderPlan();
                saveSelection();
            }
        });
        activeHunter.addActionListener(event ->
        {
            if (!syncing)
            {
                reloadLibrary(null);
                saveSelection();
            }
        });
        savedLists.addActionListener(event ->
        {
            if (!syncing)
            {
                loadSelectedList();
                saveSelection();
            }
        });
    }

    private void updateMode()
    {
        boolean custom = mode.getSelectedItem() == Mode.CUSTOM;
        presetField.setVisible(!custom);
        presetHunterField.setVisible(!custom && presetHunter.getItemCount() > 1);
        customEditor.setVisible(custom);
        renderPlan();
    }

    private void rebuildPresetHunters(Hunter previous)
    {
        BlocklistPreset selected = (BlocklistPreset) preset.getSelectedItem();
        List<Hunter> hunters = selected.getActiveHunters();
        DefaultComboBoxModel<Hunter> model = new DefaultComboBoxModel<>(hunters.toArray(new Hunter[0]));
        if (previous != null && hunters.contains(previous))
        {
            model.setSelectedItem(previous);
        }
        presetHunter.setModel(model);
    }

    private void reloadLibrary(String selectId)
    {
        Hunter hunter = (Hunter) activeHunter.getSelectedItem();
        DefaultComboBoxModel<CustomBlocklist> model = new DefaultComboBoxModel<>();
        CustomBlocklist selected = null;
        for (CustomBlocklist list : store.list(hunter))
        {
            model.addElement(list);
            if (list.getId().equals(selectId))
            {
                selected = list;
            }
        }
        model.setSelectedItem(selected);
        savedLists.setModel(model);
        loadSelectedList();
    }

    private void loadSelectedList()
    {
        CustomBlocklist selected = (CustomBlocklist) savedLists.getSelectedItem();
        name.setText(selected == null ? "" : selected.getName());
        rebuildBlockFields(selected == null ? Map.of() : selected.getBlocks());
        renderPlan();
    }

    private void rebuildBlockFields(Map<Hunter, Rumour> selections)
    {
        blockFields.removeAll();
        blockChoices.clear();
        Hunter active = (Hunter) activeHunter.getSelectedItem();
        for (Hunter holder : HunterAssignments.getBlockHolders(active))
        {
            JComboBox<RumourChoice> choice = new JComboBox<>();
            choice.addItem(RumourChoice.none());
            for (Rumour rumour : HunterAssignments.getValidBlocks(active, holder))
            {
                choice.addItem(new RumourChoice(rumour));
            }
            if (selections.containsKey(holder))
            {
                choice.setSelectedItem(new RumourChoice(selections.get(holder)));
            }
            choice.addActionListener(event ->
            {
                if (!syncing)
                {
                    removeDuplicateSelection(holder, choice);
                    renderPlan();
                }
            });
            blockChoices.put(holder, choice);
            blockFields.add(field(holder.getCommonName(), choice));
        }
        blockFields.revalidate();
    }

    private JPanel buttonRow()
    {
        JPanel buttons = new JPanel(new GridLayout(0, 2, 4, 4));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        addButton(buttons, "New", event -> newList());
        addButton(buttons, "Save", event -> saveList(false));
        addButton(buttons, "Save copy", event -> saveList(true));
        addButton(buttons, "Delete", event -> deleteList());
        addButton(buttons, "Import", event -> importList());
        addButton(buttons, "Export", event -> exportList());
        return buttons;
    }

    private void newList()
    {
        reloadLibrary(null);
        saveSelection();
    }

    private void saveList(boolean copy)
    {
        try
        {
            CustomBlocklist selected = (CustomBlocklist) savedLists.getSelectedItem();
            String listName = name.getText();
            if (copy && selected != null && selected.getName().equalsIgnoreCase(listName.trim()))
            {
                listName = JOptionPane.showInputDialog(this, "Name the copy", listName + " copy");
                if (listName == null)
                {
                    return;
                }
            }
            CustomBlocklist list = selected == null || copy
                    ? CustomBlocklist.create(listName, (Hunter) activeHunter.getSelectedItem(), selectedBlocks())
                    : selected.edited(listName, selectedBlocks());
            saveAndSelect(list);
        }
        catch (IllegalArgumentException ex)
        {
            showError(ex.getMessage());
        }
    }

    private void saveAndSelect(CustomBlocklist list)
    {
        store.save(list);
        syncing = true;
        activeHunter.setSelectedItem(list.getActiveHunter());
        syncing = false;
        reloadLibrary(list.getId());
        saveSelection();
    }

    private void deleteList()
    {
        CustomBlocklist selected = (CustomBlocklist) savedLists.getSelectedItem();
        if (selected == null)
        {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete '" + selected.getName() + "'?",
                "Delete blocklist", JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION)
        {
            store.delete(selected);
            reloadLibrary(null);
            saveSelection();
        }
    }

    private void exportList()
    {
        CustomBlocklist selected = (CustomBlocklist) savedLists.getSelectedItem();
        if (selected == null || !selected.getName().equals(name.getText().trim())
                || !selected.getBlocks().equals(selectedBlocks()))
        {
            showError("Save your changes before exporting the blocklist.");
            return;
        }
        try
        {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(
                    new StringSelection(store.exportList(selected)), null);
            JOptionPane.showMessageDialog(this, "Copied '" + selected.getName() + "' to the clipboard.");
        }
        catch (IllegalStateException ex)
        {
            showError("The clipboard is busy. Please try again.");
        }
    }

    private void importList()
    {
        JTextArea input = new JTextArea(12, 34);
        input.setLineWrap(true);
        if (JOptionPane.showConfirmDialog(this, new JScrollPane(input),
                "Paste a blocklist", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION)
        {
            return;
        }
        CustomBlocklist imported;
        try
        {
            imported = store.importList(input.getText());
        }
        catch (IllegalArgumentException ex)
        {
            showError(ex.getMessage());
            return;
        }

        StringBuilder preview = new StringBuilder("Active hunter — " + imported.getActiveHunter().getCommonName());
        imported.getBlocks().forEach((hunter, rumour) -> preview.append("\n")
                .append(hunter.getCommonName()).append(" — ").append(rumour.getName()));
        JTextField importName = new JTextField(imported.getName(), 24);
        Object[] fields = { preview.toString(), "Save as", importName };
        while (JOptionPane.showConfirmDialog(this, fields, "Import blocklist",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION)
        {
            try
            {
                saveAndSelect(imported.edited(importName.getText(), imported.getBlocks()));
                return;
            }
            catch (IllegalArgumentException ex)
            {
                showError(ex.getMessage());
            }
        }
    }

    private Map<Hunter, Rumour> selectedBlocks()
    {
        Map<Hunter, Rumour> blocks = new EnumMap<>(Hunter.class);
        for (Map.Entry<Hunter, JComboBox<RumourChoice>> entry : blockChoices.entrySet())
        {
            RumourChoice choice = (RumourChoice) entry.getValue().getSelectedItem();
            if (choice != null && choice.rumour != null)
            {
                blocks.put(entry.getKey(), choice.rumour);
            }
        }
        return blocks;
    }

    private void removeDuplicateSelection(Hunter changedHolder, JComboBox<RumourChoice> changed)
    {
        RumourChoice selected = (RumourChoice) changed.getSelectedItem();
        if (selected == null || selected.rumour == null)
        {
            return;
        }
        syncing = true;
        for (Map.Entry<Hunter, JComboBox<RumourChoice>> entry : blockChoices.entrySet())
        {
            if (entry.getKey() != changedHolder && selected.equals(entry.getValue().getSelectedItem()))
            {
                entry.getValue().setSelectedIndex(0);
            }
        }
        syncing = false;
    }

    private void renderPlan()
    {
        progress.removeAll();
        boolean custom = mode.getSelectedItem() == Mode.CUSTOM;
        BlocklistPreset selected = (BlocklistPreset) preset.getSelectedItem();
        CustomBlocklist list = custom
                ? new CustomBlocklist("preview", "Preview", (Hunter) activeHunter.getSelectedItem(), selectedBlocks())
                : selected.resolve((Hunter) presetHunter.getSelectedItem(), observed);

        if (list.getBlocks().isEmpty())
        {
            nextAction.setText(wrap(blockChoices.isEmpty()
                    ? "Gilman has no other hunters at his tier or below."
                    : "Choose a rumour to block, or open a saved list."));
        }
        else
        {
            BlocklistPlan plan = planner.plan(list, observed);
            int level = list.minimumLevel();
            boolean locked = hunterLevel > 0 && hunterLevel < level;
            nextAction.setText(wrap(locked ? "Locked until Hunter level " + level + "." : plan.getNextAction()));
            progress.add(heading("CURRENT SETUP"));
            for (BlocklistPlan.Row row : plan.getRows())
            {
                progress.add(rowPanel(row));
                progress.add(Box.createVerticalStrut(4));
            }
            String requirements = list.requirements();
            if (!requirements.isEmpty())
            {
                progress.add(text(requirements, MUTED));
                progress.add(Box.createVerticalStrut(4));
            }
        }
        progress.revalidate();
        revalidate();
        repaint();
    }

    private static JPanel rowPanel(BlocklistPlan.Row row)
    {
        JPanel panel = verticalPanel();
        panel.setOpaque(true);
        panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        panel.setBorder(new EmptyBorder(4, 6, 5, 6));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(LEFT_ALIGNMENT);
        header.add(heading(row.getHunter().getCommonName()), BorderLayout.WEST);
        String status;
        switch (row.getStatus())
        {
            case ACTIVE: status = "Active"; break;
            case COMPLETE: status = "Match"; break;
            case CONFLICT: status = "Conflict"; break;
            case NEEDS_REROLL: status = "Reroll"; break;
            default: status = "Check";
        }
        JLabel state = new JLabel(status);
        state.setFont(FontManager.getRunescapeFont());
        state.setForeground(row.getStatus() == BlocklistPlan.Row.Status.COMPLETE ? new Color(129, 199, 144) : GOLD);
        header.add(state, BorderLayout.EAST);
        panel.add(header);
        if (row.getStatus() != BlocklistPlan.Row.Status.ACTIVE)
        {
            panel.add(text("Target  " + row.getDesired().getName(), Color.WHITE));
        }
        panel.add(text("Tracked  " + row.getObserved().getName(), MUTED));
        return panel;
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Blocklist helper", JOptionPane.ERROR_MESSAGE);
    }

    private static JPanel field(String labelText, Component input)
    {
        JPanel field = new JPanel(new BorderLayout(4, 2));
        field.setOpaque(false);
        field.setAlignmentX(LEFT_ALIGNMENT);
        field.setBorder(new EmptyBorder(2, 0, 2, 0));
        JLabel label = new JLabel(labelText);
        label.setLabelFor(input);
        label.setForeground(MUTED);
        label.setFont(FontManager.getRunescapeFont());
        field.add(label, BorderLayout.NORTH);
        field.add(input, BorderLayout.CENTER);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        return field;
    }

    private static JPanel verticalPanel()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(LEFT_ALIGNMENT);
        panel.setOpaque(false);
        return panel;
    }

    private static String wrap(String value)
    {
        return "<html><div style='width: 149px'>" + value + "</div></html>";
    }

    private static JLabel text(String value, Color color)
    {
        JLabel label = new JLabel(wrap(value));
        label.setForeground(color);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setFont(FontManager.getRunescapeFont());
        return label;
    }

    private static JLabel heading(String title)
    {
        JLabel label = new JLabel(title);
        label.setAlignmentX(LEFT_ALIGNMENT);
        label.setForeground(Color.WHITE);
        label.setFont(FontManager.getRunescapeBoldFont().deriveFont(14f));
        return label;
    }

    private static void addButton(JPanel panel, String text, java.awt.event.ActionListener listener)
    {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        panel.add(button);
    }

    private static void setComboRenderer(JComboBox<Hunter> combo)
    {
        combo.setRenderer(new DefaultListCellRenderer()
        {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                           boolean selected, boolean focus)
            {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Hunter)
                {
                    setText(((Hunter) value).getCommonName());
                }
                return this;
            }
        });
    }

    private static final class RumourChoice
    {
        private final Rumour rumour;
        private RumourChoice(Rumour rumour) { this.rumour = rumour; }
        private static RumourChoice none() { return new RumourChoice(null); }
        @Override public String toString() { return rumour == null ? "None" : rumour.getName(); }
        @Override public boolean equals(Object other) {
            return other instanceof RumourChoice && ((RumourChoice) other).rumour == rumour;
        }
        @Override public int hashCode() { return rumour == null ? 0 : rumour.hashCode(); }
    }
}
