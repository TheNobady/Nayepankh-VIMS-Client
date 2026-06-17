package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.api.ApiClient;
import com.nayepankh.vims.client.api.Page;
import com.nayepankh.vims.client.model.CampaignResponse;
import com.nayepankh.vims.client.model.CampaignStatus;
import com.nayepankh.vims.client.model.CampaignType;
import com.nayepankh.vims.client.util.SwingAsync;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Browse, filter, create, edit campaigns and change their status. */
public class CampaignsPanel extends JPanel {

    private final ApiClient api;
    private final Consumer<String> status;

    private final JComboBox<Object> statusFilter = new JComboBox<>(prepend("All", CampaignStatus.values()));
    private final JComboBox<Object> typeFilter = new JComboBox<>(prepend("All", CampaignType.values()));
    private final JCheckBox upcomingOnly = new JCheckBox("Upcoming only");

    private final DefaultTableModel model = new DashboardPanel.ReadOnlyModel(
            new String[]{"ID", "Title", "Type", "Event Date", "Capacity", "Status"}, 0);
    private final JTable table = new JTable(model);

    private final List<CampaignResponse> rows = new ArrayList<>();
    private final JLabel pageLabel = new JLabel();
    private int page = 0;
    private int totalPages = 1;
    private static final int SIZE = 20;

    public CampaignsPanel(ApiClient api, Consumer<String> status) {
        this.api = api;
        this.status = status;
        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        add(buildFilterBar(), BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(buildActionBar(), BorderLayout.SOUTH);

        reload();
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        bar.add(new JLabel("Status:"));
        bar.add(statusFilter);
        bar.add(new JLabel("Type:"));
        bar.add(typeFilter);
        bar.add(upcomingOnly);
        JButton apply = new JButton("Apply Filters");
        apply.addActionListener(e -> {
            page = 0;
            reload();
        });
        bar.add(apply);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> {
            statusFilter.setSelectedIndex(0);
            typeFilter.setSelectedIndex(0);
            upcomingOnly.setSelected(false);
            page = 0;
            reload();
        });
        bar.add(clear);
        return bar;
    }

    private JPanel buildActionBar() {
        JPanel south = new JPanel(new BorderLayout());

        JPanel pager = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton prev = new JButton("◀ Prev");
        prev.addActionListener(e -> {
            if (page > 0) {
                page--;
                reload();
            }
        });
        JButton next = new JButton("Next ▶");
        next.addActionListener(e -> {
            if (page < totalPages - 1) {
                page++;
                reload();
            }
        });
        pager.add(prev);
        pager.add(pageLabel);
        pager.add(next);
        south.add(pager, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(button("New", e -> openCreate()));
        actions.add(button("Edit", e -> openEdit()));
        actions.add(button("Change Status", e -> changeStatus()));
        actions.add(button("Open Details", e -> openDetails()));
        south.add(actions, BorderLayout.EAST);

        return south;
    }

    private void reload() {
        status.accept("Loading campaigns…");
        CampaignStatus st = statusFilter.getSelectedItem() instanceof CampaignStatus s ? s : null;
        CampaignType ty = typeFilter.getSelectedItem() instanceof CampaignType t ? t : null;
        boolean up = upcomingOnly.isSelected();
        final int requested = page;
        SwingAsync.run(this,
                () -> api.listCampaigns(requested, SIZE, st, ty, up),
                this::render);
    }

    private void render(Page<CampaignResponse> result) {
        rows.clear();
        model.setRowCount(0);
        if (result.content != null) {
            for (CampaignResponse c : result.content) {
                rows.add(c);
                model.addRow(new Object[]{c.id, c.title, c.type, c.eventDate, c.capacity, c.status});
            }
        }
        page = result.number;
        totalPages = Math.max(result.totalPages, 1);
        pageLabel.setText("Page " + (page + 1) + " of " + totalPages
                + "  (" + result.totalElements + " total)");
        status.accept("Loaded " + rows.size() + " campaign(s).");
    }

    private CampaignResponse selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a campaign first.");
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    private void openCreate() {
        CampaignDialog dlg = new CampaignDialog(owner(), null);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        status.accept("Creating campaign…");
        SwingAsync.run(this,
                () -> api.createCampaign(dlg.titleText(), dlg.typeValue(), dlg.locationText(),
                        dlg.eventDate(), dlg.capacityValue(), dlg.descriptionText()),
                c -> {
                    status.accept("Created campaign #" + c.id + ".");
                    reload();
                });
    }

    private void openEdit() {
        CampaignResponse c = selected();
        if (c == null) return;
        CampaignDialog dlg = new CampaignDialog(owner(), c);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        status.accept("Updating campaign…");
        SwingAsync.run(this,
                () -> api.updateCampaign(c.id, dlg.titleText(), dlg.typeValue(), dlg.locationText(),
                        dlg.eventDate(), dlg.capacityValue(), dlg.descriptionText()),
                updated -> {
                    status.accept("Updated campaign #" + updated.id + ".");
                    reload();
                });
    }

    private void changeStatus() {
        CampaignResponse c = selected();
        if (c == null) return;
        CampaignStatus chosen = (CampaignStatus) JOptionPane.showInputDialog(this,
                "New status for \"" + c.title + "\":", "Change Status",
                JOptionPane.QUESTION_MESSAGE, null, CampaignStatus.values(), c.status);
        if (chosen == null || chosen == c.status) return;
        status.accept("Updating status…");
        SwingAsync.run(this,
                () -> api.updateCampaignStatus(c.id, chosen),
                updated -> {
                    status.accept("\"" + updated.title + "\" is now " + updated.status + ".");
                    reload();
                });
    }

    private void openDetails() {
        CampaignResponse c = selected();
        if (c == null) return;
        new CampaignDetailDialog(owner(), api, c.id, status).setVisible(true);
        reload();
    }

    private java.awt.Frame owner() {
        return (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
    }

    private static Object[] prepend(String first, Object[] rest) {
        Object[] out = new Object[rest.length + 1];
        out[0] = first;
        System.arraycopy(rest, 0, out, 1, rest.length);
        return out;
    }

    private static JButton button(String text, java.awt.event.ActionListener l) {
        JButton b = new JButton(text);
        b.addActionListener(l);
        return b;
    }
}
