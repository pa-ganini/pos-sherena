/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui.panels;

import com.orion.util.CurrencyFormatterUtil;
import com.orion.entity.Transaction;
import com.orion.entity.TransactionDetail;
import com.orion.service.PdfService;
import com.orion.service.TransactionService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class TransactionPanel extends JPanel {

    private final TransactionService transactionService;
    private final PdfService pdfService;

    private JTable tblTransaksi, tblDetail;
    private DefaultTableModel modelTransaksi, modelDetail;
    private JButton btnRefresh, btnCetakStruk;

    private List<Transaction> currentList;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // HEADER
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);

        JLabel title = new JLabel("Riwayat Transaksi Penjualan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        topBar.add(title, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);

        btnRefresh = new JButton("Refresh Data");
        btnCetakStruk = new JButton("Cetak Struk PDF");
        btnCetakStruk.setBackground(new Color(18, 43, 41));
        btnCetakStruk.setForeground(Color.WHITE);
        btnCetakStruk.setEnabled(false);

        btnGroup.add(btnRefresh);
        btnGroup.add(btnCetakStruk);
        topBar.add(btnGroup, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // SPLIT ATAS (DAFTAR NOTA) & BAWAH (DETAIL BARANG)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);

        modelTransaksi = new DefaultTableModel(
                new Object[]{"No. Nota", "Tanggal", "Metode", "Total Belanja", "Uang Bayar", "Kembalian"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblTransaksi = new JTable(modelTransaksi);
        tblTransaksi.setRowHeight(28);
        splitPane.setTopComponent(new JScrollPane(tblTransaksi));

        JPanel detailPanel = new JPanel(new BorderLayout(0, 8));
        detailPanel.setBackground(Color.WHITE);
        JLabel lblDetail = new JLabel("Rincian Item Transaksi Terpilih:");
        lblDetail.setFont(new Font("Segoe UI", Font.BOLD, 14));
        detailPanel.add(lblDetail, BorderLayout.NORTH);

        modelDetail = new DefaultTableModel(
                new Object[]{"Kode Barang", "Nama Barang", "Satuan", "Harga Satuan", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDetail = new JTable(modelDetail);
        tblDetail.setRowHeight(26);
        detailPanel.add(new JScrollPane(tblDetail), BorderLayout.CENTER);

        splitPane.setBottomComponent(detailPanel);
        add(splitPane, BorderLayout.CENTER);

        // EVENT LISTENERS
        btnRefresh.addActionListener(e -> loadTransactions());
        btnCetakStruk.addActionListener(e -> cetakStruk());

        tblTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblTransaksi.getSelectedRow();
                if (row != -1 && currentList != null) {
                    Transaction selected = currentList.get(row);
                    loadDetails(selected);
                    btnCetakStruk.setEnabled(true);
                }
            }
        });

        loadTransactions();
    }

    private void loadTransactions() {
        modelTransaksi.setRowCount(0);
        modelDetail.setRowCount(0);
        btnCetakStruk.setEnabled(false);

        currentList = transactionService.getAllTransactions();
        for (Transaction t : currentList) {
            modelTransaksi.addRow(new Object[]{
                    t.getNoInvoice(),
                    t.getTanggalWaktu().format(dtf),
                    t.getMetodePembayaran(),
                    CurrencyFormatterUtil.formatRupiah(t.getTotalHarga()),
                    CurrencyFormatterUtil.formatRupiah(t.getUangBayar()),
                    CurrencyFormatterUtil.formatRupiah(t.getKembalian())
            });
        }
    }

    private void loadDetails(Transaction trx) {
        modelDetail.setRowCount(0);
        for (TransactionDetail d : trx.getDetails()) {
            String kode = (d.getProduct() != null) ? d.getProduct().getKodeBarang() : "-";
            String satuan = (d.getProduct() != null) ? d.getProduct().getSatuan() : "-";
            modelDetail.addRow(new Object[]{
                kode,
                d.getNamaBarangSnapshot(),
                satuan,
                CurrencyFormatterUtil.formatRupiah(d.getHargaSatuan()),
                d.getQty(),
                CurrencyFormatterUtil.formatRupiah(d.getSubtotal())
            });
        }
    }

    private void cetakStruk() {
        int row = tblTransaksi.getSelectedRow();
        if (row == -1 || currentList == null) return;

        Transaction trx = currentList.get(row);
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("Struk_" + trx.getNoInvoice() + ".pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File file = chooser.getSelectedFile();
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getAbsolutePath() + ".pdf");
                }
                pdfService.generateStrukPdf(trx, file);
                JOptionPane.showMessageDialog(this, "Struk PDF berhasil disimpan!");
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak PDF: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
