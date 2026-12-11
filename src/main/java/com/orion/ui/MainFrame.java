package com.orion.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.Product;
import com.orion.entity.User;
import com.orion.repository.ProductRepository;
import com.orion.service.AuthService;
import com.orion.ui.panels.*;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final AuthService authService;
    private final ProductRepository productRepository;
    private final ApplicationContext context;

    // Navigasi & State Menu Aktif
    private final Map<String, NavItemButton> menuButtons = new LinkedHashMap<>();
    private String activeCard = "DASHBOARD";

    // Komponen Top Bar Dinamis
    private JLabel lblPageTitle;
    private JLabel lblPageSubtitle;
    private JLabel lblUserName;
    private JLabel lblUserRole;
    private JButton btnNotif;
    private int lowStockCount = 0;

    // Palet Warna Modern sesuai Referensi
    private static final Color SIDEBAR_TOP = new Color(16, 78, 128);
    private static final Color SIDEBAR_BOTTOM = new Color(25, 118, 158);
    private static final Color ACTIVE_TEXT = new Color(16, 78, 128);
    private static final Color PAGE_BG = new Color(243, 246, 250);

    public MainFrame(
            DashboardPanel dashboardPanel,
            KasirPanel kasirPanel,
            ProductPanel productPanel,
            CategoryPanel categoryPanel,
            TransactionPanel transactionPanel,
            ReportPanel reportPanel,
            SettingPanel settingPanel,
            AuthService authService,
            ProductRepository productRepository,
            ApplicationContext context) {

        this.authService = authService;
        this.productRepository = productRepository;
        this.context = context;

        setTitle("POS Sherena - Sistem Kasir Toko ATK");
        setSize(1280, 760);
        setMinimumSize(new Dimension(1060, 680));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(PAGE_BG);

        // ==========================================
        // 1. SIDEBAR KIRI (GRADING + CURVE MODERN)
        // ==========================================
        JPanel sidebar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Background gradien utama sidebar
                GradientPaint gp = new GradientPaint(0, 0, SIDEBAR_TOP, w, h, SIDEBAR_BOTTOM);
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                // Aksen lengkungan gelombang halus di bagian bawah sidebar
                g2.setColor(new Color(11, 56, 94, 150));
                GeneralPath wave = new GeneralPath();
                wave.moveTo(0, h * 0.62);
                wave.curveTo(w * 0.45, h * 0.58, w * 0.85, h * 0.78, w, h * 0.90);
                wave.lineTo(w, h);
                wave.lineTo(0, h);
                wave.closePath();
                g2.fill(wave);

                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        // Logo & Brand Header
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandPanel.setOpaque(false);
        brandPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        brandPanel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel brandIcon = new JLabel(new VectorIcon("BAG", 24, Color.WHITE));
        JLabel brandLabel = new JLabel("POS SHERENA");
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));

        brandPanel.add(brandIcon);
        brandPanel.add(brandLabel);
        sidebar.add(brandPanel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));

        // Daftarkan semua panel yang sudah ada ke CardLayout
        contentPanel.setOpaque(false);
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(kasirPanel, "KASIR");
        contentPanel.add(productPanel, "PRODUCTS");
        contentPanel.add(categoryPanel, "CATEGORIES");
        contentPanel.add(transactionPanel, "TRANSACTIONS");
        contentPanel.add(reportPanel, "REPORTS");
        contentPanel.add(settingPanel, "SETTINGS");

        // Tambahkan Menu Navigasi (Disesuaikan dengan panel yang ada)
        addNavMenu(sidebar, "Dashboard", "DASHBOARD", "HOME", "Ringkasan aktivitas & penjualan toko");
        addNavMenu(sidebar, "Kasir (POS)", "KASIR", "CART", "Transaksi penjualan kasir cepat");
        addNavMenu(sidebar, "Products", "PRODUCTS", "BOX", "Kelola stok dan harga barang");
        addNavMenu(sidebar, "Categories", "CATEGORIES", "TAG", "Pengelompokan kategori barang ATK");
        addNavMenu(sidebar, "Transactions", "TRANSACTIONS", "RECEIPT", "Riwayat nota dan detail transaksi");
        addNavMenu(sidebar, "Reports", "REPORTS", "CHART", "Laporan penjualan dan ekspor PDF");
        addNavMenu(sidebar, "Settings", "SETTINGS", "GEAR", "Profil toko & pengaturan akun login");

        sidebar.add(Box.createVerticalGlue());

        // Kartu Info Toko Kecil di Bagian Bawah Sidebar
        JPanel storeInfoBox = new JPanel();
        storeInfoBox.setOpaque(false);
        storeInfoBox.setLayout(new BoxLayout(storeInfoBox, BoxLayout.Y_AXIS));
        storeInfoBox.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        storeInfoBox.setBorder(BorderFactory.createEmptyBorder(0, 10, 12, 10));

        JLabel lblAppVersion = new JLabel("POS Sherena Desktop");
        lblAppVersion.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblAppVersion.setForeground(new Color(225, 240, 252));

        JLabel lblVersionSub = new JLabel("v1.0.0 • Toko ATK");
        lblVersionSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersionSub.setForeground(new Color(180, 215, 240));

        storeInfoBox.add(lblAppVersion);
        storeInfoBox.add(Box.createVerticalStrut(2));
        storeInfoBox.add(lblVersionSub);
        sidebar.add(storeInfoBox);

        // Tombol Keluar (Logout)
        NavItemButton btnLogout = new NavItemButton("Keluar", "LOGOUT");
        btnLogout.addActionListener(e -> prosesLogout());
        sidebar.add(btnLogout);

        // ==========================================
        // 2. AREA KANAN (TOP BAR + KONTEN PANEL)
        // ==========================================
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(PAGE_BG);

        JPanel topBar = createTopBar();
        rightContainer.add(topBar, BorderLayout.NORTH);

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(PAGE_BG);
        contentWrapper.setBorder(BorderFactory.createEmptyBorder(8, 22, 22, 22));
        contentWrapper.add(contentPanel, BorderLayout.CENTER);
        rightContainer.add(contentWrapper, BorderLayout.CENTER);

        add(sidebar, BorderLayout.WEST);
        add(rightContainer, BorderLayout.CENTER);

        // Set menu awal aktif & muat info user/notifikasi
        switchMenu("DASHBOARD", "Dashboard", "Selamat datang di POS Sherena");
        refreshHeaderInfo();
    }

    private void addNavMenu(JPanel sidebar, String label, String cardName, String iconType, String subtitle) {
        NavItemButton btn = new NavItemButton(label, iconType);
        btn.addActionListener(e -> switchMenu(cardName, label, subtitle));
        menuButtons.put(cardName, btn);
        sidebar.add(btn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
    }

    private void switchMenu(String cardName, String title, String subtitle) {
        this.activeCard = cardName;
        cardLayout.show(contentPanel, cardName);

        if (lblPageTitle != null) lblPageTitle.setText(title);
        if (lblPageSubtitle != null) lblPageSubtitle.setText(subtitle);

        for (Map.Entry<String, NavItemButton> entry : menuButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(cardName));
        }
        refreshHeaderInfo();
    }

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout(16, 0));
        topBar.setBackground(PAGE_BG);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 10, 24));

        // Kiri: Judul Halaman & Subjudul
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        lblPageTitle = new JLabel("Dashboard");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblPageTitle.setForeground(new Color(24, 34, 48));

        lblPageSubtitle = new JLabel("Selamat datang di POS Sherena");
        lblPageSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPageSubtitle.setForeground(new Color(115, 128, 145));

        titleBox.add(lblPageTitle);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(lblPageSubtitle);
        topBar.add(titleBox, BorderLayout.WEST);

        // Tengah: Search Bar Navigasi Cepat
        JPanel searchWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        searchWrapper.setOpaque(false);

        JTextField txtSearchMenu = new JTextField();
        txtSearchMenu.setPreferredSize(new Dimension(320, 38));
        txtSearchMenu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearchMenu.setBackground(Color.WHITE);
        txtSearchMenu.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari menu... (misal: kasir, produk, laporan)");
        txtSearchMenu.putClientProperty(FlatClientProperties.STYLE, "arc: 999; borderColor: #E2E8F0; margin: 0,16,0,16;");
        txtSearchMenu.addActionListener(e -> {
            String q = txtSearchMenu.getText().trim().toLowerCase();
            if (q.contains("dash")) switchMenu("DASHBOARD", "Dashboard", "Ringkasan aktivitas & penjualan toko");
            else if (q.contains("kasir") || q.contains("pos")) switchMenu("KASIR", "Kasir (POS)", "Transaksi penjualan kasir cepat");
            else if (q.contains("prod") || q.contains("barang") || q.contains("stok")) switchMenu("PRODUCTS", "Products", "Kelola stok dan harga barang");
            else if (q.contains("kat") || q.contains("cat")) switchMenu("CATEGORIES", "Categories", "Pengelompokan kategori barang ATK");
            else if (q.contains("tran") || q.contains("riwayat")) switchMenu("TRANSACTIONS", "Transactions", "Riwayat nota dan detail transaksi");
            else if (q.contains("lap") || q.contains("rep")) switchMenu("REPORTS", "Reports", "Laporan penjualan dan ekspor PDF");
            else if (q.contains("set") || q.contains("akun") || q.contains("pengaturan")) switchMenu("SETTINGS", "Settings", "Profil toko & pengaturan akun login");
            txtSearchMenu.setText("");
        });
        searchWrapper.add(txtSearchMenu);
        topBar.add(searchWrapper, BorderLayout.CENTER);

        // Kanan: Notifikasi Stok Menipis, Shortcut Settings, & Profil User
        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 2));
        rightActions.setOpaque(false);

        // Tombol Lonceng Notifikasi Stok Menipis
        btnNotif = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (lowStockCount > 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(239, 68, 68));
                    g2.fillOval(getWidth() - 13, 7, 8, 8);
                    g2.dispose();
                }
            }
        };
        btnNotif.setIcon(new VectorIcon("BELL", 18, new Color(71, 85, 105)));
        btnNotif.setPreferredSize(new Dimension(38, 38));
        btnNotif.setBackground(Color.WHITE);
        btnNotif.setFocusPainted(false);
        btnNotif.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNotif.setToolTipText("Notifikasi Stok Menipis");
        btnNotif.putClientProperty(FlatClientProperties.STYLE, "arc: 999; borderColor: #E2E8F0;");
        btnNotif.addActionListener(e -> tampilkanNotifikasiStok());

        // Tombol Shortcut Gear Pengaturan
        JButton btnQuickSetting = new JButton(new VectorIcon("GEAR", 18, new Color(71, 85, 105)));
        btnQuickSetting.setPreferredSize(new Dimension(38, 38));
        btnQuickSetting.setBackground(Color.WHITE);
        btnQuickSetting.setFocusPainted(false);
        btnQuickSetting.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuickSetting.setToolTipText("Pengaturan Toko & Akun");
        btnQuickSetting.putClientProperty(FlatClientProperties.STYLE, "arc: 999; borderColor: #E2E8F0;");
        btnQuickSetting.addActionListener(e -> switchMenu("SETTINGS", "Settings", "Profil toko & pengaturan akun login"));

        // Badge Profil User
        JPanel profileBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        profileBadge.setBackground(Color.WHITE);
        profileBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1, true),
                BorderFactory.createEmptyBorder(2, 8, 2, 12)
        ));
        profileBadge.setCursor(new Cursor(Cursor.HAND_CURSOR));
        profileBadge.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                switchMenu("SETTINGS", "Settings", "Profil toko & pengaturan akun login");
            }
        });

        JLabel avatar = new JLabel(new VectorIcon("USER", 20, SIDEBAR_TOP));
        JPanel userText = new JPanel();
        userText.setOpaque(false);
        userText.setLayout(new BoxLayout(userText, BoxLayout.Y_AXIS));

        lblUserName = new JLabel("Administrator");
        lblUserName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUserName.setForeground(new Color(30, 41, 59));

        lblUserRole = new JLabel("Admin Toko");
        lblUserRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUserRole.setForeground(new Color(100, 116, 139));

        userText.add(lblUserName);
        userText.add(lblUserRole);
        profileBadge.add(avatar);
        profileBadge.add(userText);

        rightActions.add(btnNotif);
        rightActions.add(btnQuickSetting);
        rightActions.add(profileBadge);

        topBar.add(rightActions, BorderLayout.EAST);
        return topBar;
    }

    public void refreshHeaderInfo() {
        User current = authService.getCurrentUser();
        if (current != null && lblUserName != null) {
            lblUserName.setText(current.getNama() != null ? current.getNama() : current.getUsername());
            lblUserRole.setText("@" + current.getUsername());
        }

        try {
            List<Product> lowStocks = productRepository.findAll().stream()
                    .filter(p -> p.getStok() != null && p.getStokMinimum() != null && p.getStok() <= p.getStokMinimum())
                    .toList();
            lowStockCount = lowStocks.size();
            if (btnNotif != null) {
                btnNotif.setToolTipText(lowStockCount > 0
                        ? lowStockCount + " produk stok menipis!"
                        : "Semua stok produk aman");
                btnNotif.repaint();
            }
        } catch (Exception ignored) {
        }
    }

    private void tampilkanNotifikasiStok() {
        List<Product> lowStocks = productRepository.findAll().stream()
                .filter(p -> p.getStok() != null && p.getStokMinimum() != null && p.getStok() <= p.getStokMinimum())
                .toList();

        if (lowStocks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua stok barang dalam kondisi aman.", "Info Stok", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder("Produk dengan stok menipis / habis:\n\n");
        for (Product p : lowStocks) {
            sb.append("• ").append(p.getNamaBarang())
              .append(" (Sisa: ").append(p.getStok()).append(" ").append(p.getSatuan()).append(")\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Peringatan Restock (" + lowStocks.size() + " Item)", JOptionPane.WARNING_MESSAGE);
    }

    private void prosesLogout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar dari aplikasi?",
                "Konfirmasi Keluar",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            this.dispose();
            LoginFrame loginFrame = context.getBean(LoginFrame.class);
            loginFrame.setVisible(true);
        }
    }

    @Override
    public void setVisible(boolean b) {
        if (b) {
            refreshHeaderInfo();
        }
        super.setVisible(b);
    }

    // ==========================================
    // CUSTOM BUTTON SIDEBAR (PILL AKTIF PUTIH)
    // ==========================================
    private static class NavItemButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;
        private final String iconType;

        public NavItemButton(String text, String iconType) {
            super(text);
            this.iconType = iconType;
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(210, 42));
            setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(new Color(235, 245, 255));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEFT);
            setIconTextGap(12);
            setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            updateStyle();

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            updateStyle();
            repaint();
        }

        private void updateStyle() {
            if (active) {
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setForeground(ACTIVE_TEXT);
                setIcon(new VectorIcon(iconType, 17, ACTIVE_TEXT));
            } else {
                setFont(new Font("Segoe UI", Font.PLAIN, 14));
                setForeground(new Color(235, 245, 255));
                setIcon(new VectorIcon(iconType, 17, new Color(235, 245, 255)));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (active) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 24, 24);
            } else if (hovered) {
                g2.setColor(new Color(255, 255, 255, 35));
                g2.fillRoundRect(0, 2, getWidth(), getHeight() - 4, 24, 24);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ==========================================
    // IKON VEKTOR RINGAN (TANPA FILE GAMBAR EKSTERNAL)
    // ==========================================
    private static class VectorIcon implements Icon {
        private final String type;
        private final int size;
        private final Color color;

        public VectorIcon(String type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            switch (type) {
                case "BAG" -> {
                    g2.drawRoundRect(3, 6, s - 6, s - 8, 4, 4);
                    g2.drawArc(6, 2, s - 12, 8, 0, 180);
                }
                case "HOME" -> {
                    g2.drawLine(2, s / 2, s / 2, 2);
                    g2.drawLine(s / 2, 2, s - 2, s / 2);
                    g2.drawRect(5, s / 2, s - 10, s / 2 - 2);
                }
                case "CART" -> {
                    g2.drawLine(2, 3, 5, 3);
                    g2.drawLine(5, 3, 7, s - 6);
                    g2.drawLine(7, s - 6, s - 3, s - 6);
                    g2.drawLine(s - 3, s - 6, s - 2, 6);
                    g2.drawLine(6, 6, s - 2, 6);
                    g2.fillOval(7, s - 4, 3, 3);
                    g2.fillOval(s - 6, s - 4, 3, 3);
                }
                case "BOX" -> {
                    g2.drawRect(3, 5, s - 6, s - 7);
                    g2.drawLine(3, 9, s - 3, 9);
                    g2.drawLine(s / 2, 5, s / 2, 9);
                }
                case "TAG" -> {
                    g2.drawRoundRect(3, 4, s - 6, s - 8, 4, 4);
                    g2.fillOval(6, 7, 3, 3);
                }
                case "RECEIPT" -> {
                    g2.drawRect(4, 2, s - 8, s - 4);
                    g2.drawLine(7, 6, s - 7, 6);
                    g2.drawLine(7, 10, s - 7, 10);
                    g2.drawLine(7, 14, s - 9, 14);
                }
                case "CHART" -> {
                    g2.drawLine(3, s - 3, s - 3, s - 3);
                    g2.drawRect(4, 9, 3, s - 12);
                    g2.drawRect(9, 5, 3, s - 8);
                    g2.drawRect(14, 7, 3, s - 10);
                }
                case "GEAR" -> {
                    g2.drawOval(3, 3, s - 6, s - 6);
                    g2.drawOval(7, 7, s - 14, s - 14);
                }
                case "BELL" -> {
                    g2.drawArc(4, 3, s - 8, s - 6, 0, 180);
                    g2.drawLine(4, s / 2 + 1, 3, s - 5);
                    g2.drawLine(s - 4, s / 2 + 1, s - 3, s - 5);
                    g2.drawLine(3, s - 5, s - 3, s - 5);
                    g2.fillOval(s / 2 - 2, s - 4, 4, 3);
                }
                case "USER" -> {
                    g2.drawOval(s / 2 - 4, 2, 8, 8);
                    g2.drawArc(3, 11, s - 6, 9, 0, 180);
                }
                case "LOGOUT" -> {
                    g2.drawLine(9, 3, 4, 3);
                    g2.drawLine(4, 3, 4, s - 3);
                    g2.drawLine(4, s - 3, 9, s - 3);
                    g2.drawLine(8, s / 2, s - 3, s / 2);
                    g2.drawLine(s - 6, s / 2 - 3, s - 3, s / 2);
                    g2.drawLine(s - 6, s / 2 + 3, s - 3, s / 2);
                }
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }
    }
}