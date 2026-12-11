package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import com.orion.entity.Transaction;
import com.orion.service.PdfService;
import com.orion.service.TransactionService;
import com.orion.util.CurrencyFormatterUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ReportPanel extends JPanel {

    private final TransactionService transactionService;
    private final PdfService pdfService;

    private DatePicker dpTanggalAwal, dpTanggalAkhir;
    private JButton btnFilter, btnExportPdf;
    private JLabel lblTotalOmzet, lblJumlahNota;
    private JTable table;
    private DefaultTableModel tableModel;

    private List<Transaction> filteredList;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(PAGE_BG);

        // ==========================================
        // 1. KARTU FILTER PERIODE TANGGAL
        // ==========================================
        JPanel filterCard = createRoundedCard();
        filterCard.setLayout(new BorderLayout(16, 0));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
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

        btnFilter = createStyledButton("Tampilkan", PRIMARY_BLUE);
        btnExportPdf = createStyledButton("Export Laporan PDF", new Color(22, 163, 74));

        JLabel lblDari = new JLabel("Dari Tanggal:");
        lblDari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblDari.setForeground(new Color(51, 65, 85));

        JLabel lblSampai = new JLabel("Sampai:");
        lblSampai.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSampai.setForeground(new Color(51, 65, 85));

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
        add(filterCard, BorderLayout.NORTH);

        // ==========================================
        // 2. KARTU TABEL LAPORAN PENJUALAN
        // ==========================================
        JPanel tableCard = createRoundedCard();
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setOpaque(false);

        JLabel lblTableTitle = new JLabel("Rincian Laporan Penjualan");
        lblTableTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTableTitle.setForeground(new Color(24, 34, 48));

        lblJumlahNota = new JLabel("0 Transaksi ditemukan");
        lblJumlahNota.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblJumlahNota.setForeground(new Color(100, 116, 139));

        tableHeaderBar.add(lblTableTitle, BorderLayout.WEST);
        tableHeaderBar.add(lblJumlahNota, BorderLayout.EAST);
        tableCard.add(tableHeaderBar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"No. Nota", "Tanggal Transaksi", "Metode Bayar", "Rincian Qty & Satuan", "Total Pendapatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleModernTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new PaymentBadgeRenderer());

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        tableCard.add(sp, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // ==========================================
        // 3. KARTU FOOTER RINGKASAN TOTAL OMZET
        // ==========================================
        JPanel footerCard = createRoundedCard();
        footerCard.setLayout(new BorderLayout());
        footerCard.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel lblFooterHint = new JLabel("Akumulasi pendapatan kotor sesuai rentang tanggal terpilih");
        lblFooterHint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblFooterHint.setForeground(new Color(100, 116, 139));

        lblTotalOmzet = new JLabel("Total Pendapatan: Rp 0");
        lblTotalOmzet.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalOmzet.setForeground(PRIMARY_BLUE);

        footerCard.add(lblFooterHint, BorderLayout.WEST);
        footerCard.add(lblTotalOmzet, BorderLayout.EAST);
        add(footerCard, BorderLayout.SOUTH);

        // EVENT LISTENERS
        btnFilter.addActionListener(e -> loadReport());
        btnExportPdf.addActionListener(e -> exportPdf());

        loadReport();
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 7,16,7,16;");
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

    private void loadReport() {
        try {
            LocalDate startDate = dpTanggalAwal.getDate();
            LocalDate endDate = dpTanggalAkhir.getDate();

            filteredList = transactionService.getAllTransactions().stream()
                    .filter(t -> {
                        LocalDate trxDate = t.getTanggalWaktu().toLocalDate();
                        return !trxDate.isBefore(startDate) && !trxDate.isAfter(endDate);
                    })
                    .toList();

            tableModel.setRowCount(0);
            BigDecimal total = BigDecimal.ZERO;

            for (Transaction t : filteredList) {
                String rincianSatuan = t.getDetails().stream()
                        .map(d -> d.getQty() + " " + (d.getProduct() != null ? d.getProduct().getSatuan() : "Item"))
                        .reduce((a, b) -> a + ", " + b)
                        .orElse("0 Item");
                tableModel.addRow(new Object[]{
                    t.getNoInvoice(),
                    t.getTanggalWaktu().format(dtf),
                    t.getMetodePembayaran(),
                    rincianSatuan,
                    CurrencyFormatterUtil.formatRupiah(t.getTotalHarga())
                });
                total = total.add(t.getTotalHarga());
            }

            lblJumlahNota.setText(filteredList.size() + " Transaksi ditemukan");
            lblTotalOmzet.setText("Total Pendapatan: " + CurrencyFormatterUtil.formatRupiah(total));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void exportPdf() {
        if (filteredList == null || filteredList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tidak ada data transaksi pada periode ini untuk dicetak.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Laporan_Penjualan_" + dpTanggalAwal.getDate() + "_sd_" + dpTanggalAkhir.getDate() + ".pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getAbsolutePath() + ".pdf");
                }

                LocalDate startDate = dpTanggalAwal.getDate();
                LocalDate endDate = dpTanggalAkhir.getDate();

                pdfService.generateLaporanPenjualanPdf(filteredList, startDate, endDate, file);
                JOptionPane.showMessageDialog(this, "Laporan PDF berhasil disimpan!");
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class PaymentBadgeRenderer extends DefaultTableCellRenderer {

        public PaymentBadgeRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value != null ? value.toString() : "TUNAI";
            lbl.setText(text);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setOpaque(true);

            if (text.equalsIgnoreCase("QRIS")) {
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
}
