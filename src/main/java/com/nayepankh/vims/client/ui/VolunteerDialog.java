package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.model.VolunteerResponse;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Modal create/edit form for a volunteer. */
public class VolunteerDialog extends JDialog {

    private final JTextField nameField = new JTextField(24);
    private final JTextField emailField = new JTextField(24);
    private final JTextField phoneField = new JTextField(24);
    private final JTextField cityField = new JTextField(24);
    private final JTextField skillsField = new JTextField(24);
    private boolean confirmed = false;

    public VolunteerDialog(Frame owner, VolunteerResponse existing) {
        super(owner, existing == null ? "New Volunteer" : "Edit Volunteer", true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 16, 8, 16));
        addRow(form, 0, "Name *", nameField);
        addRow(form, 1, "Email *", emailField);
        addRow(form, 2, "Phone", phoneField);
        addRow(form, 3, "City", cityField);
        addRow(form, 4, "Skills", skillsField);

        if (existing != null) {
            nameField.setText(existing.name);
            emailField.setText(existing.email);
            phoneField.setText(existing.phone);
            cityField.setText(existing.city);
            skillsField.setText(existing.skills);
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
        // Client-side checks mirror the server's @NotBlank / @Email constraints;
        // the server still validates and may return field errors.
        if (nameField.getText().isBlank()) {
            warn("Name is required.");
            return;
        }
        String email = emailField.getText().trim();
        if (email.isBlank() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            warn("A valid email address is required.");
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

    public String nameText() {
        return nameField.getText().trim();
    }

    public String emailText() {
        return emailField.getText().trim();
    }

    public String phoneText() {
        return blankToNull(phoneField.getText());
    }

    public String cityText() {
        return blankToNull(cityField.getText());
    }

    public String skillsText() {
        return blankToNull(skillsField.getText());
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
