package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.api.ApiClient;
import com.nayepankh.vims.client.model.DashboardResponse;
import com.nayepankh.vims.client.util.SwingAsync;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.function.Consumer;

/** Shows aggregate stats from GET /dashboard/summary. */
public class DashboardPanel extends JPanel {

    private final ApiClient api;
    private final Consumer<String> status;

    private final JLabel activeVolunteers = bigValue();
    private final JLabel upcomingCampaigns = bigValue();
    private final JLabel totalHours = bigValue();
    private final JLabel fillRate = bigValue();
    private final DefaultTableModel topModel =
            new ReadOnlyModel(new String[]{"Volunteer", "Hours"}, 0);

    public DashboardPanel(ApiClient api, Consumer<String> status) {
        this.api = api;
        this.status = status;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.add(card("Active Volunteers", activeVolunteers));
        cards.add(card("Upcoming Campaigns", upcomingCampaigns));
        cards.add(card("Total Hours Logged", totalHours));
        cards.add(card("Avg Fill Rate", fillRate));
        add(cards, BorderLayout.NORTH);

        JTable table = new JTable(topModel);
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setBorder(new EmptyBorder(16, 0, 0, 0));
        JLabel heading = new JLabel("Top Volunteers");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 14f));
        center.add(heading, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> reload());
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(new EmptyBorder(12, 0, 0, 0));
        south.add(refresh, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);

        reload();
    }

    private void reload() {
        status.accept("Loading dashboard…");
        SwingAsync.run(this, api::getDashboard, this::render);
    }

    private void render(DashboardResponse d) {
        activeVolunteers.setText(String.valueOf(d.activeVolunteerCount));
        upcomingCampaigns.setText(String.valueOf(d.upcomingCampaignCount));
        totalHours.setText(String.valueOf(d.totalHoursLogged));
        fillRate.setText(String.format("%.0f%%", d.averageFillRate * 100));
        topModel.setRowCount(0);
        if (d.topVolunteers != null) {
            for (DashboardResponse.TopVolunteer t : d.topVolunteers) {
                topModel.addRow(new Object[]{t.name, t.totalHours});
            }
        }
        status.accept("Dashboard updated.");
    }

    private static JLabel bigValue() {
        JLabel l = new JLabel("—");
        l.setFont(l.getFont().deriveFont(Font.BOLD, 28f));
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    private static JPanel card(String title, JLabel value) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0xD0D0D0)),
                new EmptyBorder(16, 12, 16, 12)));
        p.setPreferredSize(new Dimension(180, 90));
        JLabel caption = new JLabel(title);
        caption.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(value);
        p.add(Box.createVerticalStrut(6));
        p.add(caption);
        return p;
    }

    /** A table model whose cells cannot be edited. */
    static class ReadOnlyModel extends DefaultTableModel {
        ReadOnlyModel(Object[] columns, int rows) {
            super(columns, rows);
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    }
}
