package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.api.ApiClient;
import com.nayepankh.vims.client.api.Page;
import com.nayepankh.vims.client.model.VolunteerResponse;
import com.nayepankh.vims.client.model.VolunteerStatus;
import com.nayepankh.vims.client.model.VolunteerSummaryResponse;
import com.nayepankh.vims.client.util.SwingAsync;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Browse, filter, create, edit and (de)activate volunteers. */
public class VolunteersPanel extends JPanel {

    private final ApiClient api;
    private final Consumer<String> status;

    private final JTextField cityFilter = new JTextField(10);
    private final JTextField skillFilter = new JTextField(10);
    private final JComboBox<String> statusFilter =
            new JComboBox<>(new String[]{"All", "ACTIVE", "INACTIVE"});

    private final DefaultTableModel model = new DashboardPanel.ReadOnlyModel(
            new String[]{"ID", "Name", "Email", "City", "Skills", "Status"}, 0);
    private final JTable table = new JTable(model);

    private final List<VolunteerResponse> rows = new ArrayList<>();
    private final JLabel pageLabel = new JLabel();
    private int page = 0;
    private int totalPages = 1;
    private static final int SIZE = 20;

    public VolunteersPanel(ApiClient api, Consumer<String> status) {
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
        bar.add(new JLabel("City:"));
        bar.add(cityFilter);
        bar.add(new JLabel("Skill:"));
        bar.add(skillFilter);
        bar.add(new JLabel("Status:"));
        bar.add(statusFilter);
        JButton apply = new JButton("Apply Filters");
        apply.addActionListener(e -> {
            page = 0;
            reload();
        });
        bar.add(apply);
        JButton clear = new JButton("Clear");
        clear.addActionListener(e -> {
            cityFilter.setText("");
            skillFilter.setText("");
            statusFilter.setSelectedIndex(0);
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
        actions.add(button("Toggle Status", e -> toggleStatus()));
        actions.add(button("View Summary", e -> viewSummary()));
        south.add(actions, BorderLayout.EAST);

        return south;
    }

    private void reload() {
        status.accept("Loading volunteers…");
        VolunteerStatus st = statusFilter.getSelectedIndex() == 0
                ? null : VolunteerStatus.valueOf((String) statusFilter.getSelectedItem());
        final int requested = page;
        SwingAsync.run(this,
                () -> api.listVolunteers(requested, SIZE,
                        cityFilter.getText(), skillFilter.getText(), st),
                this::render);
    }

    private void render(Page<VolunteerResponse> result) {
        rows.clear();
        model.setRowCount(0);
        if (result.content != null) {
            for (VolunteerResponse v : result.content) {
                rows.add(v);
                model.addRow(new Object[]{v.id, v.name, v.email, v.city, v.skills, v.status});
            }
        }
        page = result.number;
        totalPages = Math.max(result.totalPages, 1);
        pageLabel.setText("Page " + (page + 1) + " of " + totalPages
                + "  (" + result.totalElements + " total)");
        status.accept("Loaded " + rows.size() + " volunteer(s).");
    }

    private VolunteerResponse selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a volunteer first.");
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    private void openCreate() {
        VolunteerDialog dlg = new VolunteerDialog(owner(), null);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        status.accept("Creating volunteer…");
        SwingAsync.run(this,
                () -> api.createVolunteer(dlg.nameText(), dlg.emailText(), dlg.phoneText(),
                        dlg.cityText(), dlg.skillsText()),
                v -> {
                    status.accept("Created volunteer #" + v.id + ".");
                    reload();
                });
    }

    private void openEdit() {
        VolunteerResponse v = selected();
        if (v == null) return;
        VolunteerDialog dlg = new VolunteerDialog(owner(), v);
        dlg.setVisible(true);
        if (!dlg.isConfirmed()) return;
        status.accept("Updating volunteer…");
        SwingAsync.run(this,
                () -> api.updateVolunteer(v.id, dlg.nameText(), dlg.emailText(), dlg.phoneText(),
                        dlg.cityText(), dlg.skillsText()),
                updated -> {
                    status.accept("Updated volunteer #" + updated.id + ".");
                    reload();
                });
    }

    private void toggleStatus() {
        VolunteerResponse v = selected();
        if (v == null) return;
        VolunteerStatus target = v.status == VolunteerStatus.ACTIVE
                ? VolunteerStatus.INACTIVE : VolunteerStatus.ACTIVE;
        int ok = JOptionPane.showConfirmDialog(this,
                "Set " + v.name + " to " + target + "?\n"
                        + "(Volunteers are never deleted — deactivation is the soft-delete.)",
                "Confirm", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        status.accept("Updating status…");
        SwingAsync.run(this,
                () -> api.updateVolunteerStatus(v.id, target),
                updated -> {
                    status.accept(updated.name + " is now " + updated.status + ".");
                    reload();
                });
    }

    private void viewSummary() {
        VolunteerResponse v = selected();
        if (v == null) return;
        status.accept("Loading summary…");
        SwingAsync.run(this,
                () -> api.getVolunteerSummary(v.id),
                this::showSummary);
    }

    private void showSummary(VolunteerSummaryResponse s) {
        String msg = s.name + "\n\n"
                + "Total hours:        " + s.totalHours + "\n"
                + "Campaigns joined:   " + s.campaignsJoined + "\n"
                + "Campaigns attended: " + s.campaignsAttended;
        JOptionPane.showMessageDialog(this, msg, "Volunteer Summary",
                JOptionPane.INFORMATION_MESSAGE);
        status.accept("Showing summary for " + s.name + ".");
    }

    private java.awt.Frame owner() {
        return (java.awt.Frame) javax.swing.SwingUtilities.getWindowAncestor(this);
    }

    private static JButton button(String text, java.awt.event.ActionListener l) {
        JButton b = new JButton(text);
        b.addActionListener(l);
        return b;
    }
}
