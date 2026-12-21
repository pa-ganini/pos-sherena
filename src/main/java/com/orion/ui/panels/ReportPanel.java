package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.orion.entity.StockInHistory;
import com.orion.entity.Transaction;
import com.orion.entity.TransactionDetail;
import com.orion.event.DataChangedEvent;
import com.orion.repository.StockInHistoryRepository;
import com.orion.service.PdfService;
import com.orion.service.ProductService;
import com.orion.service.TransactionService;
import com.orion.util.CurrencyFormatterUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportPanel extends JPanel {

    private final TransactionService transactionService;
    private final PdfService pdfService;
    private final StockInHistoryRepository stockInHistoryRepository;
    private final ProductService productService;

    private DatePicker dpTanggalAwal, dpTanggalAkhir;
    private JButton btnHariIni, btnBulanIni, btnBulanLalu, btnFilter, btnExportPdf, btnBatalkanRestock;
    private JLabel lblKpiOmzet, lblKpiModal, lblKpiLaba, lblKpiMargin, lblJumlahNota, lblTotalRestock;

    private JTable tblHarian, tblProduk, tblRestock;
    private DefaultTableModel modelHarian, modelProduk, modelRestock;

    private List<Transaction> filteredList = new ArrayList<>();
    private List<StockInHistory> restockList = new ArrayList<>();

    private final DateTimeFormatter dfTanggal = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);
    private static final Color SUCCESS_GREEN = new Color(22, 163, 74);
    private static final Color WARNING_AMBER = new Color(217, 119, 6);
    private static final Color PURPLE_ACCENT = new Color(126, 34, 206);
    private static final Color DANGER_RED = new Color(220, 38, 38);

    @EventListener
    public void onDataChanged(DataChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            if (event.getType() == DataChangedEvent.Type.TRANSACTION
                    || event.getType() == DataChangedEvent.Type.PRODUCT) {
                loadReport();
            }
        });
    }

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 14));
        setBackground(PAGE_BG);

        // Wrapper bagian atas: Filter + 4 KPI Cards
        JPanel topWrapper = new JPanel();
        topWrapper.setOpaque(false);
        topWrapper.setLayout(new BoxLayout(topWrapper, BoxLayout.Y_AXIS));

        // ==========================================
        // 1. KARTU FILTER PERIODE & QUICK FILTER
        // ==========================================
        JPanel filterCard = createRoundedCard();
        filterCard.setLayout(new BorderLayout(12, 0));
        filterCard.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        leftFilter.setOpaque(false);

        LocalDate today = LocalDate.now();
        DatePickerSettings settingsAwal = new DatePickerSettings();
        settingsAwal.setFormatForDatesCommonEra("yyyy-MM-dd");
        settingsAwal.setAllowKeyboardEditing(false);
        settingsAwal.setAllowEmptyDates(false);

        dpTanggalAwal = new DatePicker(settingsAwal);
        dpTanggalAwal.setDate(today.withDayOfMonth(1));

        DatePickerSettings settingsAkhir = new DatePickerSettings();
        settingsAkhir.setFormatForDatesCommonEra("yyyy-MM-dd");
        settingsAkhir.setAllowKeyboardEditing(false);
        settingsAkhir.setAllowEmptyDates(false);

        dpTanggalAkhir = new DatePicker(settingsAkhir);
        dpTanggalAkhir.setDate(today);

        btnHariIni = createOutlineButton("Hari Ini");
        btnBulanIni = createOutlineButton("Bulan Ini");
        btnBulanLalu = createOutlineButton("Bulan Lalu");
        btnFilter = createStyledButton("Tampilkan", PRIMARY_BLUE);
        btnExportPdf = createStyledButton("Export PDF", SUCCESS_GREEN);

        JLabel lblDari = new JLabel("Dari:");
        lblDari.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDari.setForeground(new Color(51, 65, 85));

        JLabel lblSampai = new JLabel("s/d:");
        lblSampai.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSampai.setForeground(new Color(51, 65, 85));

        leftFilter.add(btnHariIni);
        leftFilter.add(btnBulanIni);
        leftFilter.add(btnBulanLalu);
        leftFilter.add(Box.createHorizontalStrut(6));
        leftFilter.add(lblDari);
        leftFilter.add(dpTanggalAwal);
        leftFilter.add(lblSampai);
        leftFilter.add(dpTanggalAkhir);
        leftFilter.add(btnFilter);

        JPanel rightAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        rightAction.setOpaque(false);
        rightAction.add(btnExportPdf);

        filterCard.add(leftFilter, BorderLayout.WEST);
        filterCard.add(rightAction, BorderLayout.EAST);

        // ==========================================
        // 2. 4 KARTU RINGKASAN (KPI CARDS)
        // ==========================================
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);

        lblKpiOmzet = new JLabel("Rp 0");
        lblKpiModal = new JLabel("Rp 0");
        lblKpiLaba = new JLabel("Rp 0");
        lblKpiMargin = new JLabel("0.00%");

        kpiGrid.add(createKpiCard("Total Omzet (Pendapatan)", lblKpiOmzet, PRIMARY_BLUE));
        kpiGrid.add(createKpiCard("Total Modal (HPP)", lblKpiModal, WARNING_AMBER));
        kpiGrid.add(createKpiCard("Untung", lblKpiLaba, SUCCESS_GREEN));
        kpiGrid.add(createKpiCard("Rata-rata Margin", lblKpiMargin, PURPLE_ACCENT));

        topWrapper.add(filterCard);
        topWrapper.add(Box.createVerticalStrut(14));
        topWrapper.add(kpiGrid);
        add(topWrapper, BorderLayout.NORTH);

        // ==========================================
        // 3. KARTU TENGAH ATAS: ANALISIS KEUNTUNGAN & MARGIN (2 TAB)
        // ==========================================
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel headerBar = new JPanel(new BorderLayout());
        headerBar.setOpaque(false);

        JLabel lblTitle = new JLabel("Analisis Keuntungan & Margin");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(24, 34, 48));

        lblJumlahNota = new JLabel("0 Transaksi ditemukan");
        lblJumlahNota.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblJumlahNota.setForeground(new Color(100, 116, 139));

        headerBar.add(lblTitle, BorderLayout.WEST);
        headerBar.add(lblJumlahNota, BorderLayout.EAST);
        tableCard.add(headerBar, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // --- TAB 1: Rekap Harian ---
        modelHarian = new DefaultTableModel(
                new Object[]{"Tanggal", "Jumlah Nota", "Omzet", "Modal (HPP)", "Untung", "Margin (%)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblHarian = new JTable(modelHarian);
        styleModernTable(tblHarian);
        applyAlignments(tblHarian, new int[]{1}, new int[]{2, 3, 4, 5});

        JScrollPane spHarian = new JScrollPane(tblHarian);
        spHarian.setBorder(BorderFactory.createEmptyBorder());
        spHarian.getViewport().setBackground(Color.WHITE);
        tabbedPane.addTab("  Rekap Harian  ", spHarian);

        // --- TAB 2: Rekap Per Produk ---
        modelProduk = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Qty Terjual", "Omzet", "Modal (HPP)", "Untung", "Margin (%)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblProduk = new JTable(modelProduk);
        styleModernTable(tblProduk);
        applyAlignments(tblProduk, new int[]{2}, new int[]{3, 4, 5, 6});

        JScrollPane spProduk = new JScrollPane(tblProduk);
        spProduk.setBorder(BorderFactory.createEmptyBorder());
        spProduk.getViewport().setBackground(Color.WHITE);
        tabbedPane.addTab("  Per Produk  ", spProduk);

        tableCard.add(tabbedPane, BorderLayout.CENTER);

        // ==========================================
        // 4. KARTU TENGAH BAWAH: RIWAYAT BARANG MASUK / RESTOCK
        // ==========================================
        JPanel restockCard = createRoundedCard();
        restockCard.setLayout(new BorderLayout(0, 10));
        restockCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel restockHeader = new JPanel(new BorderLayout(10, 0));
        restockHeader.setOpaque(false);

        JLabel lblRestockTitle = new JLabel("Riwayat Barang Masuk / Restock");
        lblRestockTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRestockTitle.setForeground(new Color(24, 34, 48));

        JPanel restockRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        restockRight.setOpaque(false);

        lblTotalRestock = new JLabel("Total Belanja: Rp 0");
        lblTotalRestock.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTotalRestock.setForeground(WARNING_AMBER);

        btnBatalkanRestock = createStyledButton("Batalkan Restock", DANGER_RED);
        btnBatalkanRestock.setEnabled(false);

        restockRight.add(lblTotalRestock);
        restockRight.add(btnBatalkanRestock);

        restockHeader.add(lblRestockTitle, BorderLayout.WEST);
        restockHeader.add(restockRight, BorderLayout.EAST);
        restockCard.add(restockHeader, BorderLayout.NORTH);

        modelRestock = new DefaultTableModel(
                new Object[]{"Tanggal", "Kode", "Nama Barang", "Jumlah Beli", "Total Masuk", "Harga Beli/Satuan", "Total Modal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRestock = new JTable(modelRestock);
        styleModernTable(tblRestock);
        applyAlignments(tblRestock, new int[]{3, 4}, new int[]{5, 6});
        tblRestock.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRestock.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnBatalkanRestock.setEnabled(tblRestock.getSelectedRow() >= 0);
            }
        });

        JScrollPane spRestock = new JScrollPane(tblRestock);
        spRestock.setBorder(BorderFactory.createEmptyBorder());
        spRestock.getViewport().setBackground(Color.WHITE);
        restockCard.add(spRestock, BorderLayout.CENTER);

        // Gabungkan Card Atas & Bawah dalam JSplitPane vertikal
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableCard, restockCard);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(10);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setOpaque(false);
        add(splitPane, BorderLayout.CENTER);

        // ==========================================
        // EVENT LISTENERS
        // ==========================================
        btnHariIni.addActionListener(e -> {
            LocalDate now = LocalDate.now();
            dpTanggalAwal.setDate(now);
            dpTanggalAkhir.setDate(now);
            loadReport();
        });

        btnBulanIni.addActionListener(e -> {
            LocalDate now = LocalDate.now();
            dpTanggalAwal.setDate(now.withDayOfMonth(1));
            dpTanggalAkhir.setDate(now);
            loadReport();
        });

        btnBulanLalu.addActionListener(e -> {
            LocalDate lastMonth = LocalDate.now().minusMonths(1);
            dpTanggalAwal.setDate(lastMonth.withDayOfMonth(1));
            dpTanggalAkhir.setDate(lastMonth.withDayOfMonth(lastMonth.lengthOfMonth()));
            loadReport();
        });

        btnFilter.addActionListener(e -> loadReport());
        btnExportPdf.addActionListener(e -> exportPdf());
        btnBatalkanRestock.addActionListener(e -> batalkanRestockTerpilih());

        loadReport();
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = createRoundedCard();
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createRoundedCard() {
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
        return card;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 7,14,7,14;");
        return btn;
    }

    private JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(new Color(248, 250, 252));
        btn.setForeground(new Color(51, 65, 85));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #CBD5E1; margin: 6,12,6,12;");
        return btn;
    }

    private void styleModernTable(JTable t) {
        t.setRowHeight(34);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(241, 245, 249));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.getTableHeader().setBackground(new Color(248, 250, 252));
        t.getTableHeader().setForeground(new Color(100, 116, 139));
        t.setSelectionBackground(new Color(239, 246, 255));
        t.setSelectionForeground(new Color(24, 34, 48));
    }

    private void applyAlignments(JTable t, int[] centerCols, int[] rightCols) {
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c : centerCols) {
            t.getColumnModel().getColumn(c).setCellRenderer(center);
        }

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : rightCols) {
            t.getColumnModel().getColumn(c).setCellRenderer(right);
        }
    }

    private void loadReport() {
        try {
            LocalDate startDate = dpTanggalAwal.getDate();
            LocalDate endDate = dpTanggalAkhir.getDate();

            filteredList = transactionService.getAllTransactions().stream()
                    .filter(t -> {
                        if (t.getTanggalWaktu() == null) return false;
                        LocalDate trxDate = t.getTanggalWaktu().toLocalDate();
                        return !trxDate.isBefore(startDate) && !trxDate.isAfter(endDate);
                    })
                    .toList();

            BigDecimal grandOmzet = BigDecimal.ZERO;
            BigDecimal grandModal = BigDecimal.ZERO;

            Map<LocalDate, DailyStats> dailyMap = new TreeMap<>(Comparator.reverseOrder());
            Map<String, ProductStats> productMap = new HashMap<>();

            for (Transaction t : filteredList) {
                LocalDate tgl = t.getTanggalWaktu().toLocalDate();
                DailyStats ds = dailyMap.computeIfAbsent(tgl, k -> new DailyStats());
                ds.jumlahNota++;

                if (t.getDetails() != null) {
                    for (TransactionDetail d : t.getDetails()) {
                        int qty = d.getQty() != null ? d.getQty() : 0;
                        BigDecimal hargaJual = d.getHargaSatuan() != null ? d.getHargaSatuan() : BigDecimal.ZERO;
                        BigDecimal hpp = d.getHargaBeliSaatTransaksi() != null ? d.getHargaBeliSaatTransaksi() : BigDecimal.ZERO;

                        BigDecimal omzetItem = hargaJual.multiply(BigDecimal.valueOf(qty));
                        BigDecimal modalItem = hpp.multiply(BigDecimal.valueOf(qty));

                        grandOmzet = grandOmzet.add(omzetItem);
                        grandModal = grandModal.add(modalItem);

                        ds.omzet = ds.omzet.add(omzetItem);
                        ds.modal = ds.modal.add(modalItem);

                        String kode = (d.getProduct() != null && d.getProduct().getKodeBarang() != null)
                                ? d.getProduct().getKodeBarang() : "-";
                        String nama = d.getNamaBarangSnapshot() != null ? d.getNamaBarangSnapshot() : "Produk";
                        String satuan = (d.getProduct() != null && d.getProduct().getSatuan() != null)
                                ? d.getProduct().getSatuan() : "Pcs";

                        ProductStats ps = productMap.computeIfAbsent(kode + "|" + nama,
                                k -> new ProductStats(kode, nama, satuan));
                        ps.qty += qty;
                        ps.omzet = ps.omzet.add(omzetItem);
                        ps.modal = ps.modal.add(modalItem);
                    }
                }
            }

            // Update 4 KPI Cards
            BigDecimal grandLaba = grandOmzet.subtract(grandModal);
            BigDecimal grandMargin = hitungMargin(grandLaba, grandOmzet);

            lblKpiOmzet.setText(CurrencyFormatterUtil.formatRupiah(grandOmzet));
            lblKpiModal.setText(CurrencyFormatterUtil.formatRupiah(grandModal));
            lblKpiLaba.setText(CurrencyFormatterUtil.formatRupiah(grandLaba));
            lblKpiMargin.setText(grandMargin + "%");
            lblJumlahNota.setText(filteredList.size() + " Transaksi ditemukan");

            // Isi Tabel Tab 1: Rekap Harian
            modelHarian.setRowCount(0);
            for (Map.Entry<LocalDate, DailyStats> entry : dailyMap.entrySet()) {
                DailyStats ds = entry.getValue();
                BigDecimal laba = ds.omzet.subtract(ds.modal);
                modelHarian.addRow(new Object[]{
                        entry.getKey().format(dfTanggal),
                        ds.jumlahNota,
                        CurrencyFormatterUtil.formatRupiah(ds.omzet),
                        CurrencyFormatterUtil.formatRupiah(ds.modal),
                        CurrencyFormatterUtil.formatRupiah(laba),
                        hitungMargin(laba, ds.omzet) + "%"
                });
            }

            // Isi Tabel Tab 2: Per Produk (urutkan dari Laba terbesar)
            modelProduk.setRowCount(0);
            List<ProductStats> sortedProducts = productMap.values().stream()
                    .sorted((a, b) -> b.getLaba().compareTo(a.getLaba()))
                    .toList();

            for (ProductStats ps : sortedProducts) {
                BigDecimal laba = ps.getLaba();
                modelProduk.addRow(new Object[]{
                        ps.kode,
                        ps.nama,
                        ps.qty + " " + ps.satuan,
                        CurrencyFormatterUtil.formatRupiah(ps.omzet),
                        CurrencyFormatterUtil.formatRupiah(ps.modal),
                        CurrencyFormatterUtil.formatRupiah(laba),
                        hitungMargin(laba, ps.omzet) + "%"
                });
            }

            // Isi Tabel Card Bawah: Riwayat Barang Masuk / Restock
            restockList = stockInHistoryRepository
                    .findByTanggalWaktuBetweenOrderByTanggalWaktuDesc(
                            startDate.atStartOfDay(),
                            endDate.atTime(23, 59, 59)
                    );

            modelRestock.setRowCount(0);
            BigDecimal totalBelanja = BigDecimal.ZERO;

            for (StockInHistory h : restockList) {
                String kode = h.getProduct() != null ? h.getProduct().getKodeBarang() : "-";
                String nama = h.getProduct() != null ? h.getProduct().getNamaBarang() : "-";
                String satuanJual = h.getProduct() != null ? h.getProduct().getSatuan() : "Pcs";
                modelRestock.addRow(new Object[]{
                        h.getTanggalWaktu().format(dtf),
                        kode,
                        nama,
                        h.getJumlahBeli() + " " + h.getSatuanBeli(),
                        "+" + h.getTotalStokMasuk() + " " + satuanJual,
                        CurrencyFormatterUtil.formatRupiah(h.getHargaBeliPerSatuan()),
                        CurrencyFormatterUtil.formatRupiah(h.getTotalBiaya())
                });
                totalBelanja = totalBelanja.add(h.getTotalBiaya());
            }

            lblTotalRestock.setText("Total Belanja: " + CurrencyFormatterUtil.formatRupiah(totalBelanja));
            btnBatalkanRestock.setEnabled(false);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + ex.getMessage(),
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void batalkanRestockTerpilih() {
        int row = tblRestock.getSelectedRow();
        if (row < 0 || row >= restockList.size()) return;

        StockInHistory h = restockList.get(row);
        String namaProduk = h.getProduct() != null ? h.getProduct().getNamaBarang() : "Produk";

        String pesan = "Batalkan catatan barang masuk ini?\n\n"
                + "Produk     : " + namaProduk + "\n"
                + "Stok Masuk : +" + h.getTotalStokMasuk() + "\n"
                + "Total Modal: " + CurrencyFormatterUtil.formatRupiah(h.getTotalBiaya()) + "\n\n"
                + "Stok produk akan dikurangi kembali sesuai jumlah di atas.";

        int konfirmasi = JOptionPane.showConfirmDialog(
                this, pesan, "Konfirmasi Batalkan Restock", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (konfirmasi != JOptionPane.YES_OPTION) return;

        try {
            productService.batalkanRestock(h.getId());
            JOptionPane.showMessageDialog(this, "Riwayat barang masuk berhasil dibatalkan & stok dikembalikan!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadReport();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Membatalkan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private BigDecimal hitungMargin(BigDecimal laba, BigDecimal omzet) {
        if (omzet == null || omzet.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return laba.divide(omzet, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void exportPdf() {
        if (filteredList == null || filteredList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data transaksi pada periode ini untuk dicetak.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Laporan_Penjualan_" + dpTanggalAwal.getDate()
                + "_sd_" + dpTanggalAkhir.getDate() + ".pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getAbsolutePath() + ".pdf");
                }
                pdfService.generateLaporanPenjualanPdf(filteredList, dpTanggalAwal.getDate(), dpTanggalAkhir.getDate(), file);
                JOptionPane.showMessageDialog(this, "Laporan PDF berhasil disimpan!");
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor PDF: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Class pembantu agregasi Harian
    private static class DailyStats {
        int jumlahNota = 0;
        BigDecimal omzet = BigDecimal.ZERO;
        BigDecimal modal = BigDecimal.ZERO;
    }

    // Class pembantu agregasi Per Produk
    private static class ProductStats {
        final String kode;
        final String nama;
        final String satuan;
        int qty = 0;
        BigDecimal omzet = BigDecimal.ZERO;
        BigDecimal modal = BigDecimal.ZERO;

        ProductStats(String kode, String nama, String satuan) {
            this.kode = kode;
            this.nama = nama;
            this.satuan = satuan;
        }

        BigDecimal getLaba() {
            return omzet.subtract(modal);
        }
    }
}