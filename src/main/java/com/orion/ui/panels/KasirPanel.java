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
import com.orion.service.TransactionService.CartItem;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class KasirPanel extends JPanel {

    private final ProductService productService;
    private final TransactionService transactionService;

    private JTextField txtCariProduk, txtQty, txtUangBayar;
    private JComboBox<String> cmbMetode;
    private JLabel lblTotal, lblKembalian;
    private JTable tblProduk, tblKeranjang;
    private DefaultTableModel modelProduk, modelKeranjang;
    private JButton btnTambah, btnHapusItem, btnBatal, btnBayar, btnRefreshStok;

    private final List<CartItem> cart = new ArrayList<>();
    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(16, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        JLabel title = new JLabel("Kasir / Point of Sale (POS)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.add(title, BorderLayout.WEST);

        btnRefreshStok = new JButton("Refresh Stok Barang");
        btnRefreshStok.setFocusPainted(false);
        headerPanel.add(btnRefreshStok, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // SPLIT PANE: KIRI (KATALOG PRODUK) & KANAN (KERANJANG + BAYAR)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setResizeWeight(0.48);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);

        // ================= PANEL KIRI: PILIH PRODUK =================
        JPanel leftPanel = new JPanel(new BorderLayout(0, 10));
        leftPanel.setBackground(new Color(248, 250, 252));
        leftPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel searchBar = new JPanel(new BorderLayout(8, 0));
        searchBar.setOpaque(false);
        searchBar.add(new JLabel("Cari Kode / Nama:"), BorderLayout.WEST);
        txtCariProduk = new JTextField();
        txtCariProduk.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchBar.add(txtCariProduk, BorderLayout.CENTER);
        leftPanel.add(searchBar, BorderLayout.NORTH);

        modelProduk = new DefaultTableModel(new Object[]{"ID", "Kode", "Nama Barang", "Satuan", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblProduk = new JTable(modelProduk);
        tblProduk.setRowHeight(28);
        tblProduk.getColumnModel().getColumn(0).setMaxWidth(45);
        leftPanel.add(new JScrollPane(tblProduk), BorderLayout.CENTER);

        JPanel addCartBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        addCartBar.setOpaque(false);
        addCartBar.add(new JLabel("Qty:"));
        txtQty = new JTextField("1", 4);
        txtQty.setHorizontalAlignment(JTextField.CENTER);
        txtQty.setFont(new Font("Segoe UI", Font.BOLD, 14));

        btnTambah = new JButton("+ Tambah ke Keranjang");
        btnTambah.setBackground(new Color(18, 43, 41));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setFocusPainted(false);

        addCartBar.add(txtQty);
        addCartBar.add(btnTambah);
        leftPanel.add(addCartBar, BorderLayout.SOUTH);

        // ================= PANEL KANAN: KERANJANG & PEMBAYARAN =================
        JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
        rightPanel.setBackground(new Color(248, 250, 252));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);
        JLabel lblCartTitle = new JLabel("Keranjang Belanja");
        lblCartTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        cartHeader.add(lblCartTitle, BorderLayout.WEST);

        JPanel cartBtnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        cartBtnGroup.setOpaque(false);
        btnHapusItem = new JButton("Hapus Item");
        btnBatal = new JButton("Kosongkan");
        cartBtnGroup.add(btnHapusItem);
        cartBtnGroup.add(btnBatal);
        cartHeader.add(cartBtnGroup, BorderLayout.EAST);
        rightPanel.add(cartHeader, BorderLayout.NORTH);

        modelKeranjang = new DefaultTableModel(new Object[]{"Kode", "Nama Barang", "Satuan", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblKeranjang = new JTable(modelKeranjang);
        tblKeranjang.setRowHeight(28);
        rightPanel.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);

        // PANEL CHECKOUT BAWAH
        JPanel checkoutPanel = new JPanel(new GridLayout(4, 2, 10, 8));
        checkoutPanel.setBackground(Color.WHITE);
        checkoutPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        ));

        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTotal.setForeground(new Color(18, 43, 41));

        cmbMetode = new JComboBox<>(new String[]{"TUNAI", "QRIS", "TRANSFER"});
        txtUangBayar = new JTextField();
        txtUangBayar.setFont(new Font("Segoe UI", Font.BOLD, 16));
        CurrencyFormatterUtil.apply(txtUangBayar);
        
        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblKembalian.setForeground(new Color(22, 163, 74));

        checkoutPanel.add(new JLabel("TOTAL BELANJA:"));
        checkoutPanel.add(lblTotal);

        checkoutPanel.add(new JLabel("Metode Pembayaran:"));
        checkoutPanel.add(cmbMetode);

        checkoutPanel.add(new JLabel("Uang Bayar (Rp):"));
        checkoutPanel.add(txtUangBayar);

        checkoutPanel.add(new JLabel("Kembalian:"));
        checkoutPanel.add(lblKembalian);

        btnBayar = new JButton("PROSES PEMBAYARAN");
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnBayar.setBackground(new Color(22, 163, 74));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setPreferredSize(new Dimension(0, 44));
        btnBayar.setFocusPainted(false);

        JPanel southCheckout = new JPanel(new BorderLayout(0, 10));
        southCheckout.setOpaque(false);
        southCheckout.add(checkoutPanel, BorderLayout.CENTER);
        southCheckout.add(btnBayar, BorderLayout.SOUTH);

        rightPanel.add(southCheckout, BorderLayout.SOUTH);

        splitPane.setLeftComponent(leftPanel);
        splitPane.setRightComponent(rightPanel);
        add(splitPane, BorderLayout.CENTER);

        // ================= EVENT LISTENERS =================
        btnRefreshStok.addActionListener(e -> loadProductCatalog(""));

        txtCariProduk.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadProductCatalog(txtCariProduk.getText());
            }
        });

        btnTambah.addActionListener(e -> tambahKeKeranjang());
        btnHapusItem.addActionListener(e -> hapusItemKeranjang());
        btnBatal.addActionListener(e -> resetKasir());

        txtUangBayar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                hitungKembalian();
            }
        });

        btnBayar.addActionListener(e -> prosesCheckout());

        loadProductCatalog("");
    }

    private void loadProductCatalog(String keyword) {
        modelProduk.setRowCount(0);
        List<Product> products = productService.searchProducts(keyword);
        for (Product p : products) {
            modelProduk.addRow(new Object[]{
                    p.getId(),
                    p.getKodeBarang(),
                    p.getNamaBarang(),
                    p.getSatuan(),
                    CurrencyFormatterUtil.formatRupiah(p.getHargaJual()),
                    p.getStok()
            });
        }
    }

    private void tambahKeKeranjang() {
        int row = tblProduk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih produk dari tabel kiri terlebih dahulu!");
            return;
        }

        try {
            int qty = Integer.parseInt(txtQty.getText().trim());
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah (Qty) minimal 1!");
                return;
            }

            Integer productId = (Integer) modelProduk.getValueAt(row, 0);
            Product selectedProduct = productService.getAllProducts().stream()
                    .filter(p -> p.getId().equals(productId))
                    .findFirst()
                    .orElse(null);

            if (selectedProduct == null) return;

            // Cek apakah produk sudah ada di keranjang
            CartItem existing = cart.stream()
                    .filter(item -> item.product.getId().equals(productId))
                    .findFirst()
                    .orElse(null);

            int totalQtyDiminta = qty + (existing != null ? existing.qty : 0);
            if (totalQtyDiminta > selectedProduct.getStok()) {
                JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa stok: " + selectedProduct.getStok(),
                        "Stok Terbatas", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (existing != null) {
                existing.qty += qty;
            } else {
                cart.add(new CartItem(selectedProduct, qty));
            }

            txtQty.setText("1");
            refreshKeranjang();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Qty harus berupa angka!");
        }
    }

    private void hapusItemKeranjang() {
        int row = tblKeranjang.getSelectedRow();
        if (row != -1) {
            cart.remove(row);
            refreshKeranjang();
        }
    }

    private void refreshKeranjang() {
        modelKeranjang.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem item : cart) {
            BigDecimal sub = item.getSubtotal();
            total = total.add(sub);
            modelKeranjang.addRow(new Object[]{
                    item.product.getKodeBarang(),
                    item.product.getNamaBarang(),
                    item.product.getSatuan(),
                    CurrencyFormatterUtil.formatRupiah(item.product.getHargaJual()),
                    item.qty,
                    CurrencyFormatterUtil.formatRupiah(sub)
            });
        }

        lblTotal.setText(rupiahFormat.format(total));
        hitungKembalian();
    }

    private BigDecimal getTotalBelanja() {
        return cart.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void hitungKembalian() {
        try {
            BigDecimal total = cart.stream()
                    .map(TransactionService.CartItem::getSubtotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal bayar = CurrencyFormatterUtil.parseToBigDecimal(txtUangBayar.getText());
            BigDecimal kembalian = bayar.subtract(total);

            if (kembalian.compareTo(BigDecimal.ZERO) >= 0) {
                lblKembalian.setText(CurrencyFormatterUtil.formatRupiah(kembalian));
                lblKembalian.setForeground(new Color(22, 163, 74));
            } else {
                lblKembalian.setText("Kurang " + CurrencyFormatterUtil.formatRupiah(kembalian.abs()));
                lblKembalian.setForeground(new Color(220, 38, 38));
            }
        } catch (Exception e) {
            lblKembalian.setText("Rp 0");
        }
    }

    private void prosesCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!");
            return;
        }

        try {
            BigDecimal uangBayar = CurrencyFormatterUtil.parseToBigDecimal(txtUangBayar.getText());
            String metode = cmbMetode.getSelectedItem().toString();

            Transaction savedTrx = transactionService.checkout(cart, uangBayar, metode, null);

            JOptionPane.showMessageDialog(this,
                    """
                    Transaksi Berhasil!
                    No. Struk : """ + savedTrx.getNoInvoice() + "\n"
                            + "Total     : " + CurrencyFormatterUtil.formatRupiah(savedTrx.getTotalHarga()) + "\n"
                            + "Bayar     : " + CurrencyFormatterUtil.formatRupiah(savedTrx.getUangBayar()) + "\n"
                            + "Kembalian : " + CurrencyFormatterUtil.formatRupiah(savedTrx.getKembalian()),
                    "Pembayaran Sukses", JOptionPane.INFORMATION_MESSAGE);

            resetKasir();
            loadProductCatalog(txtCariProduk.getText());
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal uang bayar yang valid!", "Input Salah", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void resetKasir() {
        cart.clear();
        txtUangBayar.setText("");
        refreshKeranjang();
    }
}
