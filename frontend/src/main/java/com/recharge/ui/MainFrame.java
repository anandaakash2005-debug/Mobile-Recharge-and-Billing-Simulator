package com.recharge.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.recharge.api.ApiClient;

/** Main window. Run this class to start the application. */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("Mobile Recharge and Billing Simulator");

        ApiClient api = new ApiClient();
        RechargePanel rechargePanel = new RechargePanel(api);
        HistoryPanel historyPanel = new HistoryPanel(api);

        JLabel header = new JLabel("Mobile Recharge and Billing Simulator", SwingConstants.CENTER);
        header.setOpaque(true);
        header.setBackground(new Color(25, 118, 210));   // blue
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("New Recharge", rechargePanel);
        tabs.addTab("Transaction History", historyPanel);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == historyPanel) {
                historyPanel.refresh();
            }
        });

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(850, 700);
        setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // default look and feel is fine
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
