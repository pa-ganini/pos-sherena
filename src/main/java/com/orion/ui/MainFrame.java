/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui;

import com.orion.ui.panels.*;
import org.springframework.stereotype.Component;
import javax.swing.*;
import java.awt.*;
/**
 *
 * @author Aksara
 */
@Component
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    // Menyuntikkan semua halaman dari anggota tim
    public MainFrame(
            DashboardPanel dashboardPanel,
            KasirPanel kasirPanel,
            ProductPanel productPanel,
            CategoryPanel categoryPanel,
            TransactionPanel transactionPanel,
            ReportPanel reportPanel,
            SettingPanel settingPanel) {

        setTitle("POS Sherena - Sistem Kasir Toko ATK");
        setSize(1200, 720);
        setMinimumSize(new Dimension(1024, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 1. SIDEBAR KIRI
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(new Color(18, 43, 41)); // Warna hijau gelap elegan seperti referensi
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        JLabel brandLabel = new JLabel("POS Sherena");
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        brandLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        sidebar.add(brandLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 32)));

        // Daftarkan halaman ke CardLayout
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(kasirPanel, "KASIR");
        contentPanel.add(productPanel, "PRODUCTS");
        contentPanel.add(categoryPanel, "CATEGORIES");
        contentPanel.add(transactionPanel, "TRANSACTIONS");
        contentPanel.add(reportPanel, "REPORTS");
        contentPanel.add(settingPanel, "SETTINGS");

        // Tambahkan tombol navigasi menu
        sidebar.add(createMenuButton("Dashboard", "DASHBOARD"));
        sidebar.add(createMenuButton("Kasir (POS)", "KASIR"));
        sidebar.add(createMenuButton("Products", "PRODUCTS"));
        sidebar.add(createMenuButton("Categories", "CATEGORIES"));
        sidebar.add(createMenuButton("Transactions", "TRANSACTIONS"));
        sidebar.add(createMenuButton("Reports", "REPORTS"));
        sidebar.add(createMenuButton("Settings", "SETTINGS"));

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private JButton createMenuButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        btn.setForeground(new Color(220, 230, 229));
        btn.setBackground(new Color(18, 43, 41));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addActionListener(e -> cardLayout.show(contentPanel, cardName));
        return btn;
    }
}
