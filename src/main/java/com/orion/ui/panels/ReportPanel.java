/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui.panels;

import com.orion.util.CurrencyFormatterUtil;
import com.orion.entity.Transaction;
import com.orion.service.PdfService;
import com.orion.service.TransactionService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class ReportPanel extends JPanel {

    private final TransactionService transactionService;
    private final PdfService pdfService;

    private DatePicker dpTanggalAwal, dpTanggalAkhir;
    private JButton btnFilter, btnExportPdf;
    private JLabel lblTotalOmzet;
    private JTable table;
    private DefaultTableModel tableModel;

    private List<Transaction> filteredList;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // HEADER & FILTER TANGGAL
        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Laporan Penjualan Toko");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        topPanel.add(title, BorderLayout.NORTH);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        filterPanel.setBackground(new Color(248, 250, 252));
        filterPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        LocalDate today = LocalDate.now();
        DatePickerSettings settingsAwal = new DatePickerSettings();
        settingsAwal.setFormatForDatesCommonEra("yyyy-MM-dd");
        settingsAwal.setAllowKeyboardEditing(false); // Kunci ketikan manual, wajib pilih dari kalender
        settingsAwal.setAllowEmptyDates(false);

        dpTanggalAwal = new DatePicker(settingsAwal);
        dpTanggalAwal.setDate(today.withDayOfMonth(1)); // Default tanggal 1 bulan ini

        DatePickerSettings settingsAkhir = new DatePickerSettings();
        settingsAkhir.setFormatForDatesCommonEra("yyyy-MM-dd");
        settingsAkhir.setAllowKeyboardEditing(false); // Kunci ketikan manual, wajib pilih dari kalender
        settingsAkhir.setAllowEmptyDates(false);

        dpTanggalAkhir = new DatePicker(settingsAkhir);
        dpTanggalAkhir.setDate(today); // Default hari ini

        btnFilter = new JButton("Tampilkan");
        btnFilter.setBackground(new Color(18, 43, 41));
        btnFilter.setForeground(Color.WHITE);

        btnExportPdf = new JButton("Export Laporan PDF");
        btnExportPdf.setBackground(new Color(22, 163, 74));
        btnExportPdf.setForeground(Color.WHITE);

        filterPanel.add(new JLabel("Dari Tanggal:"));
        filterPanel.add(dpTanggalAwal);
        filterPanel.add(new JLabel("Sampai:"));
        filterPanel.add(dpTanggalAkhir);
        filterPanel.add(btnFilter);
        filterPanel.add(btnExportPdf);
        
        topPanel.add(filterPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // TABEL LAPORAN
        tableModel = new DefaultTableModel(
                new Object[]{"No. Nota", "Tanggal Transaksi", "Metode Bayar", "Rincian Qty & Satuan", "Total Pendapatan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(28);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // FOOTER TOTAL OMZET
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerPanel.setBackground(new Color(248, 250, 252));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        lblTotalOmzet = new JLabel("Total Pendapatan: Rp 0");
        lblTotalOmzet.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTotalOmzet.setForeground(new Color(18, 43, 41));
        footerPanel.add(lblTotalOmzet);
        add(footerPanel, BorderLayout.SOUTH);

        // EVENT LISTENERS
        btnFilter.addActionListener(e -> loadReport());
        btnExportPdf.addActionListener(e -> exportPdf());

        loadReport();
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

            lblTotalOmzet.setText("Total Pendapatan: " + CurrencyFormatterUtil.formatRupiah(total));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD (contoh: 2026-12-01)", "Format Salah", JOptionPane.WARNING_MESSAGE);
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
}
