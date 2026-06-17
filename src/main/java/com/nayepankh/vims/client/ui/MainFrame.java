package com.nayepankh.vims.client.ui;

import com.nayepankh.vims.client.api.ApiClient;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;

/** Top-level window holding the Dashboard, Volunteers and Campaigns tabs. */
public class MainFrame extends JFrame {

    private final JLabel statusBar = new JLabel(" ");

    public MainFrame() {
        super("NayePankh VIMS — Staff Console");
        ApiClient api = new ApiClient();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", new DashboardPanel(api, this::setStatus));
        tabs.addTab("Volunteers", new VolunteersPanel(api, this::setStatus));
        tabs.addTab("Campaigns", new CampaignsPanel(api, this::setStatus));
        add(tabs, BorderLayout.CENTER);

        statusBar.setBorder(new EmptyBorder(4, 10, 4, 10));
        add(statusBar, BorderLayout.SOUTH);

        setStatus("Connected to " + api.getBaseUrl());
    }

    public void setStatus(String text) {
        statusBar.setText(text == null ? " " : text);
    }
}
