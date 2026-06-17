package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.model.CampaignResponse;
import com.nayepankh.vims.client.model.CampaignType;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

/** Modal create/edit form for a campaign. */
public class CampaignDialog extends JDialog {

    private final JTextField titleField = new JTextField(24);
    private final JComboBox<CampaignType> typeField = new JComboBox<>(CampaignType.values());
    private final JTextField locationField = new JTextField(24);
    private final JSpinner dateSpinner = new JSpinner(new SpinnerDateModel());
    private final JSpinner capacitySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1));
    private final JTextField descriptionField = new JTextField(24);

    private final boolean creating;
    private boolean confirmed = false;

    public CampaignDialog(Frame owner, CampaignResponse existing) {
        super(owner, existing == null ? "New Campaign" : "Edit Campaign", true);
        this.creating = existing == null;

        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 16, 8, 16));
        addRow(form, 0, "Title *", titleField);
        addRow(form, 1, "Type *", typeField);
        addRow(form, 2, "Location", locationField);
        addRow(form, 3, "Event Date *", dateSpinner);
        addRow(form, 4, "Capacity", capacitySpinner);
        addRow(form, 5, "Description", descriptionField);

        if (existing != null) {
            titleField.setText(existing.title);
            typeField.setSelectedItem(existing.type);
            locationField.setText(existing.location);
            if (existing.eventDate != null) {
                dateSpinner.setValue(toDate(existing.eventDate));
            }
            capacitySpinner.setValue(existing.capacity);
            descriptionField.setText(existing.description);
        } else {
            dateSpinner.setValue(toDate(LocalDate.now()));
        }

        JButton save = new JButton("Save");
        save.addActionListener(e -> onSave());
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel();
        buttons.add(save);
        buttons.add(cancel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(save);
        pack();
        setLocationRelativeTo(owner);
    }

    private void onSave() {
        if (titleField.getText().isBlank()) {
            warn("Title is required.");
            return;
        }
        // On create the backend enforces @FutureOrPresent; reject past dates early.
        if (creating && eventDate().isBefore(LocalDate.now())) {
            warn("Event date must be today or in the future.");
            return;
        }
        confirmed = true;
        dispose();
    }

    private void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation", JOptionPane.WARNING_MESSAGE);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public String titleText() {
        return titleField.getText().trim();
    }

    public CampaignType typeValue() {
        return (CampaignType) typeField.getSelectedItem();
    }

    public String locationText() {
        return blankToNull(locationField.getText());
    }

    public LocalDate eventDate() {
        Date d = (Date) dateSpinner.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public int capacityValue() {
        return (Integer) capacitySpinner.getValue();
    }

    public String descriptionText() {
        return blankToNull(descriptionField.getText());
    }

    private static Date toDate(LocalDate date) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(date.getYear(), date.getMonthValue() - 1, date.getDayOfMonth());
        return cal.getTime();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private static void addRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.gridx = 0;
        c.gridy = row;
        c.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.anchor = GridBagConstraints.LINE_START;
        panel.add(field, c);
    }
}
