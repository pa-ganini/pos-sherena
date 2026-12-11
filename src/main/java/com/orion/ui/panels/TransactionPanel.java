package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.Transaction;
import com.orion.entity.TransactionDetail;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TransactionPanel extends JPanel {

    private final TransactionService transactionService;
    private final PdfService pdfService;

    private JTable tblTransaksi, tblDetail;
    private DefaultTableModel modelTransaksi, modelDetail;
    private JButton btnRefresh, btnCetakStruk;
    private JTextField txtCariNota;
    private JLabel lblSelectedNota;

    private List<Transaction> allTransactions = new ArrayList<>();
    private List<Transaction> displayedList = new ArrayList<>();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(PAGE_BG);

        // ==========================================
        // 1. KARTU ATAS: DAFTAR NOTA TRANSAKSI
        // ==========================================
        JPanel topCard = createRoundedCard();
        topCard.setLayout(new BorderLayout(0, 12));
        topCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel actionBar = new JPanel(new BorderLayout(12, 0));
        actionBar.setOpaque(false);

        JPanel leftTitle = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftTitle.setOpaque(false);

        JLabel lblListTitle = new JLabel("Daftar Nota Transaksi");
        lblListTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblListTitle.setForeground(new Color(24, 34, 48));

        txtCariNota = new JTextField();
        txtCariNota.setPreferredSize(new Dimension(240, 34));
        txtCariNota.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCariNota.setBackground(new Color(248, 250, 252));
        txtCariNota.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari No. Nota...");
        txtCariNota.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #E2E8F0; margin: 0,10,0,10;");
        txtCariNota.addActionListener(e -> filterTransactions());

        leftTitle.add(lblListTitle);
        leftTitle.add(txtCariNota);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);

        btnRefresh = createStyledButton("Refresh Data", new Color(100, 116, 139));
        btnCetakStruk = createStyledButton("Cetak Struk PDF", PRIMARY_BLUE);
        btnCetakStruk.setEnabled(false);

        btnGroup.add(btnRefresh);
        btnGroup.add(btnCetakStruk);

        actionBar.add(leftTitle, BorderLayout.WEST);
        actionBar.add(btnGroup, BorderLayout.EAST);
        topCard.add(actionBar, BorderLayout.NORTH);

        modelTransaksi = new DefaultTableModel(
                new Object[]{"No. Nota", "Tanggal", "Metode", "Total Belanja", "Uang Bayar", "Kembalian"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblTransaksi = new JTable(modelTransaksi);
        styleModernTable(tblTransaksi);
        tblTransaksi.getColumnModel().getColumn(2).setCellRenderer(new PaymentBadgeRenderer());

        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        tblTransaksi.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tblTransaksi.getColumnModel().getColumn(4).setCellRenderer(rightRenderer);
        tblTransaksi.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        JScrollPane spTransaksi = new JScrollPane(tblTransaksi);
        spTransaksi.setBorder(BorderFactory.createEmptyBorder());
        spTransaksi.getViewport().setBackground(Color.WHITE);
        topCard.add(spTransaksi, BorderLayout.CENTER);

        // ==========================================
        // 2. KARTU BAWAH: RINCIAN ITEM TRANSAKSI
        // ==========================================
        JPanel bottomCard = createRoundedCard();
        bottomCard.setLayout(new BorderLayout(0, 12));
        bottomCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel detailHeader = new JPanel(new BorderLayout());
        detailHeader.setOpaque(false);

        JLabel lblDetail = new JLabel("Rincian Item Transaksi Terpilih");
        lblDetail.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDetail.setForeground(new Color(24, 34, 48));

        lblSelectedNota = new JLabel("Pilih baris nota di atas untuk melihat rincian barang");
        lblSelectedNota.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSelectedNota.setForeground(new Color(100, 116, 139));

        detailHeader.add(lblDetail, BorderLayout.WEST);
        detailHeader.add(lblSelectedNota, BorderLayout.EAST);
        bottomCard.add(detailHeader, BorderLayout.NORTH);

        modelDetail = new DefaultTableModel(
                new Object[]{"Kode Barang", "Nama Barang", "Satuan", "Harga Satuan", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblDetail = new JTable(modelDetail);
        styleModernTable(tblDetail);
        tblDetail.getColumnModel().getColumn(3).setCellRenderer(rightRenderer);
        tblDetail.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        tblDetail.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        JScrollPane spDetail = new JScrollPane(tblDetail);
        spDetail.setBorder(BorderFactory.createEmptyBorder());
        spDetail.getViewport().setBackground(Color.WHITE);
        bottomCard.add(spDetail, BorderLayout.CENTER);

        // ==========================================
        // SPLIT PANE ANTARA KARTU ATAS & BAWAH
        // ==========================================
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, bottomCard);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(12);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        add(splitPane, BorderLayout.CENTER);

        // EVENT LISTENERS
        btnRefresh.addActionListener(e -> loadTransactions());
        btnCetakStruk.addActionListener(e -> cetakStruk());

        tblTransaksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblTransaksi.getSelectedRow();
                if (row >= 0 && displayedList != null && row < displayedList.size()) {
                    Transaction selected = displayedList.get(row);
                    loadDetails(selected);
                    lblSelectedNota.setText("Nota Aktif: " + selected.getNoInvoice());
                    btnCetakStruk.setEnabled(true);
                }
            }
        });

        loadTransactions();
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
        t.setRowHeight(33);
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

    private void loadTransactions() {
        txtCariNota.setText("");
        allTransactions = transactionService.getAllTransactions();
        renderTable(allTransactions);
    }

    private void filterTransactions() {
        String q = txtCariNota.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            renderTable(allTransactions);
            return;
        }
        List<Transaction> filtered = allTransactions.stream()
                .filter(t -> t.getNoInvoice() != null && t.getNoInvoice().toLowerCase().contains(q))
                .toList();
        renderTable(filtered);
    }

    private void renderTable(List<Transaction> list) {
        displayedList = list;
        modelTransaksi.setRowCount(0);
        modelDetail.setRowCount(0);
        btnCetakStruk.setEnabled(false);
        lblSelectedNota.setText("Pilih baris nota di atas untuk melihat rincian barang");

        for (Transaction t : displayedList) {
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
        if (row < 0 || displayedList == null || row >= displayedList.size()) return;

        Transaction trx = displayedList.get(row);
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