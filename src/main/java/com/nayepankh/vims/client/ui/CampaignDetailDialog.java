package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.api.ApiClient;
import com.nayepankh.vims.client.api.Page;
import com.nayepankh.vims.client.model.CampaignDetailResponse;
import com.nayepankh.vims.client.model.CampaignReportResponse;
import com.nayepankh.vims.client.model.CampaignStatus;
import com.nayepankh.vims.client.model.EnrollmentResponse;
import com.nayepankh.vims.client.model.EnrollmentStatus;
import com.nayepankh.vims.client.util.SwingAsync;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Shows one campaign's details, its enrolled volunteers and a report,
 *  and supports enrolling, marking attendance and cancelling. */
public class CampaignDetailDialog extends JDialog {

    private final ApiClient api;
    private final long campaignId;
    private final Consumer<String> status;

    private final JLabel header = new JLabel();
    private final JLabel report = new JLabel();
    private final DefaultTableModel model = new DashboardPanel.ReadOnlyModel(
            new String[]{"Enr.ID", "Volunteer", "Status", "Hours"}, 0);
    private final JTable table = new JTable(model);
    private final List<EnrollmentResponse> rows = new ArrayList<>();

    private CampaignStatus campaignStatus;

    public CampaignDetailDialog(Frame owner, ApiClient api, long campaignId, Consumer<String> status) {
        super(owner, "Campaign Details", true);
        this.api = api;
        this.campaignId = campaignId;
        this.status = status;

        setSize(640, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 8));

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(12, 12, 0, 12));
        header.setFont(header.getFont().deriveFont(Font.BOLD, 15f));
        top.add(header, BorderLayout.NORTH);
        top.add(report, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new EmptyBorder(0, 12, 0, 12));
        add(sp, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 8));
        actions.add(button("Enroll Volunteer", e -> enroll()));
        actions.add(button("Mark Attendance", e -> markAttendance()));
        actions.add(button("Cancel Enrollment", e -> cancelEnrollment()));
        actions.add(button("Refresh", e -> reload()));
        actions.add(button("Close", e -> dispose()));
        add(actions, BorderLayout.SOUTH);

        reload();
    }

    private void reload() {
        status.accept("Loading campaign details…");
        SwingAsync.run(this, () -> api.getCampaign(campaignId), this::renderHeader);
        SwingAsync.run(this, () -> api.getCampaignReport(campaignId), this::renderReport);
        SwingAsync.run(this, () -> api.listCampaignVolunteers(campaignId, 0, 200), this::renderTable);
    }

    private void renderHeader(CampaignDetailResponse c) {
        campaignStatus = c.status;
        header.setText("<html>" + esc(c.title) + " — " + c.type + " — " + c.status
                + "<br>" + (c.location == null ? "" : esc(c.location) + " · ")
                + c.eventDate + " · enrolled " + c.enrolledCount + "/" + c.capacity
                + " (" + c.spotsRemaining + " spots left)</html>");
    }

    private void renderReport(CampaignReportResponse r) {
        report.setText("Registered: " + r.registeredCount
                + "    Attended: " + r.attendedCount
                + "    No-show: " + r.noShowCount
                + "    Total hours: " + r.totalHours);
    }

    private void renderTable(Page<EnrollmentResponse> page) {
        rows.clear();
        model.setRowCount(0);
        if (page.content != null) {
            for (EnrollmentResponse e : page.content) {
                rows.add(e);
                model.addRow(new Object[]{e.id, e.volunteerName, e.status, e.hoursLogged});
            }
        }
        status.accept("Loaded " + rows.size() + " enrollment(s).");
    }

    private EnrollmentResponse selected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an enrollment first.");
            return null;
        }
        return rows.get(table.convertRowIndexToModel(viewRow));
    }

    private void enroll() {
        if (campaignStatus != CampaignStatus.UPCOMING && campaignStatus != CampaignStatus.ACTIVE) {
            JOptionPane.showMessageDialog(this,
                    "Volunteers can only enroll in UPCOMING or ACTIVE campaigns.",
                    "Not allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        EnrollDialog dlg = new EnrollDialog((Frame) getOwner(), api);
        dlg.setVisible(true);
        Long volunteerId = dlg.getSelectedVolunteerId();
        if (volunteerId == null) return;
        status.accept("Enrolling volunteer…");
        SwingAsync.run(this,
                () -> api.createEnrollment(volunteerId, campaignId),
                e -> {
                    status.accept("Enrolled " + e.volunteerName + ".");
                    reload();
                });
    }

    private void markAttendance() {
        EnrollmentResponse e = selected();
        if (e == null) return;

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        javax.swing.JComboBox<EnrollmentStatus> statusBox =
                new javax.swing.JComboBox<>(EnrollmentStatus.values());
        statusBox.setSelectedItem(e.status);
        JSpinner hours = new JSpinner(new SpinnerNumberModel(Math.max(e.hoursLogged, 0), 0, 1000, 1));
        // Hours may only be logged when status is ATTENDED (server rule).
        hours.setEnabled(e.status == EnrollmentStatus.ATTENDED);
        statusBox.addActionListener(ev ->
                hours.setEnabled(statusBox.getSelectedItem() == EnrollmentStatus.ATTENDED));
        panel.add(new JLabel("Status:"));
        panel.add(statusBox);
        panel.add(new JLabel("Hours:"));
        panel.add(hours);

        int ok = JOptionPane.showConfirmDialog(this, panel,
                "Mark Attendance — " + e.volunteerName, JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        EnrollmentStatus newStatus = (EnrollmentStatus) statusBox.getSelectedItem();
        int loggedHours = newStatus == EnrollmentStatus.ATTENDED ? (Integer) hours.getValue() : 0;
        status.accept("Updating attendance…");
        SwingAsync.run(this,
                () -> api.updateAttendance(e.id, newStatus, loggedHours),
                updated -> {
                    status.accept("Updated " + updated.volunteerName + " → " + updated.status + ".");
                    reload();
                });
    }

    private void cancelEnrollment() {
        EnrollmentResponse e = selected();
        if (e == null) return;
        int ok = JOptionPane.showConfirmDialog(this,
                "Cancel " + e.volunteerName + "'s enrollment?\n(This is a soft-cancel.)",
                "Confirm", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        status.accept("Cancelling enrollment…");
        SwingAsync.run(this,
                () -> {
                    api.cancelEnrollment(e.id);
                    return null;
                },
                ignored -> {
                    status.accept("Cancelled " + e.volunteerName + "'s enrollment.");
                    reload();
                });
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static JButton button(String text, java.awt.event.ActionListener l) {
        JButton b = new JButton(text);
        b.addActionListener(l);
        return b;
    }
}
