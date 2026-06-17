package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.api.ApiClient;
import com.nayepankh.vims.client.api.Page;
import com.nayepankh.vims.client.model.VolunteerResponse;
import com.nayepankh.vims.client.model.VolunteerStatus;
import com.nayepankh.vims.client.util.SwingAsync;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;

/** Lets the user pick an ACTIVE volunteer to enroll in a campaign. */
public class EnrollDialog extends JDialog {

    private final JComboBox<VolunteerResponse> volunteerBox = new JComboBox<>();
    private Long selectedVolunteerId;

    public EnrollDialog(Frame owner, ApiClient api) {
        super(owner, "Enroll Volunteer", true);

        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setBorder(new EmptyBorder(16, 16, 8, 16));
        center.add(new JLabel("Active volunteer:"), BorderLayout.NORTH);
        center.add(volunteerBox, BorderLayout.CENTER);

        JButton enroll = new JButton("Enroll");
        enroll.setEnabled(false);
        enroll.addActionListener(e -> {
            VolunteerResponse v = (VolunteerResponse) volunteerBox.getSelectedItem();
            if (v != null) {
                selectedVolunteerId = v.id;
                dispose();
            }
        });
        JButton cancel = new JButton("Cancel");
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(enroll);
        buttons.add(cancel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(center, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        setSize(360, 160);
        setLocationRelativeTo(owner);

        // Load active volunteers (first 200) into the picker.
        SwingAsync.run(this,
                () -> api.listVolunteers(0, 200, null, null, VolunteerStatus.ACTIVE),
                (Page<VolunteerResponse> page) -> {
                    DefaultComboBoxModel<VolunteerResponse> m = new DefaultComboBoxModel<>();
                    if (page.content != null) {
                        page.content.forEach(m::addElement);
                    }
                    volunteerBox.setModel(m);
                    enroll.setEnabled(m.getSize() > 0);
                });
    }

    /** @return the chosen volunteer id, or null if cancelled. */
    public Long getSelectedVolunteerId() {
        return selectedVolunteerId;
    }
}
