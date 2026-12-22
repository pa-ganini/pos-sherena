package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.Category;
import com.orion.entity.Product;
import com.orion.entity.Transaction;
import com.orion.event.DataChangedEvent;
import com.orion.repository.CategoryRepository;
import com.orion.service.ProductService;
import com.orion.service.TransactionService;
import com.orion.util.CurrencyFormatterUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class KasirPanel extends JPanel {

    private final ProductService productService;
    private final CategoryRepository categoryRepository;
    private final TransactionService transactionService;

    // Komponen Kiri (Katalog)
    private JTextField txtSearch;
    private JPanel categoryPillsPanel;
    private JPanel productGridPanel;
    private String selectedCategoryFilter = "ALL";
    private List<Product> allProducts = new ArrayList<>();

    // Komponen Kanan (Keranjang & Pembayaran)
    private JPanel cartListPanel;
    private JLabel lblTotalBelanja;
    private JLabel lblKembalian;
    private JTextField txtUangBayar;
    private JButton btnMethodTunai, btnMethodQris;
    private String selectedPaymentMethod = "TUNAI";

    // Data Keranjang (Key = productId + "_" + satuan)
    private final Map<String, CartItem> cartItems = new LinkedHashMap<>();
    private BigDecimal currentTotal = BigDecimal.ZERO;

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);
    private static final Color EMERALD_DARK = new Color(21, 115, 87);

    @EventListener
    public void onDataChanged(DataChangedEvent event) {
        SwingUtilities.invokeLater(() -> {
            if (event.getType() == DataChangedEvent.Type.PRODUCT
                    || event.getType() == DataChangedEvent.Type.CATEGORY
                    || event.getType() == DataChangedEvent.Type.TRANSACTION) {
                refreshCatalog();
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

        // 1. AREA KIRI (64%): SEARCH, KATEGORI & GRID PRODUK
        JPanel leftArea = createCatalogArea();
        gbc.gridx = 0;
        gbc.weightx = 0.64;
        gbc.insets = new Insets(0, 0, 0, 18);
        add(leftArea, gbc);

        // 2. AREA KANAN (36%): KARTU KERANJANG & PEMBAYARAN
        JPanel rightArea = createCheckoutCard();
        gbc.gridx = 1;
        gbc.weightx = 0.36;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(rightArea, gbc);

        refreshCatalog();
        refreshCartUI();
    }

    // ==========================================
    // AREA KIRI: KATALOG KARTU PRODUK
    // ==========================================
    private JPanel createCatalogArea() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel topControls = new JPanel();
        topControls.setOpaque(false);
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        searchRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        txtSearch = new JTextField();
        txtSearch.setPreferredSize(new Dimension(0, 42));
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBackground(Color.WHITE);
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari nama atau kode barang...");
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 14; borderColor: #E2E8F0; margin: 0,14,0,14;");
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                renderProductGrid();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                renderProductGrid();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                renderProductGrid();
            }
        });

        JButton btnRefresh = new JButton("Refresh stok");
        btnRefresh.setPreferredSize(new Dimension(115, 42));
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(Color.WHITE);
        btnRefresh.setForeground(new Color(51, 65, 85));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.putClientProperty(FlatClientProperties.STYLE, "arc: 14; borderColor: #E2E8F0;");
        btnRefresh.addActionListener(e -> refreshCatalog());

        searchRow.add(txtSearch, BorderLayout.CENTER);
        searchRow.add(btnRefresh, BorderLayout.EAST);

        categoryPillsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        categoryPillsPanel.setOpaque(false);
        categoryPillsPanel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        topControls.add(searchRow);
        topControls.add(Box.createVerticalStrut(12));
        topControls.add(categoryPillsPanel);

        panel.add(topControls, BorderLayout.NORTH);

        productGridPanel = new JPanel(new GridLayout(0, 3, 12, 12));
        productGridPanel.setBackground(PAGE_BG);

        JPanel gridAlignWrapper = new JPanel(new BorderLayout());
        gridAlignWrapper.setBackground(PAGE_BG);
        gridAlignWrapper.add(productGridPanel, BorderLayout.NORTH);

        JScrollPane scrollCatalog = new JScrollPane(gridAlignWrapper);
        scrollCatalog.setBorder(null);
        scrollCatalog.getViewport().setBackground(PAGE_BG);
        scrollCatalog.getVerticalScrollBar().setUnitIncrement(16);

        panel.add(scrollCatalog, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // AREA KANAN: KERANJANG & PEMBAYARAN
    // ==========================================
    private JPanel createCheckoutCard() {
        JPanel card = createRoundedWhiteCard();
        card.setPreferredSize(new Dimension(370, 0));
        card.setMinimumSize(new Dimension(340, 0));
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel lblCartTitle = new JLabel("Keranjang");
        lblCartTitle.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblCartTitle.setForeground(new Color(24, 34, 48));

        JButton btnClear = new JButton("Kosongkan");
        btnClear.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClear.setForeground(new Color(220, 38, 38));
        btnClear.setContentAreaFilled(false);
        btnClear.setBorderPainted(false);
        btnClear.setFocusPainted(false);
        btnClear.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClear.addActionListener(e -> {
            cartItems.clear();
            refreshCartUI();
        });

        header.add(lblCartTitle, BorderLayout.WEST);
        header.add(btnClear, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);

        cartListPanel = new JPanel();
        cartListPanel.setOpaque(false);
        cartListPanel.setLayout(new BoxLayout(cartListPanel, BoxLayout.Y_AXIS));

        JPanel cartAlignTop = new JPanel(new BorderLayout());
        cartAlignTop.setOpaque(false);
        cartAlignTop.add(cartListPanel, BorderLayout.NORTH);

        JScrollPane scrollCart = new JScrollPane(cartAlignTop);
        scrollCart.setBorder(null);
        scrollCart.getViewport().setBackground(Color.WHITE);
        scrollCart.getVerticalScrollBar().setUnitIncrement(14);
        card.add(scrollCart, BorderLayout.CENTER);

        JPanel checkoutFooter = new JPanel();
        checkoutFooter.setOpaque(false);
        checkoutFooter.setLayout(new BoxLayout(checkoutFooter, BoxLayout.Y_AXIS));
        checkoutFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(241, 245, 249)),
                BorderFactory.createEmptyBorder(12, 0, 0, 0)
        ));

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        totalRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel lblTotalText = new JLabel("Total belanja");
        lblTotalText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblTotalText.setForeground(new Color(100, 116, 139));

        lblTotalBelanja = new JLabel("Rp 0");
        lblTotalBelanja.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotalBelanja.setForeground(new Color(24, 34, 48));

        totalRow.add(lblTotalText, BorderLayout.WEST);
        totalRow.add(lblTotalBelanja, BorderLayout.EAST);
        checkoutFooter.add(totalRow);
        checkoutFooter.add(Box.createVerticalStrut(12));

        JPanel methodSwitch = new JPanel(new GridLayout(1, 2, 4, 0));
        methodSwitch.setBackground(new Color(241, 245, 249));
        methodSwitch.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        methodSwitch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        methodSwitch.setPreferredSize(new Dimension(0, 40));
        methodSwitch.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        methodSwitch.putClientProperty(FlatClientProperties.STYLE, "arc: 12;");

        btnMethodTunai = new JButton("Tunai");
        btnMethodQris = new JButton("QRIS");
        styleMethodButton(btnMethodTunai, true);
        styleMethodButton(btnMethodQris, false);

        btnMethodTunai.addActionListener(e -> setPaymentMethod("TUNAI"));
        btnMethodQris.addActionListener(e -> setPaymentMethod("QRIS"));

        methodSwitch.add(btnMethodTunai);
        methodSwitch.add(btnMethodQris);
        checkoutFooter.add(methodSwitch);
        checkoutFooter.add(Box.createVerticalStrut(12));

        JLabel lblBayarTitle = new JLabel("Uang bayar (Rp)");
        lblBayarTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblBayarTitle.setForeground(new Color(71, 85, 105));
        lblBayarTitle.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        checkoutFooter.add(lblBayarTitle);
        checkoutFooter.add(Box.createVerticalStrut(5));

        txtUangBayar = new JTextField();
        txtUangBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUangBayar.setPreferredSize(new Dimension(0, 40));
        txtUangBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtUangBayar.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        txtUangBayar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0");
        txtUangBayar.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #CBD5E1; margin: 0,12,0,12;");
        txtUangBayar.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                String digits = txtUangBayar.getText().replaceAll("[^0-9]", "");
                if (!digits.isEmpty()) {
                    txtUangBayar.setText(CurrencyFormatterUtil.formatNumber(new BigDecimal(digits)));
                }
                hitungKembalian();
            }
        });
        checkoutFooter.add(txtUangBayar);
        checkoutFooter.add(Box.createVerticalStrut(8));

        JPanel quickCashRow = new JPanel(new GridLayout(1, 4, 6, 0));
        quickCashRow.setOpaque(false);
        quickCashRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        quickCashRow.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        quickCashRow.add(createQuickCashButton("Uang pas", -1));
        quickCashRow.add(createQuickCashButton("25.000", 25000));
        quickCashRow.add(createQuickCashButton("50.000", 50000));
        quickCashRow.add(createQuickCashButton("100.000", 100000));
        checkoutFooter.add(quickCashRow);
        checkoutFooter.add(Box.createVerticalStrut(12));

        JPanel changeBox = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(220, 252, 231));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        changeBox.setOpaque(false);
        changeBox.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        changeBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        changeBox.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel lblKembaliText = new JLabel("Kembalian");
        lblKembaliText.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblKembaliText.setForeground(new Color(21, 128, 61));

        lblKembalian = new JLabel("Rp 0");
        lblKembalian.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblKembalian.setForeground(new Color(21, 128, 61));

        changeBox.add(lblKembaliText, BorderLayout.WEST);
        changeBox.add(lblKembalian, BorderLayout.EAST);
        checkoutFooter.add(changeBox);
        checkoutFooter.add(Box.createVerticalStrut(12));

        JButton btnBayar = new JButton("Proses Pembayaran");
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btnBayar.setPreferredSize(new Dimension(0, 46));
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBayar.setBackground(EMERALD_DARK);
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFocusPainted(false);
        btnBayar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBayar.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        btnBayar.putClientProperty(FlatClientProperties.STYLE, "arc: 14; borderWidth: 0;");
        btnBayar.addActionListener(e -> prosesPembayaran());
        checkoutFooter.add(btnBayar);

        card.add(checkoutFooter, BorderLayout.SOUTH);
        return card;
    }

    // ==========================================
    // RENDER KATALOG & PILLS KATEGORI
    // ==========================================
    public void refreshCatalog() {
        allProducts = productService.getAllProducts();
        renderCategoryPills();
        renderProductGrid();
    }

    private void renderCategoryPills() {
        categoryPillsPanel.removeAll();
        categoryPillsPanel.add(createCategoryPill("Semua", "ALL"));
        List<Category> categories = categoryRepository.findAll();
        for (Category c : categories) {
            categoryPillsPanel.add(createCategoryPill(c.getNamaKategori(), c.getNamaKategori()));
        }
        categoryPillsPanel.revalidate();
        categoryPillsPanel.repaint();
    }

    private JButton createCategoryPill(String label, String filterKey) {
        boolean isSelected = selectedCategoryFilter.equalsIgnoreCase(filterKey);
        JButton pill = new JButton(label);
        pill.setFont(new Font("Segoe UI", isSelected ? Font.BOLD : Font.PLAIN, 12));
        pill.setFocusPainted(false);
        pill.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (isSelected) {
            pill.setBackground(PRIMARY_BLUE);
            pill.setForeground(Color.WHITE);
            pill.putClientProperty(FlatClientProperties.STYLE, "arc: 999; borderWidth: 0; margin: 5,14,5,14;");
        } else {
            pill.setBackground(Color.WHITE);
            pill.setForeground(new Color(71, 85, 105));
            pill.putClientProperty(FlatClientProperties.STYLE, "arc: 999; borderColor: #E2E8F0; margin: 5,14,5,14;");
        }

        pill.addActionListener(e -> {
            selectedCategoryFilter = filterKey;
            renderCategoryPills();
            renderProductGrid();
        });
        return pill;
    }

    private void renderProductGrid() {
        productGridPanel.removeAll();
        String keyword = txtSearch != null ? txtSearch.getText().trim().toLowerCase() : "";

        for (Product p : allProducts) {
            String katName = (p.getCategory() != null) ? p.getCategory().getNamaKategori() : "";
            if (!"ALL".equalsIgnoreCase(selectedCategoryFilter)
                    && !katName.equalsIgnoreCase(selectedCategoryFilter)) {
                continue;
            }

            if (!keyword.isEmpty()) {
                boolean matchNama = p.getNamaBarang() != null && p.getNamaBarang().toLowerCase().contains(keyword);
                boolean matchKode = p.getKodeBarang() != null && p.getKodeBarang().toLowerCase().contains(keyword);
                if (!matchNama && !matchKode) {
                    continue;
                }
            }

            productGridPanel.add(createProductCard(p));
        }

        productGridPanel.revalidate();
        productGridPanel.repaint();
    }

    private JPanel createProductCard(Product p) {
        int stok = p.getStok() != null ? p.getStok() : 0;
        int min = p.getStokMinimum() != null ? p.getStokMinimum() : 0;
        boolean isLow = stok <= min;
        boolean isOut = stok <= 0;

        JPanel card = new JPanel(new BorderLayout(0, 12)) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        tambahKeKeranjang(p);
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(hovered && !isOut ? PRIMARY_BLUE : CARD_BORDER);
                g2.setStroke(new BasicStroke(hovered && !isOut ? 1.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        card.setCursor(new Cursor(isOut ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));

        JPanel topInfo = new JPanel();
        topInfo.setOpaque(false);
        topInfo.setLayout(new BoxLayout(topInfo, BoxLayout.Y_AXIS));

        JLabel lblNama = new JLabel(p.getNamaBarang());
        lblNama.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNama.setForeground(new Color(24, 34, 48));

        boolean punyaPack = p.getHargaJualPack() != null
                && p.getHargaJualPack().compareTo(BigDecimal.ZERO) > 0
                && p.getIsiPerSatuanBeli() != null
                && p.getIsiPerSatuanBeli() > 1;
        String kodeText = p.getKodeBarang() + (punyaPack ? " • Ada Pack" : "");
        JLabel lblKode = new JLabel(kodeText);
        lblKode.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblKode.setForeground(new Color(148, 163, 184));

        topInfo.add(lblNama);
        topInfo.add(Box.createVerticalStrut(3));
        topInfo.add(lblKode);
        card.add(topInfo, BorderLayout.NORTH);

        JPanel bottomInfo = new JPanel(new BorderLayout());
        bottomInfo.setOpaque(false);

        JLabel lblHarga = new JLabel(CurrencyFormatterUtil.formatRupiah(p.getHargaJual()));
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHarga.setForeground(new Color(24, 34, 48));

        JLabel lblStokPill = new JLabel("  Stok " + stok + "  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isLow ? new Color(254, 226, 226) : new Color(220, 252, 231));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblStokPill.setOpaque(false);
        lblStokPill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblStokPill.setForeground(isLow ? new Color(220, 38, 38) : new Color(22, 163, 74));
        lblStokPill.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));

        bottomInfo.add(lblHarga, BorderLayout.WEST);
        bottomInfo.add(lblStokPill, BorderLayout.EAST);
        card.add(bottomInfo, BorderLayout.SOUTH);

        return card;
    }

    // ==========================================
    // LOGIKA KERANJANG & PILIH SATUAN (PCS / PACK)
    // ==========================================
    private void tambahKeKeranjang(Product p) {
        int stokTersedia = p.getStok() != null ? p.getStok() : 0;
        if (stokTersedia <= 0) {
            JOptionPane.showMessageDialog(this, "Stok '" + p.getNamaBarang() + "' habis!", "Stok Habis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String satuanDipilih = p.getSatuan() != null ? p.getSatuan() : "Pcs";
        int konversi = 1;
        BigDecimal hargaDipilih = p.getHargaJual();

        boolean punyaPack = p.getHargaJualPack() != null
                && p.getHargaJualPack().compareTo(BigDecimal.ZERO) > 0
                && p.getIsiPerSatuanBeli() != null
                && p.getIsiPerSatuanBeli() > 1;

        if (punyaPack) {
            String namaPack = (p.getSatuanBeli() != null && !p.getSatuanBeli().trim().isEmpty())
                    ? p.getSatuanBeli() : "Pack";
            Object[] opsi = {
                satuanDipilih + " (" + CurrencyFormatterUtil.formatRupiah(p.getHargaJual()) + ")",
                namaPack + " - isi " + p.getIsiPerSatuanBeli() + " (" + CurrencyFormatterUtil.formatRupiah(p.getHargaJualPack()) + ")"
            };
            int pilih = JOptionPane.showOptionDialog(
                    this,
                    "Pilih satuan jual untuk " + p.getNamaBarang() + ":",
                    "Pilih Satuan",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null, opsi, opsi[0]
            );
            if (pilih == JOptionPane.CLOSED_OPTION) {
                return;
            }
            if (pilih == 1) {
                satuanDipilih = namaPack;
                konversi = p.getIsiPerSatuanBeli();
                hargaDipilih = p.getHargaJualPack();
            }
        }

        String key = p.getId() + "_" + satuanDipilih;
        CartItem existing = cartItems.get(key);
        int totalPcsSetelahTambah = (existing != null ? existing.qty + 1 : 1) * konversi;

        if (totalPcsSetelahTambah > stokTersedia) {
            JOptionPane.showMessageDialog(this,
                    "Stok tidak cukup! Butuh " + totalPcsSetelahTambah + " " + p.getSatuan()
                    + ", sisa stok: " + stokTersedia,
                    "Stok Terbatas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (existing != null) {
            existing.qty++;
        } else {
            cartItems.put(key, new CartItem(p, satuanDipilih, konversi, hargaDipilih, 1));
        }

        refreshCartUI();
    }

    private void refreshCartUI() {
        cartListPanel.removeAll();
        currentTotal = BigDecimal.ZERO;

        if (cartItems.isEmpty()) {
            JLabel emptyLbl = new JLabel("Belum ada barang di keranjang");
            emptyLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            emptyLbl.setForeground(new Color(148, 163, 184));
            emptyLbl.setBorder(BorderFactory.createEmptyBorder(30, 10, 10, 10));
            emptyLbl.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
            cartListPanel.add(emptyLbl);
        } else {
            for (CartItem item : new ArrayList<>(cartItems.values())) {
                BigDecimal subtotal = item.hargaSatuan.multiply(BigDecimal.valueOf(item.qty));
                currentTotal = currentTotal.add(subtotal);
                cartListPanel.add(createCartItemRow(item, subtotal));
                cartListPanel.add(Box.createVerticalStrut(8));
            }
        }

        lblTotalBelanja.setText(CurrencyFormatterUtil.formatRupiah(currentTotal));

        if ("QRIS".equals(selectedPaymentMethod)) {
            txtUangBayar.setText(currentTotal.compareTo(BigDecimal.ZERO) > 0
                    ? CurrencyFormatterUtil.formatNumber(currentTotal) : "");
        }

        hitungKembalian();
        cartListPanel.revalidate();
        cartListPanel.repaint();
    }

    private JPanel createCartItemRow(CartItem item, BigDecimal subtotal) {
        JPanel row = new JPanel(new BorderLayout(8, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(248, 250, 252));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel lblName = new JLabel(item.product.getNamaBarang());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblName.setForeground(new Color(24, 34, 48));

        JLabel lblUnit = new JLabel(CurrencyFormatterUtil.formatRupiah(item.hargaSatuan) + " / " + item.satuan);
        lblUnit.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUnit.setForeground(new Color(100, 116, 139));

        info.add(lblName);
        info.add(Box.createVerticalStrut(2));
        info.add(lblUnit);
        row.add(info, BorderLayout.CENTER);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        rightControls.setOpaque(false);

        String key = item.product.getId() + "_" + item.satuan;

        JButton btnMinus = createStepperButton("-");
        btnMinus.addActionListener(e -> {
            if (item.qty > 1) {
                item.qty--;
            } else {
                cartItems.remove(key);
            }
            refreshCartUI();
        });

        JLabel lblQty = new JLabel(String.valueOf(item.qty), SwingConstants.CENTER);
        lblQty.setPreferredSize(new Dimension(22, 24));
        lblQty.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnPlus = createStepperButton("+");
        btnPlus.addActionListener(e -> {
            int maxStok = item.product.getStok() != null ? item.product.getStok() : 0;
            int totalPcsBaru = (item.qty + 1) * item.isiKonversi;
            if (totalPcsBaru <= maxStok) {
                item.qty++;
                refreshCartUI();
            } else {
                JOptionPane.showMessageDialog(this, "Stok maksimal tercapai (Sisa: " + maxStok + ")!", "Stok Terbatas", JOptionPane.WARNING_MESSAGE);
            }
        });

        JLabel lblSub = new JLabel(CurrencyFormatterUtil.formatRupiah(subtotal));
        lblSub.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSub.setForeground(new Color(24, 34, 48));
        lblSub.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 0));

        rightControls.add(btnMinus);
        rightControls.add(lblQty);
        rightControls.add(btnPlus);
        rightControls.add(lblSub);

        row.add(rightControls, BorderLayout.EAST);
        return row;
    }

    private JButton createStepperButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(26, 26));
        btn.setMargin(new Insets(0, 0, 0, 0));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(51, 65, 85));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #CBD5E1;");
        return btn;
    }

    private void setPaymentMethod(String method) {
        this.selectedPaymentMethod = method;
        styleMethodButton(btnMethodTunai, "TUNAI".equals(method));
        styleMethodButton(btnMethodQris, "QRIS".equals(method));

        if ("QRIS".equals(method) && currentTotal.compareTo(BigDecimal.ZERO) > 0) {
            txtUangBayar.setText(CurrencyFormatterUtil.formatNumber(currentTotal));
        }
        hitungKembalian();
    }

    private void styleMethodButton(JButton btn, boolean active) {
        btn.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        if (active) {
            btn.setBackground(Color.WHITE);
            btn.setForeground(new Color(24, 34, 48));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0;");
        } else {
            btn.setBackground(new Color(241, 245, 249));
            btn.setForeground(new Color(100, 116, 139));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0;");
        }
    }

    private JButton createQuickCashButton(String label, long amount) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(51, 65, 85));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #E2E8F0; margin: 2,4,2,4;");
        btn.addActionListener(e -> {
            BigDecimal nominal = (amount < 0) ? currentTotal : BigDecimal.valueOf(amount);
            txtUangBayar.setText(nominal.compareTo(BigDecimal.ZERO) > 0
                    ? CurrencyFormatterUtil.formatNumber(nominal) : "");
            hitungKembalian();
        });
        return btn;
    }

    private void hitungKembalian() {
        String digits = txtUangBayar.getText().replaceAll("[^0-9]", "");
        BigDecimal bayar = digits.isEmpty() ? BigDecimal.ZERO : new BigDecimal(digits);
        BigDecimal kembali = bayar.subtract(currentTotal);
        if (kembali.compareTo(BigDecimal.ZERO) < 0) {
            kembali = BigDecimal.ZERO;
        }
        lblKembalian.setText(CurrencyFormatterUtil.formatRupiah(kembali));
    }

    private void prosesPembayaran() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String digits = txtUangBayar.getText().replaceAll("[^0-9]", "");
        BigDecimal uangBayar = digits.isEmpty() ? BigDecimal.ZERO : new BigDecimal(digits);

        if (uangBayar.compareTo(currentTotal) < 0) {
            JOptionPane.showMessageDialog(this, "Uang bayar kurang dari total belanja!", "Pembayaran Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            List<TransactionService.CartItem> checkoutList = new ArrayList<>();
            for (CartItem item : cartItems.values()) {
                checkoutList.add(new TransactionService.CartItem(
                        item.product, item.qty, item.satuan, item.isiKonversi, item.hargaSatuan));
            }

            Transaction saved = transactionService.checkout(
                    checkoutList,
                    uangBayar,
                    selectedPaymentMethod,
                    null
            );

            BigDecimal kembalian = uangBayar.subtract(currentTotal);
            JOptionPane.showMessageDialog(this,
                    "Transaksi Berhasil!\nNo. Nota: " + saved.getNoInvoice()
                    + "\nTotal: " + CurrencyFormatterUtil.formatRupiah(currentTotal)
                    + "\nKembalian: " + CurrencyFormatterUtil.formatRupiah(kembalian),
                    "Pembayaran Sukses", JOptionPane.INFORMATION_MESSAGE);

            cartItems.clear();
            txtUangBayar.setText("");
            refreshCatalog();
            refreshCartUI();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses transaksi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ==========================================
    // HELPER UI & MODEL ITEM KERANJANG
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

    private static class CartItem {

        final Product product;
        final String satuan;
        final int isiKonversi;
        final BigDecimal hargaSatuan;
        int qty;

        CartItem(Product product, String satuan, int isiKonversi, BigDecimal hargaSatuan, int qty) {
            this.product = product;
            this.satuan = satuan;
            this.isiKonversi = isiKonversi;
            this.hargaSatuan = hargaSatuan;
            this.qty = qty;
        }
    }
}
