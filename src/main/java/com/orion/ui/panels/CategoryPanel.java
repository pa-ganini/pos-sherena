package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.repository.CategoryRepository;
import com.orion.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class CategoryPanel extends JPanel {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    private JLabel lblFormTitle;
    private JTextField txtNamaKategori, txtSearch;
    private JButton btnSimpan, btnReset;
    private JLabel lblCountBadge;

    private JTable table;
    private DefaultTableModel tableModel;

    private Integer selectedId = null;
    private List<Category> filteredCategories = new ArrayList<>();
    private Map<Integer, Long> productCountMap = new HashMap<>();

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout());
        setBackground(PAGE_BG);

        // Pembungkus utama putih membulat seperti pada referensi
        JPanel outerCard = createRoundedWhiteCard(22, 24);
        outerCard.setLayout(new BorderLayout(0, 20));

        // 1. Header Judul & Subjudul
        JPanel headerBox = new JPanel();
        headerBox.setOpaque(false);
        headerBox.setLayout(new BoxLayout(headerBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Manajemen Kategori ATK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(new Color(24, 34, 48));

        JLabel sub = new JLabel("Tambah, ubah, dan rapikan kategori barang toko");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(100, 116, 139));

        headerBox.add(title);
        headerBox.add(Box.createVerticalStrut(4));
        headerBox.add(sub);
        outerCard.add(headerBox, BorderLayout.NORTH);

        // 2. Konten 2 Kolom: Kiri (Form Kategori) & Kanan (Daftar Kategori)
        JPanel splitContent = new JPanel(new GridBagLayout());
        splitContent.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1.0;

        // Kiri: Kartu Form Kategori (Lebar tetap 330px)
        JPanel leftFormCard = createLeftFormCard();
        gbc.gridx = 0;
        gbc.weightx = 0.0;
        gbc.insets = new Insets(0, 0, 0, 20);
        splitContent.add(leftFormCard, gbc);

        // Kanan: Kartu Tabel Daftar Kategori (Fleksibel)
        JPanel rightTableCard = createRightTableCard();
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        splitContent.add(rightTableCard, gbc);

        outerCard.add(splitContent, BorderLayout.CENTER);
        add(outerCard, BorderLayout.CENTER);

        loadData("");
    }

    // ==========================================
    // KARTU KIRI: FORM TAMBAH / UBAH KATEGORI
    // ==========================================
    private JPanel createLeftFormCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(330, 0));
        card.setMinimumSize(new Dimension(310, 0));
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        lblFormTitle = new JLabel("Tambah kategori baru");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormTitle.setForeground(new Color(24, 34, 48));
        lblFormTitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel lblInput = new JLabel("Nama kategori");
        lblInput.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblInput.setForeground(new Color(71, 85, 105));
        lblInput.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        txtNamaKategori = new JTextField();
        txtNamaKategori.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtNamaKategori.setPreferredSize(new Dimension(0, 40));
        txtNamaKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtNamaKategori.setBackground(Color.WHITE);
        txtNamaKategori.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        txtNamaKategori.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: PULPEN, MAP, STAPLER");
        txtNamaKategori.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1; margin: 0,12,0,12;");
        txtNamaKategori.addActionListener(e -> simpanKategori());

        JLabel lblHelper = new JLabel("<html><div style='width:265px;'>Gunakan nama singkat dan huruf kapital agar mudah dicari di Kasir dan Produk.</div></html>");
        lblHelper.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHelper.setForeground(new Color(100, 116, 139));
        lblHelper.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        btnSimpan = new JButton("Simpan kategori");
        btnSimpan.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSimpan.setPreferredSize(new Dimension(0, 42));
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setBackground(PRIMARY_BLUE);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpan.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btnSimpan.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0;");
        btnSimpan.addActionListener(e -> simpanKategori());

        btnReset = new JButton("Reset form");
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnReset.setPreferredSize(new Dimension(0, 40));
        btnReset.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnReset.setBackground(Color.WHITE);
        btnReset.setForeground(new Color(51, 65, 85));
        btnReset.setFocusPainted(false);
        btnReset.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReset.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btnReset.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1;");
        btnReset.addActionListener(e -> resetForm());

        // Kotak Info Panduan di Bawah Tombol
        JPanel infoBox = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(239, 246, 255));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        infoBox.setOpaque(false);
        infoBox.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        infoBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));
        infoBox.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel infoIcon = new JLabel(new ActionIcon("INFO", 16, PRIMARY_BLUE));
        infoIcon.setVerticalAlignment(SwingConstants.TOP);

        JLabel infoText = new JLabel("<html>Klik ikon pensil pada daftar untuk mengubah nama. Kategori yang masih dipakai produk tidak bisa dihapus.</html>");
        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        infoText.setForeground(new Color(51, 65, 85));
        infoText.setVerticalAlignment(SwingConstants.TOP);

        infoBox.add(infoIcon, BorderLayout.WEST);
        infoBox.add(infoText, BorderLayout.CENTER);

        card.add(lblFormTitle);
        card.add(Box.createVerticalStrut(16));
        card.add(lblInput);
        card.add(Box.createVerticalStrut(6));
        card.add(txtNamaKategori);
        card.add(Box.createVerticalStrut(10));
        card.add(lblHelper);
        card.add(Box.createVerticalStrut(16));
        card.add(btnSimpan);
        card.add(Box.createVerticalStrut(8));
        card.add(btnReset);
        card.add(Box.createVerticalStrut(16));
        card.add(infoBox);
        card.add(Box.createVerticalGlue());

        return card;
    }

    // ==========================================
    // KARTU KANAN: DAFTAR KATEGORI + AKSI EDIT/HAPUS
    // ==========================================
    private JPanel createRightTableCard() {
        JPanel card = createRoundedWhiteCard(18, 20);
        card.setLayout(new BorderLayout(0, 14));

        // Header Kartu Kanan: Judul + Badge Jumlah + Search Input
        JPanel topHeader = new JPanel(new BorderLayout(12, 0));
        topHeader.setOpaque(false);

        JPanel titleWithBadge = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        titleWithBadge.setOpaque(false);

        JLabel lblListTitle = new JLabel("Daftar kategori");
        lblListTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblListTitle.setForeground(new Color(24, 34, 48));

        lblCountBadge = new JLabel(" 0 ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblCountBadge.setOpaque(false);
        lblCountBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblCountBadge.setForeground(new Color(71, 85, 105));
        lblCountBadge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));

        titleWithBadge.add(lblListTitle);
        titleWithBadge.add(lblCountBadge);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(230, 36));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari kategori...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1; margin: 0,12,0,12;");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadData(txtSearch.getText()); }
            @Override public void removeUpdate(DocumentEvent e) { loadData(txtSearch.getText()); }
            @Override public void changedUpdate(DocumentEvent e) { loadData(txtSearch.getText()); }
        });

        topHeader.add(titleWithBadge, BorderLayout.WEST);
        topHeader.add(txtSearch, BorderLayout.EAST);
        card.add(topHeader, BorderLayout.NORTH);

        // Tabel Kategori
        String[] cols = {"NO", "NAMA KATEGORI", "ISI", "AKSI"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Hanya kolom AKSI yang interaktif tombolnya
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(48);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionBackground(new Color(248, 250, 252));
        table.setSelectionForeground(new Color(24, 34, 48));

        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(new Color(100, 116, 139));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setMinWidth(105);
        table.getColumnModel().getColumn(3).setMaxWidth(115);

        // Renderer Kolom NO
        DefaultTableCellRenderer noRenderer = new DefaultTableCellRenderer();
        noRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        noRenderer.setForeground(new Color(100, 116, 139));
        table.getColumnModel().getColumn(0).setCellRenderer(noRenderer);

        // Renderer Bold untuk Nama Kategori
        DefaultTableCellRenderer boldNameRenderer = new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, row, col);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
                lbl.setForeground(new Color(24, 34, 48));
                return lbl;
            }
        };
        table.getColumnModel().getColumn(1).setCellRenderer(boldNameRenderer);

        // Renderer Pill Badge untuk Kolom ISI ("1 produk" / "Belum ada produk")
        table.getColumnModel().getColumn(2).setCellRenderer(new ProductCountBadgeRenderer());

        // Renderer & Editor Tombol Ikon Edit + Hapus untuk Kolom AKSI
        ActionCellHandler actionHandler = new ActionCellHandler();
        table.getColumnModel().getColumn(3).setCellRenderer(actionHandler);
        table.getColumnModel().getColumn(3).setCellEditor(actionHandler);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        card.add(sp, BorderLayout.CENTER);

        return card;
    }

    // ==========================================
    // LOAD DATA & CRUD KATEGORI
    // ==========================================
    public void loadData(String keyword) {
        // Hitung jumlah produk per kategori
        productCountMap.clear();
        List<Product> products = productRepository.findAll();
        for (Product p : products) {
            if (p.getCategory() != null && p.getCategory().getId() != null) {
                Integer catId = p.getCategory().getId();
                productCountMap.put(catId, productCountMap.getOrDefault(catId, 0L) + 1L);
            }
        }

        List<Category> allCategories = categoryRepository.findAll();
        String kw = keyword != null ? keyword.trim().toLowerCase() : "";

        filteredCategories = new ArrayList<>();
        for (Category c : allCategories) {
            if (kw.isEmpty() || (c.getNamaKategori() != null && c.getNamaKategori().toLowerCase().contains(kw))) {
                filteredCategories.add(c);
            }
        }

        lblCountBadge.setText(" " + filteredCategories.size() + " ");

        tableModel.setRowCount(0);
        int no = 1;
        for (Category c : filteredCategories) {
            long count = productCountMap.getOrDefault(c.getId(), 0L);
            String isiText = count > 0 ? (count + " produk") : "Belum ada produk";
            tableModel.addRow(new Object[]{no++, c.getNamaKategori(), isiText, count});
        }
    }

    private void simpanKategori() {
        String nama = txtNamaKategori.getText() != null ? txtNamaKategori.getText().trim() : "";
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Cek duplikat nama kategori
            boolean exists = categoryRepository.findAll().stream()
                    .anyMatch(c -> c.getNamaKategori().equalsIgnoreCase(nama)
                            && (selectedId == null || !c.getId().equals(selectedId)));
            if (exists) {
                JOptionPane.showMessageDialog(this, "Kategori '" + nama + "' sudah ada!", "Duplikat", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Category cat = (selectedId != null)
                    ? categoryRepository.findById(selectedId).orElse(new Category())
                    : new Category();
            cat.setNamaKategori(nama);
            categoryRepository.save(cat);

            JOptionPane.showMessageDialog(this,
                    selectedId == null ? "Kategori baru berhasil ditambahkan!" : "Nama kategori berhasil diperbarui!",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

            resetForm();
            loadData(txtSearch.getText());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan kategori: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void masukModeEdit(int row) {
        if (row < 0 || row >= filteredCategories.size()) return;
        Category cat = filteredCategories.get(row);
        selectedId = cat.getId();
        txtNamaKategori.setText(cat.getNamaKategori());
        txtNamaKategori.requestFocus();
        lblFormTitle.setText("Ubah nama kategori");
        btnSimpan.setText("Update kategori");
    }

    private void hapusKategori(int row) {
        if (row < 0 || row >= filteredCategories.size()) return;
        Category cat = filteredCategories.get(row);
        long count = productCountMap.getOrDefault(cat.getId(), 0L);

        if (count > 0) {
            JOptionPane.showMessageDialog(this,
                    "Kategori '" + cat.getNamaKategori() + "' masih dipakai oleh " + count + " produk dan tidak bisa dihapus.",
                    "Tidak Bisa Dihapus", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus kategori '" + cat.getNamaKategori() + "'?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (table.isEditing()) table.getCellEditor().stopCellEditing();
                categoryRepository.delete(cat);
                if (selectedId != null && selectedId.equals(cat.getId())) {
                    resetForm();
                }
                loadData(txtSearch.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = null;
        txtNamaKategori.setText("");
        lblFormTitle.setText("Tambah kategori baru");
        btnSimpan.setText("Simpan kategori");
        if (table != null) table.clearSelection();
    }

    // ==========================================
    // HELPER KARTU MELENGKUNG & RENDERER TABEL
    // ==========================================
    private JPanel createRoundedWhiteCard(int arc, int padding) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        return card;
    }

    private static class ProductCountBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value != null ? value.toString() : "Belum ada produk";
            boolean hasItems = !text.startsWith("Belum");

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
            cell.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);

            JLabel pill = new JLabel("  " + text + "  ") {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(hasItems ? new Color(219, 234, 254) : new Color(241, 245, 249));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setForeground(hasItems ? PRIMARY_BLUE : new Color(100, 116, 139));
            pill.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

            cell.add(pill);
            return cell;
        }
    }

    // ==========================================
    // RENDERER & EDITOR TOMBOL AKSI (EDIT & HAPUS)
    // ==========================================
    private class ActionCellHandler extends AbstractCellEditor implements TableCellRenderer, TableCellEditor {
        private final JPanel panel;
        private final JButton btnEdit;
        private final JButton btnDelete;
        private int editingRow = -1;

        public ActionCellHandler() {
            panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 8));
            panel.setOpaque(true);

            btnEdit = createSquareIconBtn(new Color(239, 246, 255), new ActionIcon("EDIT", 15, PRIMARY_BLUE), "Ubah Nama Kategori");
            btnDelete = createSquareIconBtn(new Color(254, 226, 226), new ActionIcon("TRASH", 15, new Color(220, 38, 38)), "Hapus Kategori");

            btnEdit.addActionListener(e -> {
                fireEditingStopped();
                masukModeEdit(editingRow);
            });

            btnDelete.addActionListener(e -> {
                fireEditingStopped();
                hapusKategori(editingRow);
            });

            panel.add(btnEdit);
            panel.add(btnDelete);
        }

        private JButton createSquareIconBtn(Color bg, Icon icon, String tooltip) {
            JButton b = new JButton(icon);
            b.setPreferredSize(new Dimension(32, 32));
            b.setBackground(bg);
            b.setFocusPainted(false);
            b.setToolTipText(tooltip);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0;");
            return b;
        }

        private void configureState(JTable tbl, Object val, boolean isSel, int row) {
            this.editingRow = row;
            panel.setBackground(isSel ? tbl.getSelectionBackground() : Color.WHITE);
            long count = (val instanceof Number) ? ((Number) val).longValue() : 0L;
            if (count > 0) {
                btnDelete.setBackground(new Color(241, 245, 249));
                btnDelete.setIcon(new ActionIcon("TRASH", 15, new Color(148, 163, 184)));
                btnDelete.setToolTipText("Tidak dapat dihapus (masih dipakai " + count + " produk)");
            } else {
                btnDelete.setBackground(new Color(254, 226, 226));
                btnDelete.setIcon(new ActionIcon("TRASH", 15, new Color(220, 38, 38)));
                btnDelete.setToolTipText("Hapus kategori");
            }
        }

        @Override
        public java.awt.Component getTableCellRendererComponent(
                JTable tbl, Object val, boolean isSel, boolean hasFocus, int row, int col) {
            configureState(tbl, val, isSel, row);
            return panel;
        }

        @Override
        public java.awt.Component getTableCellEditorComponent(
                JTable tbl, Object val, boolean isSel, int row, int col) {
            configureState(tbl, val, true, row);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }
    }

    // ==========================================
    // IKON VEKTOR RINGAN (PENSIL, SAMPAH, INFO)
    // ==========================================
    private static class ActionIcon implements Icon {
        private final String type;
        private final int size;
        private final Color color;

        public ActionIcon(String type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            switch (type) {
                case "EDIT" -> {
                    g2.drawLine(3, s - 3, 7, s - 3);
                    g2.drawLine(3, s - 3, 3, s - 7);
                    g2.drawLine(3, s - 7, s - 5, 2);
                    g2.drawLine(7, s - 3, s - 2, 5);
                    g2.drawLine(s - 5, 2, s - 2, 5);
                }
                case "TRASH" -> {
                    g2.drawLine(3, 4, s - 3, 4);
                    g2.drawLine(6, 2, s - 6, 2);
                    g2.drawRect(4, 4, s - 8, s - 6);
                    g2.drawLine(7, 7, 7, s - 4);
                    g2.drawLine(s - 7, 7, s - 7, s - 4);
                }
                case "INFO" -> {
                    g2.drawOval(1, 1, s - 2, s - 2);
                    g2.drawLine(s / 2, 7, s / 2, s - 4);
                    g2.fillOval(s / 2 - 1, 4, 2, 2);
                }
            }
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }
}