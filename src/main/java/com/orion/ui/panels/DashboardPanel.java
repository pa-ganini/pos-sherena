package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.Product;
import com.orion.entity.Transaction;
import com.orion.entity.User;
import com.orion.service.AuthService;
import com.orion.service.ProductService;
import com.orion.service.TransactionService;
import com.orion.util.CurrencyFormatterUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.orion.event.DataChangedEvent;
import org.springframework.context.event.EventListener;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.GeneralPath;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DashboardPanel extends JPanel {

    private final ProductService productService;
    private final TransactionService transactionService;
    private final AuthService authService;

    private JLabel lblWelcomeTitle;
    private JLabel lblOmzetHariIni, lblTrxHariIni, lblTotalProduk, lblStokMenipis;
    private JButton btnRefresh;

    private SalesChartPanel salesChartPanel;
    private TopProductBarPanel topProductBarPanel;

    private JTable tblRecentTrx, tblLowStock;
    private DefaultTableModel modelRecentTrx, modelLowStock;

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);

    @EventListener
    public void onDataChanged(DataChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            // Sesuaikan nama method refresh data di Dashboard kamu
            loadDashboardData();
        });
    }
    
    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout());
        setBackground(PAGE_BG);

        // Kontainer utama di dalam ScrollPane agar tetap rapi di berbagai ukuran layar
        JPanel mainContainer = new JPanel();
        mainContainer.setLayout(new BoxLayout(mainContainer, BoxLayout.Y_AXIS));
        mainContainer.setBackground(PAGE_BG);

        // ==========================================
        // 1. BANNER SAMBUTAN (WELCOME BACK)
        // ==========================================
        JPanel banner = createWelcomeBanner();
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        banner.setPreferredSize(new Dimension(0, 96));
        banner.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        mainContainer.add(banner);
        mainContainer.add(Box.createVerticalStrut(16));

        // ==========================================
        // 2. 4 KARTU METRIK KPI
        // ==========================================
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));
        cardsGrid.setPreferredSize(new Dimension(0, 112));
        cardsGrid.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        lblOmzetHariIni = new JLabel("Rp 0");
        lblTrxHariIni = new JLabel("0 Nota");
        lblTotalProduk = new JLabel("0 Item");
        lblStokMenipis = new JLabel("0 Item");

        cardsGrid.add(createKpiCard("Omzet Hari Ini", lblOmzetHariIni, "Pendapatan kotor hari ini",
                new Color(22, 163, 74), new Color(220, 252, 231), "MONEY"));
        cardsGrid.add(createKpiCard("Transaksi Hari Ini", lblTrxHariIni, "Total nota tercetak",
                new Color(37, 99, 235), new Color(219, 234, 254), "CART"));
        cardsGrid.add(createKpiCard("Total Jenis Produk", lblTotalProduk, "Katalog barang aktif",
                new Color(13, 148, 136), new Color(204, 251, 241), "BOX"));
        cardsGrid.add(createKpiCard("Stok Menipis (Alert)", lblStokMenipis, "Perlu segera restock",
                new Color(220, 38, 38), new Color(254, 226, 226), "ALERT"));

        mainContainer.add(cardsGrid);
        mainContainer.add(Box.createVerticalStrut(16));

        // ==========================================
        // 3. BARIS GRAFIK (LINE CHART + DIAGRAM CHART)
        // ==========================================
        JPanel chartsRow = new JPanel(new GridBagLayout());
        chartsRow.setOpaque(false);
        chartsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 245));
        chartsRow.setPreferredSize(new Dimension(0, 245));
        chartsRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Kiri (62%): Grafik Penjualan 7 Hari
        salesChartPanel = new SalesChartPanel();
        gbc.gridx = 0;
        gbc.weightx = 0.62;
        gbc.insets = new Insets(0, 0, 0, 16);
        chartsRow.add(salesChartPanel, gbc);

        // Kanan (38%): Diagram Batang Produk Terlaris Hari Ini
        topProductBarPanel = new TopProductBarPanel();
        gbc.gridx = 1;
        gbc.weightx = 0.38;
        gbc.insets = new Insets(0, 0, 0, 0);
        chartsRow.add(topProductBarPanel, gbc);

        mainContainer.add(chartsRow);
        mainContainer.add(Box.createVerticalStrut(16));

        // ==========================================
        // 4. BARIS TABEL (TRANSAKSI TERBARU + STOK MENIPIS)
        // ==========================================
        JPanel bottomTablesRow = new JPanel(new GridLayout(1, 2, 16, 0));
        bottomTablesRow.setOpaque(false);
        bottomTablesRow.setPreferredSize(new Dimension(0, 235));
        bottomTablesRow.setMinimumSize(new Dimension(0, 210));
        bottomTablesRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        bottomTablesRow.add(createRecentTrxCard());
        bottomTablesRow.add(createLowStockCard());

        mainContainer.add(bottomTablesRow);

        JScrollPane scrollPane = new JScrollPane(mainContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(PAGE_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        loadDashboardData();
    }

    // ==========================================
    // KOMPONEN 1: BANNER SAMBUTAN
    // ==========================================
    private JPanel createWelcomeBanner() {
        JPanel banner = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(15, 76, 117),
                        w, h, new Color(28, 128, 140)
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 22, 22);

                // Aksen gelombang transparan dekoratif
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(w - 220, -40, 260, 180);
                g2.fillOval(w - 130, 30, 180, 140);

                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        // Kiri: Ikon Tas + Teks Sambutan
        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        leftBox.setOpaque(false);

        JPanel iconBox = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(50, 50));
        iconBox.add(new JLabel(new MiniIcon("USER", 24, Color.BLACK)));

        JPanel textBox = new JPanel();
        textBox.setOpaque(false);
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));

        lblWelcomeTitle = new JLabel("Welcome back, Admin");
        lblWelcomeTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblWelcomeTitle.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Kelola transaksi kasir, pantau stok barang, dan cek laporan penjualan dengan mudah.");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(215, 238, 245));

        textBox.add(lblWelcomeTitle);
        textBox.add(Box.createVerticalStrut(4));
        textBox.add(lblSub);

        leftBox.add(iconBox);
        leftBox.add(textBox);
        banner.add(leftBox, BorderLayout.WEST);

        // Kanan: Badge Tanggal Hari Ini + Tombol Refresh
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        rightBox.setOpaque(false);

        String tglStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID")));
        JLabel lblDateBadge = new JLabel("  " + tglStr + "  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblDateBadge.setOpaque(false);
        lblDateBadge.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDateBadge.setForeground(Color.WHITE);
        lblDateBadge.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));

        btnRefresh = new JButton("Refresh Ringkasan");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setForeground(new Color(15, 76, 117));
        btnRefresh.setBackground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 6,14,6,14;");
        btnRefresh.addActionListener(e -> loadDashboardData());

        rightBox.add(lblDateBadge);
        rightBox.add(btnRefresh);
        banner.add(rightBox, BorderLayout.EAST);

        return banner;
    }

    // ==========================================
    // KOMPONEN 2: KARTU METRIK KPI DENGAN SPARKLINE
    // ==========================================
    private JPanel createKpiCard(String title, JLabel valueLabel, String subText,
                                 Color mainColor, Color softBg, String iconType) {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Kartu putih rounded
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Kotak Ikon Kiri
        JPanel iconWrap = new JPanel(new GridBagLayout());
        iconWrap.setPreferredSize(new Dimension(44, 44));
        iconWrap.setBackground(softBg);
        iconWrap.putClientProperty(FlatClientProperties.STYLE, "arc: 14;");
        iconWrap.add(new JLabel(new MiniIcon(iconType, 20, mainColor)));

        JPanel leftAlign = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 2));
        leftAlign.setOpaque(false);
        leftAlign.add(iconWrap);
        card.add(leftAlign, BorderLayout.WEST);

        // Teks Angka & Label
        JPanel infoBox = new JPanel();
        infoBox.setOpaque(false);
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(new Color(24, 34, 48));

        JLabel lblSub = new JLabel(subText);
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblSub.setForeground(mainColor);

        infoBox.add(lblTitle);
        infoBox.add(Box.createVerticalStrut(3));
        infoBox.add(valueLabel);
        infoBox.add(Box.createVerticalStrut(4));
        infoBox.add(lblSub);

        card.add(infoBox, BorderLayout.CENTER);
        return card;
    }

    // ==========================================
    // KOMPONEN 3: KARTU TABEL TRANSAKSI TERBARU
    // ==========================================
    private JPanel createRecentTrxCard() {
        JPanel card = createRoundedWhiteCard();
        card.setLayout(new BorderLayout(0, 10));

        JLabel title = new JLabel("Transaksi Terbaru");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(new Color(24, 34, 48));
        card.add(title, BorderLayout.NORTH);

        modelRecentTrx = new DefaultTableModel(
                new Object[]{"No. Transaksi", "Tanggal", "Total", "Metode", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblRecentTrx = new JTable(modelRecentTrx);
        styleModernTable(tblRecentTrx);

        // Badge warna untuk Metode Pembayaran & Status
        tblRecentTrx.getColumnModel().getColumn(3).setCellRenderer(new PillBadgeRenderer(false));
        tblRecentTrx.getColumnModel().getColumn(4).setCellRenderer(new PillBadgeRenderer(true));

        JScrollPane sp = new JScrollPane(tblRecentTrx);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    // ==========================================
    // KOMPONEN 4: KARTU TABEL PERINGATAN STOK MENIPIS
    // ==========================================
    private JPanel createLowStockCard() {
        JPanel card = createRoundedWhiteCard();
        card.setLayout(new BorderLayout(0, 10));

        JLabel title = new JLabel("Peringatan Stok Menipis / Habis (Perlu Restock)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(new Color(185, 28, 28));
        card.add(title, BorderLayout.NORTH);

        modelLowStock = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Kategori", "Sisa Stok", "Min"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tblLowStock = new JTable(modelLowStock);
        styleModernTable(tblLowStock);
        tblLowStock.getColumnModel().getColumn(3).setCellRenderer(new LowStockBadgeRenderer());

        JScrollPane sp = new JScrollPane(tblLowStock);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel createRoundedWhiteCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        return card;
    }

    private void styleModernTable(JTable table) {
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(new Color(100, 116, 139));
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(new Color(24, 34, 48));
    }

    // ==========================================
    // LOAD DATA ASLI DARI DATABASE
    // ==========================================
    private void loadDashboardData() {
        // Update nama user pada banner sambutan
        User current = authService.getCurrentUser();
        if (current != null && lblWelcomeTitle != null) {
            String nama = (current.getNama() != null && !current.getNama().isEmpty())
                    ? current.getNama() : current.getUsername();
            lblWelcomeTitle.setText("Welcome back, " + nama);
        }

        LocalDate today = LocalDate.now();
        List<Transaction> allTrx = transactionService.getAllTransactions();
        List<Product> allProducts = productService.getAllProducts();

        BigDecimal omzetHariIni = BigDecimal.ZERO;
        int countTrxHariIni = 0;

        // Data penjualan 7 hari terakhir untuk Line Chart
        Map<LocalDate, BigDecimal> dailySales = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            dailySales.put(today.minusDays(i), BigDecimal.ZERO);
        }

        for (Transaction t : allTrx) {
            if (t.getNoInvoice() != null && t.getTanggalWaktu() != null) {
                LocalDate trxDate = t.getTanggalWaktu().toLocalDate();
                if (trxDate.equals(today)) {
                    omzetHariIni = omzetHariIni.add(t.getTotalHarga());
                    countTrxHariIni++;
                }
                if (dailySales.containsKey(trxDate)) {
                    dailySales.put(trxDate, dailySales.get(trxDate).add(t.getTotalHarga()));
                }
            }
        }

        // Hitung jumlah terjual per produk khusus hari ini
        Map<String, Integer> todayProductSales = new LinkedHashMap<>();
        for (Transaction t : allTrx) {
            if (t.getNoInvoice() != null && t.getTanggalWaktu() != null
                    && t.getTanggalWaktu().toLocalDate().equals(today)
                    && t.getDetails() != null) {
                for (var det : t.getDetails()) {
                    if (det.getProduct() != null) {
                        String namaProd = det.getProduct().getNamaBarang();
                        int qty = det.getQty() != null ? det.getQty() : 0;
                        todayProductSales.put(namaProd, todayProductSales.getOrDefault(namaProd, 0) + qty);
                    }
                }
            }
        }

        // Urutkan dari yang paling banyak terjual (ambil Top 5)
        Map<String, Integer> topProductsToday = new LinkedHashMap<>();
        todayProductSales.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> topProductsToday.put(e.getKey(), e.getValue()));

        List<Product> lowStockProducts = allProducts.stream()
                .filter(p -> p.getStok() != null && p.getStokMinimum() != null && p.getStok() <= p.getStokMinimum())
                .toList();

        lblOmzetHariIni.setText(CurrencyFormatterUtil.formatRupiah(omzetHariIni));
        lblTrxHariIni.setText(countTrxHariIni + " Nota");
        lblTotalProduk.setText(allProducts.size() + " Item");
        lblStokMenipis.setText(lowStockProducts.size() + " Item");

        // Update Grafik
        salesChartPanel.setData(dailySales);
        topProductBarPanel.setData(topProductsToday);

        // Isi Tabel Transaksi Terbaru (5 terakhir)
        modelRecentTrx.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", new Locale("id", "ID"));
        allTrx.stream()
                .filter(t -> t.getNoInvoice() != null)
                .sorted(Comparator.comparing(Transaction::getTanggalWaktu, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(5)
                .forEach(t -> modelRecentTrx.addRow(new Object[]{
                        t.getNoInvoice(),
                        t.getTanggalWaktu() != null ? t.getTanggalWaktu().format(dtf) : "-",
                        CurrencyFormatterUtil.formatRupiah(t.getTotalHarga()),
                        t.getMetodePembayaran() != null ? t.getMetodePembayaran() : "TUNAI",
                        "Selesai"
                }));

        // Isi Tabel Peringatan Stok Menipis
        modelLowStock.setRowCount(0);
        for (Product p : lowStockProducts) {
            String kat = (p.getCategory() != null) ? p.getCategory().getNamaKategori() : "-";
            modelLowStock.addRow(new Object[]{
                    p.getKodeBarang(),
                    p.getNamaBarang(),
                    kat,
                    p.getStok() + " " + (p.getSatuan() != null ? p.getSatuan() : ""),
                    p.getStokMinimum()
            });
        }
    }

    // ==========================================
    // PANEL GRAFIK PENJUALAN 7 HARI (CUSTOM GRAPHICS2D)
    // ==========================================
    private static class SalesChartPanel extends JPanel {
        private Map<LocalDate, BigDecimal> data = new LinkedHashMap<>();

        public SalesChartPanel() {
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        }

        public void setData(Map<LocalDate, BigDecimal> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background kartu putih rounded
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);
            g2.setColor(CARD_BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);

            // Judul grafik
            g2.setColor(new Color(24, 34, 48));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Grafik Penjualan (7 Hari Terakhir)", 20, 30);

            // Badge "7 Hari" di kanan atas
            g2.setColor(new Color(37, 99, 235));
            g2.fillRoundRect(w - 86, 14, 66, 24, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.drawString("7 Hari", w - 70, 30);

            if (data == null || data.isEmpty()) {
                g2.dispose();
                return;
            }

            int padLeft = 58;
            int padRight = 26;
            int padTop = 55;
            int padBottom = 34;
            int chartW = w - padLeft - padRight;
            int chartH = h - padTop - padBottom;

            double maxVal = data.values().stream()
                    .mapToDouble(BigDecimal::doubleValue)
                    .max()
                    .orElse(10000);
            if (maxVal <= 0) maxVal = 10000;

            // Garis grid horizontal & label sumbu Y
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            for (int i = 0; i <= 3; i++) {
                int y = padTop + (chartH * i / 3);
                g2.setColor(new Color(241, 245, 249));
                g2.drawLine(padLeft, y, w - padRight, y);

                double val = maxVal * (3 - i) / 3.0;
                String labelY = val >= 1_000_000
                        ? String.format("%.1fM", val / 1_000_000)
                        : (val >= 1000 ? Math.round(val / 1000) + "K" : String.valueOf((int) val));
                g2.setColor(new Color(148, 163, 184));
                g2.drawString(labelY, 18, y + 4);
            }

            var entries = new ArrayList<>(data.entrySet());
            int n = entries.size();
            int[] px = new int[n];
            int[] py = new int[n];

            for (int i = 0; i < n; i++) {
                double val = entries.get(i).getValue().doubleValue();
                px[i] = padLeft + (n > 1 ? (chartW * i / (n - 1)) : chartW / 2);
                py[i] = padTop + chartH - (int) ((val / maxVal) * chartH);
            }

            // Area arsiran gradien di bawah kurva
            GeneralPath area = new GeneralPath();
            area.moveTo(px[0], padTop + chartH);
            for (int i = 0; i < n; i++) {
                area.lineTo(px[i], py[i]);
            }
            area.lineTo(px[n - 1], padTop + chartH);
            area.closePath();

            GradientPaint areaGp = new GradientPaint(
                    0, padTop, new Color(37, 99, 235, 65),
                    0, padTop + chartH, new Color(37, 99, 235, 5)
            );
            g2.setPaint(areaGp);
            g2.fill(area);

            // Garis kurva utama
            g2.setColor(new Color(37, 99, 235));
            g2.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < n - 1; i++) {
                g2.drawLine(px[i], py[i], px[i + 1], py[i + 1]);
            }

            // Titik & Label Hari Sumbu X (Sen, Sel, Rab...)
            Locale idLocale = new Locale("id", "ID");
            for (int i = 0; i < n; i++) {
                DayOfWeek dow = entries.get(i).getKey().getDayOfWeek();
                String dayName = dow.getDisplayName(TextStyle.SHORT, idLocale);

                g2.setColor(Color.WHITE);
                g2.fillOval(px[i] - 4, py[i] - 4, 8, 8);
                g2.setColor(new Color(37, 99, 235));
                g2.drawOval(px[i] - 4, py[i] - 4, 8, 8);

                g2.setColor(new Color(100, 116, 139));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.drawString(dayName, px[i] - 10, h - 12);
            }

            g2.dispose();
        }
    }

    // ==========================================
    // PANEL DIAGRAM BATANG PRODUK TERLARIS HARI INI
    // ==========================================
    private static class TopProductBarPanel extends JPanel {
        private Map<String, Integer> topProducts = new LinkedHashMap<>();

        private static final Color[] BAR_COLORS = {
                new Color(37, 99, 235),
                new Color(16, 185, 129),
                new Color(14, 165, 233),
                new Color(245, 158, 11),
                new Color(139, 92, 246)
        };

        public TopProductBarPanel() {
            setOpaque(false);
        }

        public void setData(Map<String, Integer> data) {
            this.topProducts = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background kartu putih rounded
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);
            g2.setColor(CARD_BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 20, 20);

            // Judul Chart
            g2.setColor(new Color(24, 34, 48));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Produk Terlaris Hari Ini", 20, 30);

            if (topProducts == null || topProducts.isEmpty()) {
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                String emptyMsg = "Belum ada penjualan hari ini";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(emptyMsg, (w - fm.stringWidth(emptyMsg)) / 2, h / 2 + 8);
                g2.dispose();
                return;
            }

            int padLeft = 24;
            int padRight = 24;
            int padTop = 58;
            int padBottom = 38;
            int chartW = w - padLeft - padRight;
            int chartH = h - padTop - padBottom;

            int maxQty = topProducts.values().stream().mapToInt(Integer::intValue).max().orElse(1);
            if (maxQty <= 0) maxQty = 1;

            // Garis dasar sumbu X
            g2.setColor(new Color(226, 232, 240));
            g2.drawLine(padLeft, padTop + chartH, w - padRight, padTop + chartH);

            var entries = new ArrayList<>(topProducts.entrySet());
            int n = entries.size();
            int slotW = chartW / Math.max(n, 1);
            int barW = Math.min(34, Math.max(16, slotW - 18));

            for (int i = 0; i < n; i++) {
                String nama = entries.get(i).getKey();
                int qty = entries.get(i).getValue();

                int barH = Math.max(8, (int) ((qty * 1.0 / maxQty) * (chartH - 14)));
                int bx = padLeft + (i * slotW) + (slotW - barW) / 2;
                int by = padTop + chartH - barH;

                // Gambar batang melengkung di ujung atas
                g2.setColor(BAR_COLORS[i % BAR_COLORS.length]);
                g2.fillRoundRect(bx, by, barW, barH, 10, 10);

                // Angka qty di atas batang
                g2.setColor(new Color(30, 41, 59));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                String qtyStr = String.valueOf(qty);
                FontMetrics fmQty = g2.getFontMetrics();
                g2.drawString(qtyStr, bx + (barW - fmQty.stringWidth(qtyStr)) / 2, by - 5);

                // Label nama produk singkat di bawah sumbu X
                g2.setColor(new Color(100, 116, 139));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                String shortName = nama.length() > 8 ? nama.substring(0, 7) + "…" : nama;
                FontMetrics fmName = g2.getFontMetrics();
                g2.drawString(shortName, bx + (barW - fmName.stringWidth(shortName)) / 2, padTop + chartH + 16);
            }

            g2.dispose();
        }
    }

    // ==========================================
    // RENDERER BADGE WARNA UNTUK TABEL MODERN
    // ==========================================
    private static class PillBadgeRenderer extends DefaultTableCellRenderer {
        private final boolean isStatus;

        public PillBadgeRenderer(boolean isStatus) {
            this.isStatus = isStatus;
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value != null ? value.toString() : "";
            lbl.setText(text);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setOpaque(true);

            if (isStatus) {
                lbl.setBackground(new Color(220, 252, 231));
                lbl.setForeground(new Color(22, 163, 74));
            } else if (text.equalsIgnoreCase("QRIS")) {
                lbl.setBackground(new Color(243, 232, 255));
                lbl.setForeground(new Color(126, 34, 206));
            } else if (text.equalsIgnoreCase("DEBIT") || text.equalsIgnoreCase("TRANSFER")) {
                lbl.setBackground(new Color(254, 243, 199));
                lbl.setForeground(new Color(180, 83, 9));
            } else {
                lbl.setBackground(new Color(219, 234, 254));
                lbl.setForeground(new Color(29, 78, 216));
            }
            return lbl;
        }
    }

    private static class LowStockBadgeRenderer extends DefaultTableCellRenderer {
        public LowStockBadgeRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setOpaque(true);
            lbl.setBackground(new Color(254, 226, 226));
            lbl.setForeground(new Color(220, 38, 38));
            return lbl;
        }
    }

    // ==========================================
    // IKON MINI VEKTOR UNTUK BANNER & KPI CARD
    // ==========================================
    private static class MiniIcon implements Icon {
        private final String type;
        private final int size;
        private final Color color;

        public MiniIcon(String type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            switch (type) {
                case "USER" -> {
                    g2.drawOval(s / 2 - 4, 2, 8, 8);
                    g2.drawArc(3, 12, s - 6, 9, 0, 180);
                }
                case "MONEY" -> {
                    g2.drawOval(2, 2, s - 4, s - 4);
                    g2.drawLine(s / 2, 5, s / 2, s - 5);
                }
                case "CART" -> {
                    g2.drawLine(2, 3, 5, 3);
                    g2.drawLine(5, 3, 7, s - 6);
                    g2.drawLine(7, s - 6, s - 3, s - 6);
                    g2.drawLine(s - 3, s - 6, s - 2, 6);
                    g2.drawLine(6, 6, s - 2, 6);
                }
                case "BOX" -> {
                    g2.drawRect(3, 5, s - 6, s - 7);
                    g2.drawLine(3, 9, s - 3, 9);
                }
                case "ALERT" -> {
                    g2.drawLine(s / 2, 3, 2, s - 3);
                    g2.drawLine(s / 2, 3, s - 2, s - 3);
                    g2.drawLine(2, s - 3, s - 2, s - 3);
                    g2.drawLine(s / 2, 8, s / 2, s - 8);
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