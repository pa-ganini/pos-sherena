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
import com.orion.event.DataChangedEvent;
import org.springframework.context.event.EventListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProductPanel extends JPanel {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;

    // Field Card 1: Data Produk
    private JTextField txtKode, txtNama, txtHargaJual, txtStok, txtStokMin, txtSearch;
    private JComboBox<CategoryItem> cmbKategori;
    private JComboBox<String> cmbSatuan;
    private JButton btnSimpan, btnReset, btnRefresh;

    // Field Card 2: Restock & Harga Beli
    private JLabel lblRestockProduk, lblRestockPreview;
    private JComboBox<String> cmbRestockSatuanBeli;
    private JTextField txtRestockIsi, txtRestockJumlah, txtRestockHargaBeli;
    private JButton btnRestock;

    private JTable table;
    private DefaultTableModel tableModel;

    private Integer selectedId = null;
    private List<Product> currentProducts = new ArrayList<>();

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);
    
    @EventListener
    public void onDataChanged(DataChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            if (event.getType() == DataChangedEvent.Type.PRODUCT) {
                loadTableData(txtSearch.getText());
                if (selectedId != null) {
                    currentProducts.stream()
                            .filter(p -> p.getId().equals(selectedId))
                            .findFirst()
                            .ifPresent(p -> txtStok.setText(String.valueOf(p.getStok())));
                }
            } else if (event.getType() == DataChangedEvent.Type.CATEGORY) {
                loadCategories();
                loadTableData(txtSearch.getText());
            }
        });
    }
    
    @PostConstruct
    public void initUI() {
        setLayout(new GridBagLayout());
        setBackground(PAGE_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // ==========================================
        // 1. KOLOM KIRI: CARD DATA PRODUK + CARD RESTOCK
        // ==========================================
        JPanel leftWrapper = new JPanel();
        leftWrapper.setOpaque(false);
        leftWrapper.setLayout(new BoxLayout(leftWrapper, BoxLayout.Y_AXIS));
        leftWrapper.add(createFormCard());
        leftWrapper.add(Box.createVerticalStrut(14));
        leftWrapper.add(createRestockCard());

        JScrollPane leftScroll = new JScrollPane(leftWrapper);
        leftScroll.setBorder(BorderFactory.createEmptyBorder());
        leftScroll.setOpaque(false);
        leftScroll.getViewport().setOpaque(false);
        leftScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftScroll.setPreferredSize(new Dimension(375, 0));
        leftScroll.setMinimumSize(new Dimension(350, 0));

        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 18);
        add(leftScroll, gbc);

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
    // CARD 1 (ATAS): FORM DATA PRODUK
    // ==========================================
    private JPanel createFormCard() {
        JPanel card = createRoundedWhiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel lblFormTitle = new JLabel("Tambah / Ubah Produk");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormTitle.setForeground(new Color(24, 34, 48));
        lblFormTitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        card.add(lblFormTitle);
        card.add(Box.createVerticalStrut(14));

        // 1. Kode Barang
        txtKode = createStyledTextField("Contoh: ATK-01");
        card.add(createFieldGroup("Kode barang", txtKode));
        card.add(Box.createVerticalStrut(10));

        // 2. Nama Barang
        txtNama = createStyledTextField("Masukkan nama barang");
        card.add(createFieldGroup("Nama barang", txtNama));
        card.add(Box.createVerticalStrut(10));

        // 3. Baris 2 Kolom: Kategori & Satuan Jual (Terkecil)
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
        rowKatSatuan.add(createFieldGroup("Satuan jual", cmbSatuan));
        card.add(rowKatSatuan);
        card.add(Box.createVerticalStrut(10));

        // 4. Harga Jual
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
        card.add(createFieldGroup("Harga jual per satuan (Rp)", txtHargaJual));
        card.add(Box.createVerticalStrut(10));

        // 5. Baris 2 Kolom: Stok Awal & Stok Minimum
        txtStok = createStyledTextField("0");
        txtStok.setText("0");
        txtStok.setEditable(false);
        txtStok.setFocusable(false);
        txtStok.setBackground(new Color(241, 245, 249));
        txtStok.setForeground(new Color(100, 116, 139));
        txtStok.setToolTipText("Stok hanya berubah otomatis dari Barang Masuk atau Transaksi Kasir");
        txtStokMin = createStyledTextField("5");
        txtStokMin.setText("5");

        JPanel rowStok = new JPanel(new GridLayout(1, 2, 10, 0));
        rowStok.setOpaque(false);
        rowStok.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowStok.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        rowStok.add(createFieldGroup("Stok saat ini", txtStok));
        rowStok.add(createFieldGroup("Stok minimum", txtStokMin));
        card.add(rowStok);
        card.add(Box.createVerticalStrut(16));

        // 6. Tombol Simpan & Reset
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

        card.add(actionRow);
        return card;
    }

    // ==========================================
    // CARD 2 (BAWAH): RESTOCK & HARGA BELI
    // ==========================================
    private JPanel createRestockCard() {
        JPanel card = createRoundedWhiteCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel lblTitle = new JLabel("Barang Masuk & Harga Beli");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(new Color(24, 34, 48));
        lblTitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        lblRestockProduk = new JLabel("Pilih produk di tabel kanan terlebih dahulu");
        lblRestockProduk.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRestockProduk.setForeground(PRIMARY_BLUE);
        lblRestockProduk.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        cmbRestockSatuanBeli = new JComboBox<>(new String[]{"Pack", "Dus", "Box", "Lusin", "Rim", "Pcs"});
        cmbRestockSatuanBeli.setEditable(true);
        styleComboBox(cmbRestockSatuanBeli);

        txtRestockIsi = createStyledTextField("1");
        txtRestockIsi.setText("1");

        JPanel rowSatuan = new JPanel(new GridLayout(1, 2, 10, 0));
        rowSatuan.setOpaque(false);
        rowSatuan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowSatuan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        rowSatuan.add(createFieldGroup("Satuan beli", cmbRestockSatuanBeli));
        rowSatuan.add(createFieldGroup("Isi per satuan", txtRestockIsi));

        txtRestockJumlah = createStyledTextField("1");
        txtRestockHargaBeli = createStyledTextField("0");
        txtRestockHargaBeli.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String digits = txtRestockHargaBeli.getText().replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    txtRestockHargaBeli.setText(CurrencyFormatterUtil.formatNumber(new BigDecimal(digits)));
                }
                updateRestockPreview();
            }
        });
        txtRestockJumlah.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) { updateRestockPreview(); }
        });
        txtRestockIsi.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override public void keyReleased(java.awt.event.KeyEvent e) { updateRestockPreview(); }
        });

        JPanel rowInput = new JPanel(new GridLayout(1, 2, 10, 0));
        rowInput.setOpaque(false);
        rowInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        rowInput.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        rowInput.add(createFieldGroup("Jumlah beli", txtRestockJumlah));
        rowInput.add(createFieldGroup("Harga beli/satuan (Rp)", txtRestockHargaBeli));

        lblRestockPreview = new JLabel("HPP/Pcs baru: Rp 0 | Tambah stok: +0");
        lblRestockPreview.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblRestockPreview.setForeground(new Color(100, 116, 139));
        lblRestockPreview.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        btnRestock = new JButton("Simpan Barang Masuk");
        btnRestock.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRestock.setBackground(new Color(22, 163, 74));
        btnRestock.setForeground(Color.WHITE);
        btnRestock.setFocusPainted(false);
        btnRestock.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRestock.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnRestock.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btnRestock.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0;");
        btnRestock.addActionListener(e -> prosesRestock());

        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(lblRestockProduk);
        card.add(Box.createVerticalStrut(12));
        card.add(rowSatuan);
        card.add(Box.createVerticalStrut(10));
        card.add(rowInput);
        card.add(Box.createVerticalStrut(8));
        card.add(lblRestockPreview);
        card.add(Box.createVerticalStrut(12));
        card.add(btnRestock);

        return card;
    }

    // ==========================================
    // KARTU KANAN: SEARCH BAR + TABEL PRODUK
    // ==========================================
    private JPanel createTableCard() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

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

        JPanel tableCard = createRoundedWhiteCard();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"No", "Kode", "Nama Barang", "Kategori", "Satuan", "Harga Beli", "Harga Jual", "Margin", "Stok"};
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

        table.getColumnModel().getColumn(0).setMaxWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(75);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(65);
        table.getColumnModel().getColumn(5).setPreferredWidth(95);
        table.getColumnModel().getColumn(6).setPreferredWidth(95);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);
        table.getColumnModel().getColumn(8).setPreferredWidth(105);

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
        table.getColumnModel().getColumn(8).setCellRenderer(new StockBadgeRenderer());

        // Event Klik Baris Tabel -> Isi Card Data Produk & Card Restock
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

                    // Sinkronkan ke Card Restock di bawah
                    lblRestockProduk.setText("Produk: " + selected.getKodeBarang() + " - " + selected.getNamaBarang());
                    cmbRestockSatuanBeli.setSelectedItem(
                            selected.getSatuanBeli() != null && !selected.getSatuanBeli().isEmpty()
                                    ? selected.getSatuanBeli() : "Pack");
                    txtRestockIsi.setText(String.valueOf(
                            selected.getIsiPerSatuanBeli() != null && selected.getIsiPerSatuanBeli() > 0
                                    ? selected.getIsiPerSatuanBeli() : 1));
                    updateRestockPreview();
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
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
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
    // LOGIKA CRUD, RESTOCK & LOAD DATA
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
            String marginText = p.getMarginPersen() + "%";

            tableModel.addRow(new Object[]{
                    no++,
                    p.getKodeBarang(),
                    p.getNamaBarang(),
                    kat,
                    p.getSatuan(),
                    CurrencyFormatterUtil.formatRupiah(p.getHargaBeli() != null ? p.getHargaBeli() : BigDecimal.ZERO),
                    CurrencyFormatterUtil.formatRupiah(p.getHargaJual()),
                    marginText,
                    statusStok
            });
        }
    }

    private void simpanData() {
        try {
            CategoryItem selectedCat = (CategoryItem) cmbKategori.getSelectedItem();
            Category category = (selectedCat != null) ? selectedCat.category : null;
            String satuan = (cmbSatuan.getSelectedItem() != null) ? cmbSatuan.getSelectedItem().toString().trim() : "";

            String cleanHargaJual = txtHargaJual.getText().replaceAll("[^0-9]", "");
            if (cleanHargaJual.isEmpty()) {
                throw new IllegalArgumentException("Harga jual wajib diisi!");
            }
            BigDecimal hargaJual = new BigDecimal(cleanHargaJual);
            Integer stok = txtStok.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtStok.getText().trim());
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
            JOptionPane.showMessageDialog(this, "Pastikan Harga Jual, Stok, dan Stok Minimum berupa angka valid!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void updateRestockPreview() {
        try {
            int jml = Integer.parseInt(txtRestockJumlah.getText().trim());
            int isi = Integer.parseInt(txtRestockIsi.getText().trim());
            String cleanHarga = txtRestockHargaBeli.getText().replaceAll("[^0-9]", "");
            BigDecimal hargaPack = cleanHarga.isEmpty() ? BigDecimal.ZERO : new BigDecimal(cleanHarga);
            if (jml > 0 && isi > 0 && hargaPack.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal hppPcs = hargaPack.divide(BigDecimal.valueOf(isi), 2, RoundingMode.HALF_UP);
                lblRestockPreview.setText("HPP/Pcs baru: " + CurrencyFormatterUtil.formatRupiah(hppPcs)
                        + " | Tambah stok: +" + (jml * isi));
                return;
            }
        } catch (Exception ignored) {
        }
        lblRestockPreview.setText("HPP/Pcs baru: Rp 0 | Tambah stok: +0");
    }

    private void prosesRestock() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih produk terlebih dahulu dari tabel di kanan!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int jumlah = Integer.parseInt(txtRestockJumlah.getText().trim());
            int isi = Integer.parseInt(txtRestockIsi.getText().trim());
            String satuanBeli = cmbRestockSatuanBeli.getSelectedItem() != null
                    ? cmbRestockSatuanBeli.getSelectedItem().toString().trim() : "Pcs";
            String cleanHarga = txtRestockHargaBeli.getText().replaceAll("[^0-9]", "");
            if (cleanHarga.isEmpty()) {
                throw new IllegalArgumentException("Harga beli wajib diisi!");
            }
            BigDecimal hargaPerSatuan = new BigDecimal(cleanHarga);

            // Popup konfirmasi sebelum simpan (pencegah typo)
            int totalMasuk = jumlah * isi;
            BigDecimal totalModal = hargaPerSatuan.multiply(BigDecimal.valueOf(jumlah));
            String pesan = "Pastikan data barang masuk sudah benar:\n\n"
                    + "Produk      : " + txtNama.getText() + "\n"
                    + "Beli        : " + jumlah + " " + satuanBeli + " (isi " + isi + ")\n"
                    + "Stok Masuk  : +" + totalMasuk + "\n"
                    + "Harga Beli  : " + CurrencyFormatterUtil.formatRupiah(hargaPerSatuan) + " / " + satuanBeli + "\n"
                    + "Total Modal : " + CurrencyFormatterUtil.formatRupiah(totalModal);

            int konfirmasi = JOptionPane.showConfirmDialog(
                    this, pesan, "Konfirmasi Barang Masuk", JOptionPane.YES_NO_OPTION);
            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            Product updated = productService.restockProduk(selectedId, jumlah, hargaPerSatuan, satuanBeli, isi);

            txtStok.setText(String.valueOf(updated.getStok()));

            JOptionPane.showMessageDialog(this,
                    "Barang masuk berhasil!\nStok baru: " + updated.getStok() + " " + updated.getSatuan()
                    + "\nHPP baru: " + CurrencyFormatterUtil.formatRupiah(updated.getHargaBeli()),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

            txtRestockJumlah.setText("");
            txtRestockHargaBeli.setText("");
            lblRestockPreview.setText("HPP/Pcs baru: Rp 0 | Tambah stok: +0");
            loadTableData(txtSearch.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah, Isi per satuan, dan Harga beli harus berupa angka valid!", "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void resetForm() {
        selectedId = null;
        txtKode.setText("");
        txtNama.setText("");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        cmbSatuan.setSelectedItem("Pcs");
        txtHargaJual.setText("");
        txtStok.setText("0");
        txtStokMin.setText("5");

        lblRestockProduk.setText("Pilih produk di tabel kanan terlebih dahulu");
        cmbRestockSatuanBeli.setSelectedItem("Pack");
        txtRestockIsi.setText("1");
        txtRestockJumlah.setText("");
        txtRestockHargaBeli.setText("");
        lblRestockPreview.setText("HPP/Pcs baru: Rp 0 | Tambah stok: +0");

        btnSimpan.setText("Simpan");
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