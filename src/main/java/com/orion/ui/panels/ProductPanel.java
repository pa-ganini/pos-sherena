package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.repository.CategoryRepository;
import com.orion.service.ProductService;
import com.orion.util.CurrencyFormatterUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductPanel extends JPanel {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    private JTextField txtKode, txtNama, txtHargaJual, txtStok, txtStokMin, txtSearch;
    private JComboBox<CategoryItem> cmbKategori;
    private JComboBox<String> cmbSatuan;
    private JButton btnSimpan, btnReset, btnHapus, btnRefresh;

    private JTable table;
    private DefaultTableModel tableModel;

    private Integer selectedId = null;
    private List<Product> currentProducts = new ArrayList<>();

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);

    @PostConstruct
    public void initUI() {
        setLayout(new GridBagLayout());
        setBackground(PAGE_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // ==========================================
        // 1. KARTU KIRI: FORM TAMBAH / UBAH PRODUK
        // ==========================================
        JPanel leftCard = createFormCard();
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 18);
        add(leftCard, gbc);

        // ==========================================
        // 2. KARTU KANAN: SEARCH BAR + TABEL PRODUK
        // ==========================================
        JPanel rightCard = createTableCard();
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(rightCard, gbc);

        // Muat data awal
        loadCategories();
        loadTableData("");
    }

    // ==========================================
    // KARTU KIRI: FORM INPUT MODERN
    // ==========================================
    private JPanel createFormCard() {
        JPanel card = createRoundedWhiteCard();
        card.setPreferredSize(new Dimension(360, 0));
        card.setMinimumSize(new Dimension(340, 0));
        card.setLayout(new BorderLayout());

        JPanel formContent = new JPanel();
        formContent.setOpaque(false);
        formContent.setLayout(new BoxLayout(formContent, BoxLayout.Y_AXIS));

        JLabel lblFormTitle = new JLabel("Tambah / Ubah Produk");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormTitle.setForeground(new Color(24, 34, 48));
        lblFormTitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        formContent.add(lblFormTitle);
        formContent.add(Box.createVerticalStrut(16));

        // 1. Kode Barang
        txtKode = createStyledTextField("Contoh: ATK-01");
        formContent.add(createFieldGroup("Kode barang", txtKode));
        formContent.add(Box.createVerticalStrut(12));

        // 2. Nama Barang
        txtNama = createStyledTextField("Masukkan nama barang");
        formContent.add(createFieldGroup("Nama barang", txtNama));
        formContent.add(Box.createVerticalStrut(12));

        // 3. Baris 2 Kolom: Kategori & Satuan
        cmbKategori = new JComboBox<>();
        styleComboBox(cmbKategori);

        cmbSatuan = new JComboBox<>(new String[]{"Pcs", "Pack", "Box", "Lusin", "Rim", "Unit", "Set"});
        cmbSatuan.setEditable(true);
        styleComboBox(cmbSatuan);

        JPanel rowKatSatuan = new JPanel(new GridLayout(1, 2, 10, 0));
        rowKatSatuan.setOpaque(false);
        rowKatSatuan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowKatSatuan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        rowKatSatuan.add(createFieldGroup("Kategori", cmbKategori));
        rowKatSatuan.add(createFieldGroup("Satuan", cmbSatuan));
        formContent.add(rowKatSatuan);
        formContent.add(Box.createVerticalStrut(12));

        // 4. Harga Jual (Full Width agar lega tanpa Harga Beli)
        txtHargaJual = createStyledTextField("0");
        txtHargaJual.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String digits = txtHargaJual.getText().replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    txtHargaJual.setText(CurrencyFormatterUtil.formatNumber(new BigDecimal(digits)));
                }
            }
        });
        formContent.add(createFieldGroup("Harga jual (Rp)", txtHargaJual));
        formContent.add(Box.createVerticalStrut(12));

        // 5. Baris 2 Kolom: Stok Awal & Stok Minimum
        txtStok = createStyledTextField("0");
        txtStokMin = createStyledTextField("5");
        txtStokMin.setText("5");

        JPanel rowStok = new JPanel(new GridLayout(1, 2, 10, 0));
        rowStok.setOpaque(false);
        rowStok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowStok.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        rowStok.add(createFieldGroup("Stok awal", txtStok));
        rowStok.add(createFieldGroup("Stok minimum", txtStokMin));
        formContent.add(rowStok);
        formContent.add(Box.createVerticalStrut(22));

        // 6. Tombol Simpan & Reset (Bersebelahan)
        JPanel actionRow = new JPanel(new GridBagLayout());
        actionRow.setOpaque(false);
        actionRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        actionRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        GridBagConstraints gbcBtn = new GridBagConstraints();
        gbcBtn.fill = GridBagConstraints.BOTH;
        gbcBtn.gridy = 0;
        gbcBtn.weighty = 1.0;

        btnSimpan = new JButton("Simpan");
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setBackground(PRIMARY_BLUE);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpan.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0;");
        btnSimpan.addActionListener(e -> simpanData());

        btnReset = new JButton("Reset");
        btnReset.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnReset.setBackground(Color.WHITE);
        btnReset.setForeground(new Color(71, 85, 105));
        btnReset.setFocusPainted(false);
        btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReset.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1;");
        btnReset.addActionListener(e -> resetForm());

        gbcBtn.gridx = 0;
        gbcBtn.weightx = 0.72;
        gbcBtn.insets = new Insets(0, 0, 0, 8);
        actionRow.add(btnSimpan, gbcBtn);

        gbcBtn.gridx = 1;
        gbcBtn.weightx = 0.28;
        gbcBtn.insets = new Insets(0, 0, 0, 0);
        actionRow.add(btnReset, gbcBtn);

        formContent.add(actionRow);
        formContent.add(Box.createVerticalStrut(10));

        // 7. Tombol Hapus Produk (Outline Merah Penuh di Bawah)
        btnHapus = new JButton("Hapus produk");
        btnHapus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnHapus.setPreferredSize(new Dimension(0, 38));
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnHapus.setBackground(new Color(254, 242, 242));
        btnHapus.setForeground(new Color(220, 38, 38));
        btnHapus.setFocusPainted(false);
        btnHapus.setEnabled(false);
        btnHapus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHapus.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btnHapus.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #FECACA;");
        btnHapus.addActionListener(e -> hapusData());

        formContent.add(btnHapus);
        formContent.add(Box.createVerticalGlue());

        card.add(formContent, BorderLayout.CENTER);
        return card;
    }

    // ==========================================
    // KARTU KANAN: SEARCH BAR + TABEL PRODUK
    // ==========================================
    private JPanel createTableCard() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        // 1. Kotak Pencarian Atas (Card Putih Melengkung)
        JPanel searchCard = createRoundedWhiteCard();
        searchCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        searchCard.setLayout(new BorderLayout(10, 0));

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(0, 36));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari barang berdasarkan kode atau nama...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 0,10,0,10;");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadTableData(txtSearch.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { loadTableData(txtSearch.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { loadTableData(txtSearch.getText()); }
        });

        btnRefresh = new JButton("Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setForeground(PRIMARY_BLUE);
        btnRefresh.setBackground(new Color(239, 246, 255));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 6,14,6,14;");
        btnRefresh.addActionListener(e -> {
            loadCategories();
            loadTableData(txtSearch.getText());
        });

        searchCard.add(txtSearch, BorderLayout.CENTER);
        searchCard.add(btnRefresh, BorderLayout.EAST);
        wrapper.add(searchCard, BorderLayout.NORTH);

        // 2. Kartu Tabel Produk
        JPanel tableCard = createRoundedWhiteCard();
        tableCard.setLayout(new BorderLayout());

        // Kolom sudah disinkronkan tanpa Harga Beli
        String[] columns = {"No", "Kode", "Nama Barang", "Kategori", "Satuan", "Harga Jual", "Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(42);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(239, 246, 255));
        table.setSelectionForeground(new Color(24, 34, 48));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(Color.WHITE);
        table.getTableHeader().setForeground(new Color(100, 116, 139));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        // Lebar kolom proporsional
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setPreferredWidth(105);
        table.getColumnModel().getColumn(6).setPreferredWidth(120);

        // Bold untuk kolom Kode & Badge Pill untuk kolom Stok
        DefaultTableCellRenderer boldRenderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                return lbl;
            }
        };
        table.getColumnModel().getColumn(1).setCellRenderer(boldRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(new StockBadgeRenderer());

        // Event Klik Baris Tabel -> Isi Form Kiri untuk Edit/Hapus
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

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        wrapper.add(tableCard, BorderLayout.CENTER);
        return wrapper;
    }

    // ==========================================
    // HELPER UI KOMPONEN
    // ==========================================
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
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return card;
    }

    private JPanel createFieldGroup(String labelText, JComponent input) {
        JPanel group = new JPanel(new BorderLayout(0, 5));
        group.setOpaque(false);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        group.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(new Color(71, 85, 105));

        group.add(lbl, BorderLayout.NORTH);
        group.add(input, BorderLayout.CENTER);
        return group;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(0, 38));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1; margin: 0,10,0,10;");
        return tf;
    }

    private void styleComboBox(JComboBox<?> cmb) {
        cmb.setPreferredSize(new Dimension(0, 38));
        cmb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmb.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1;");
    }

    // ==========================================
    // LOGIKA CRUD & LOAD DATA
    // ==========================================
    public void loadCategories() {
        cmbKategori.removeAllItems();
        List<Category> categories = categoryRepository.findAll();
        for (Category c : categories) {
            cmbKategori.addItem(new CategoryItem(c));
        }
    }

    public void loadTableData(String keyword) {
        tableModel.setRowCount(0);
        currentProducts = productService.searchProducts(keyword);
        int no = 1;
        for (Product p : currentProducts) {
            String kat = (p.getCategory() != null) ? p.getCategory().getNamaKategori() : "-";
            int stok = p.getStok() != null ? p.getStok() : 0;
            int min = p.getStokMinimum() != null ? p.getStokMinimum() : 0;

            String statusStok = (stok <= min) ? (stok + " • menipis") : String.valueOf(stok);

            tableModel.addRow(new Object[]{
                    no++,
                    p.getKodeBarang(),
                    p.getNamaBarang(),
                    kat,
                    p.getSatuan(),
                    CurrencyFormatterUtil.formatRupiah(p.getHargaJual()),
                    statusStok
            });
        }
    }

    private void simpanData() {
        try {
            CategoryItem selectedCat = (CategoryItem) cmbKategori.getSelectedItem();
            Category category = (selectedCat != null) ? selectedCat.category : null;
            String satuan = (cmbSatuan.getSelectedItem() != null) ? cmbSatuan.getSelectedItem().toString().trim() : "";

            String cleanHarga = txtHargaJual.getText().replaceAll("[^0-9]", "");
            if (cleanHarga.isEmpty()) {
                throw new IllegalArgumentException("Harga jual wajib diisi!");
            }
            BigDecimal hargaJual = new BigDecimal(cleanHarga);
            Integer stok = Integer.parseInt(txtStok.getText().trim());
            Integer stokMin = Integer.parseInt(txtStokMin.getText().trim());

            productService.saveProduct(
                    selectedId,
                    txtKode.getText(),
                    txtNama.getText(),
                    category,
                    satuan,
                    hargaJual,
                    stok,
                    stokMin
            );

            JOptionPane.showMessageDialog(this,
                    (selectedId == null) ? "Produk baru berhasil disimpan!" : "Data produk berhasil diperbarui!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

            resetForm();
            loadTableData(txtSearch.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Pastikan Harga Jual, Stok Awal, dan Stok Minimum berupa angka valid!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus produk '" + txtNama.getText() + "'?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                productService.deleteProduct(selectedId);
                JOptionPane.showMessageDialog(this, "Produk berhasil dihapus!");
                resetForm();
                loadTableData(txtSearch.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = null;
        txtKode.setText("");
        txtNama.setText("");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        cmbSatuan.setSelectedItem("Pcs");
        txtHargaJual.setText("");
        txtStok.setText("");
        txtStokMin.setText("5");

        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        table.clearSelection();
    }

    // ==========================================
    // RENDERER BADGE PILL UNTUK KOLOM STOK
    // ==========================================
    private static class StockBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value != null ? value.toString() : "0";
            boolean isLow = text.contains("menipis");

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 7));
            cell.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

            JLabel pill = new JLabel("  " + text + "  ") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(isLow ? new Color(254, 226, 226) : new Color(220, 252, 231));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setForeground(isLow ? new Color(220, 38, 38) : new Color(22, 163, 74));
            pill.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

            cell.add(pill);
            return cell;
        }
    }

    private static class CategoryItem {
        final Category category;
        CategoryItem(Category category) { this.category = category; }
        @Override public String toString() { return category.getNamaKategori(); }
    }
}