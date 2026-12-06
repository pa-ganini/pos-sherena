/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui.panels;

import com.orion.entity.Category;
import com.orion.service.CategoryService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class CategoryPanel extends JPanel {

    private final CategoryService categoryService;

    private JTextField txtNamaKategori;
    private JButton btnSimpan;
    private JButton btnHapus;
    private JButton btnReset;
    private JTable table;
    private DefaultTableModel tableModel;

    private Integer selectedId = null;
    private List<Category> currentCategories;
    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // 1. HEADER & FORM INPUT
        JPanel topPanel = new JPanel(new BorderLayout(0, 12));
        topPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Manajemen Kategori ATK");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        topPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        formPanel.setBackground(new Color(248, 250, 252));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblNama = new JLabel("Nama Kategori:");
        lblNama.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtNamaKategori = new JTextField(25);
        txtNamaKategori.setFont(new Font("Segoe UI", Font.PLAIN, 14));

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

        formPanel.add(lblNama);
        formPanel.add(txtNamaKategori);
        formPanel.add(btnSimpan);
        formPanel.add(btnHapus);
        formPanel.add(btnReset);

        topPanel.add(formPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // 2. TABEL DATA KATEGORI
        tableModel = new DefaultTableModel(new Object[]{"No", "Nama Kategori"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getColumnModel().getColumn(0).setMaxWidth(80);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // 3. EVENT LISTENERS
        btnSimpan.addActionListener(e -> simpanData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1 && currentCategories != null) {
                    Category selected = currentCategories.get(row);
                    selectedId = selected.getId();
                    txtNamaKategori.setText(selected.getNamaKategori());
                    btnSimpan.setText("Update");
                    btnHapus.setEnabled(true);
                }
            }
        });

        loadTableData();
    }

    private void loadTableData() {
        tableModel.setRowCount(0);
        currentCategories = categoryService.getAllCategories();
        int no = 1;
        for (Category c : currentCategories) {
            tableModel.addRow(new Object[]{no++, c.getNamaKategori()});
    }
}

    private void simpanData() {
        try {
            categoryService.saveCategory(selectedId, txtNamaKategori.getText());
            JOptionPane.showMessageDialog(this, "Kategori berhasil disimpan!");
            resetForm();
            loadTableData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void hapusData() {
        if (selectedId == null) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus kategori ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                categoryService.deleteCategory(selectedId);
                JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus!");
                resetForm();
                loadTableData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus (kategori mungkin masih dipakai oleh produk).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void resetForm() {
        selectedId = null;
        txtNamaKategori.setText("");
        btnSimpan.setText("Simpan");
        btnHapus.setEnabled(false);
        table.clearSelection();
    }
}
