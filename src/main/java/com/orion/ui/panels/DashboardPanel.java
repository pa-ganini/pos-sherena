/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui.panels;

import com.orion.util.CurrencyFormatterUtil;
import com.orion.entity.Product;
import com.orion.entity.Transaction;
import com.orion.service.ProductService;
import com.orion.service.TransactionService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class DashboardPanel extends JPanel {

    private final ProductService productService;
    private final TransactionService transactionService;

    private JLabel lblOmzetHariIni, lblTrxHariIni, lblTotalProduk, lblStokMenipis;
    private JTable tblLowStock;
    private DefaultTableModel modelLowStock;
    private JButton btnRefresh;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        JLabel title = new JLabel("Dashboard Ringkasan Toko ATK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(title, BorderLayout.WEST);

        btnRefresh = new JButton("Refresh Ringkasan");
        btnRefresh.setFocusPainted(false);
        headerPanel.add(btnRefresh, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // CONTAINER TENGAH
        JPanel centerContainer = new JPanel(new BorderLayout(0, 24));
        centerContainer.setBackground(Color.WHITE);

        // 4 KARTU METRIK
        JPanel cardsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        cardsGrid.setBackground(Color.WHITE);
        cardsGrid.setPreferredSize(new Dimension(0, 115));

        lblOmzetHariIni = new JLabel("Rp 0");
        lblTrxHariIni = new JLabel("0");
        lblTotalProduk = new JLabel("0");
        lblStokMenipis = new JLabel("0");

        cardsGrid.add(createMetricCard("Omzet Hari Ini", lblOmzetHariIni, new Color(22, 163, 74)));
        cardsGrid.add(createMetricCard("Transaksi Hari Ini", lblTrxHariIni, new Color(37, 99, 235)));
        cardsGrid.add(createMetricCard("Total Jenis Produk", lblTotalProduk, new Color(18, 43, 41)));
        cardsGrid.add(createMetricCard("Stok Menipis (Alert)", lblStokMenipis, new Color(220, 38, 38)));

        centerContainer.add(cardsGrid, BorderLayout.NORTH);

        // TABEL PERINGATAN STOK MENIPIS
        JPanel alertPanel = new JPanel(new BorderLayout(0, 10));
        alertPanel.setBackground(Color.WHITE);

        JLabel lblAlertTitle = new JLabel("Daftar Produk dengan Stok Menipis / Habis (Perlu Restock)");
        lblAlertTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAlertTitle.setForeground(new Color(185, 28, 28));
        alertPanel.add(lblAlertTitle, BorderLayout.NORTH);

        modelLowStock = new DefaultTableModel(
                new Object[]{"Kode Barang", "Nama Barang", "Kategori", "Satuan", "Sisa Stok", "Batas Minimum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblLowStock = new JTable(modelLowStock);
        tblLowStock.setRowHeight(28);
        alertPanel.add(new JScrollPane(tblLowStock), BorderLayout.CENTER);

        centerContainer.add(alertPanel, BorderLayout.CENTER);
        add(centerContainer, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadDashboardData());
        loadDashboardData();
    }

    private JPanel createMetricCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(new Color(248, 250, 252));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accentColor),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void loadDashboardData() {
        LocalDate today = LocalDate.now();
        List<Transaction> allTrx = transactionService.getAllTransactions();
        List<Product> allProducts = productService.getAllProducts();

        BigDecimal omzetHariIni = BigDecimal.ZERO;
        int countTrxHariIni = 0;

        for (Transaction t : allTrx) {
            if (t.getNoInvoice() != null && t.getTanggalWaktu().toLocalDate().equals(today)) {
                omzetHariIni = omzetHariIni.add(t.getTotalHarga());
                countTrxHariIni++;
            }
        }

        List<Product> lowStockProducts = allProducts.stream()
                .filter(p -> p.getStok() != null && p.getStokMinimum() != null && p.getStok() <= p.getStokMinimum())
                .toList();

        lblOmzetHariIni.setText(CurrencyFormatterUtil.formatRupiah(omzetHariIni));
        lblTrxHariIni.setText(countTrxHariIni + " Nota");
        lblTotalProduk.setText(allProducts.size() + " Item");
        lblStokMenipis.setText(lowStockProducts.size() + " Item");

        modelLowStock.setRowCount(0);
        for (Product p : lowStockProducts) {
            String kat = (p.getCategory() != null) ? p.getCategory().getNamaKategori() : "-";
            modelLowStock.addRow(new Object[]{
                    p.getKodeBarang(),
                    p.getNamaBarang(),
                    kat,
                    p.getSatuan(),
                    p.getStok(),
                    p.getStokMinimum()
            });
        }
    }
}
