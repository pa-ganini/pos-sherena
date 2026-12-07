/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui.panels;

import com.orion.util.CurrencyFormatterUtil;
import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.service.CategoryService;
import com.orion.service.ProductService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class ProductPanel extends JPanel {

    private final ProductService productService;
    private final CategoryService categoryService;

    private JTextField txtKode, txtNama, txtHargaJual, txtStok, txtStokMin, txtCari;
    private JComboBox<CategoryItem> cmbKategori;
    private JComboBox<String> cmbSatuan;
    private JButton btnSimpan, btnHapus, btnReset, btnRefresh;
    private JTable table;
    private DefaultTableModel tableModel;

    private Integer selectedId = null;
    private List<Product> currentProducts = new java.util.ArrayList<>();
    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // 1. HEADER & FORM INPUT
        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Manajemen Produk ATK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        topPanel.add(title, BorderLayout.NORTH);

        JPanel formContainer = new JPanel(new BorderLayout(0, 10));
        formContainer.setBackground(new Color(248, 250, 252));
        formContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JPanel gridForm = new JPanel(new GridLayout(4, 4, 12, 10));
        gridForm.setOpaque(false);

        txtKode = new JTextField();
        txtNama = new JTextField();
        cmbSatuan = new JComboBox<>(new String[]{"Pcs", "Pack", "Box", "Rim", "Lusin", "Botol", "Roll", "Set"});
        cmbSatuan.setEditable(true);
        cmbKategori = new JComboBox<>();
        txtHargaJual = new JTextField();
        CurrencyFormatterUtil.apply(txtHargaJual);
        txtStok = new JTextField();
        txtStokMin = new JTextField("5");

        gridForm.add(new JLabel("Kode Barang:"));
        gridForm.add(txtKode);
        gridForm.add(new JLabel("Harga Jual (Rp):"));
        gridForm.add(txtHargaJual);

        gridForm.add(new JLabel("Nama Barang:"));
        gridForm.add(txtNama);
        gridForm.add(new JLabel("Stok Awal:"));
        gridForm.add(txtStok);

        gridForm.add(new JLabel("Kategori:"));
        gridForm.add(cmbKategori);
        gridForm.add(new JLabel("Stok Minimum:"));
        gridForm.add(txtStokMin);

        gridForm.add(new JLabel("Satuan:"));
        gridForm.add(cmbSatuan);
        gridForm.add(new JLabel("")); // Slot kosong penyeimbang grid
        gridForm.add(new JLabel(""));
        

        formContainer.add(gridForm, BorderLayout.CENTER);

        // Baris Tombol Aksi & Pencarian
        JPanel actionBar = new JPanel(new BorderLayout());
        actionBar.setOpaque(false);

        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftButtons.setOpaque(false);

        btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(18, 43, 41));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);

        btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(220, 38, 38));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFocusPainted(false);
        btnHapus.setEnabled(false);

        btnReset = new JButton("Reset");
        btnReset.setFocusPainted(false);

        btnRefresh = new JButton("Refresh Data");
        btnRefresh.setFocusPainted(false);

        leftButtons.add(btnSimpan);
        leftButtons.add(btnHapus);
        leftButtons.add(btnReset);
        leftButtons.add(btnRefresh);

        JPanel rightSearch = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightSearch.setOpaque(false);
        rightSearch.add(new JLabel("Cari Barang:"));
        txtCari = new JTextField(18);
        rightSearch.add(txtCari);

        actionBar.add(leftButtons, BorderLayout.WEST);
        actionBar.add(rightSearch, BorderLayout.EAST);

        formContainer.add(actionBar, BorderLayout.SOUTH);
        topPanel.add(formContainer, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 2. TABEL PRODUK
        tableModel = new DefaultTableModel(
                new Object[]{"NO", "Kode", "Nama Barang", "Kategori", "Satuan", "Harga Beli", "Harga Jual", "Stok", "Min. Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getColumnModel().getColumn(0).setMaxWidth(55);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. EVENT LISTENERS
        btnSimpan.addActionListener(e -> simpanData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());
        btnRefresh.addActionListener(e -> {
            loadCategories();
            loadTableData("");
        });

        txtCari.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                loadTableData(txtCari.getText());
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0 && currentProducts != null && row < currentProducts.size()) {
                    Product selected = currentProducts.get(row);
                    selectedId = selected.getId();
                    txtKode.setText(selected.getKodeBarang());
                    txtNama.setText(selected.getNamaBarang());

                    if (selected.getCategory() != null) {
                        String namaKat = selected.getCategory().getNamaKategori();
                        for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                            if (cmbKategori.getItemAt(i).category.getNamaKategori().equals(namaKat)) {
                                cmbKategori.setSelectedIndex(i);
                                break;
                            }
                        }
                    }

                    cmbSatuan.setSelectedItem(selected.getSatuan());
                    txtHargaJual.setText(CurrencyFormatterUtil.formatNumber(selected.getHargaJual()));
                    txtStok.setText(String.valueOf(selected.getStok()));
                    txtStokMin.setText(String.valueOf(selected.getStokMinimum()));
                    
                    btnSimpan.setText("Update");
                    btnHapus.setEnabled(true);
                }
            }
        });

        loadCategories();
        loadTableData("");
    }

    private void loadCategories() {
        cmbKategori.removeAllItems();
        for (Category c : categoryService.getAllCategories()) {
            cmbKategori.addItem(new CategoryItem(c));
        }
    }

    private void loadTableData(String keyword) {
        tableModel.setRowCount(0);
        currentProducts = productService.searchProducts(keyword);
        int no = 1;
        for (Product p : currentProducts) {
            String kat = (p.getCategory() != null) ? p.getCategory().getNamaKategori() : "-";
            tableModel.addRow(new Object[]{
                    no++,
                    p.getKodeBarang(),
                    p.getNamaBarang(),
                    kat,
                    p.getSatuan(),
                    CurrencyFormatterUtil.formatRupiah(p.getHargaJual()),
                    p.getStok(),
                    p.getStokMinimum()
            });
        }
    }

    private void simpanData() {
        try {
            CategoryItem selectedKat = (CategoryItem) cmbKategori.getSelectedItem();
            Category kat = (selectedKat != null) ? selectedKat.category : null;
            String satuan = (cmbSatuan.getSelectedItem() != null) ? cmbSatuan.getSelectedItem().toString() : "";
            BigDecimal hargaJual = CurrencyFormatterUtil.parseToBigDecimal(txtHargaJual.getText());
            Integer stok = Integer.parseInt(txtStok.getText().trim());
            Integer stokMin = Integer.parseInt(txtStokMin.getText().trim());

            productService.saveProduct(selectedId, txtKode.getText(), txtNama.getText(),kat,satuan,
                     hargaJual, stok, stokMin);

            JOptionPane.showMessageDialog(this, "Data produk berhasil disimpan!");
            resetForm();
            loadTableData(txtCari.getText());
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka yang valid!", "Input Salah", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus produk ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                productService.deleteProduct(selectedId);
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                resetForm();
                loadTableData(txtCari.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus (produk mungkin sudah pernah tercatat di transaksi).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = null;
        txtKode.setText("");
        txtNama.setText("");
        txtHargaJual.setText("");
        txtStok.setText("");
        txtStokMin.setText("5");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        table.clearSelection();
    }

    // Pembungkus agar JComboBox menampilkan nama kategori dengan rapi
    private static class CategoryItem {
        final Category category;
        CategoryItem(Category category) { this.category = category; }
        @Override
        public String toString() { return category.getNamaKategori(); }
    }
}