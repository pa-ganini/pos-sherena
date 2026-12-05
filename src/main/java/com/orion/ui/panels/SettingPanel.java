/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.ui.panels;

import com.orion.entity.StoreSetting;
import com.orion.service.SettingService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
/**
 *
 * @author Aksara
 */
@Component
@RequiredArgsConstructor
public class SettingPanel extends JPanel {

    private final SettingService settingService;

    private JTextField txtNamaToko, txtNoTelp;
    private JTextArea txtAlamat;
    private JButton btnSimpan;

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Pengaturan Profil Toko (Kop Struk)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setBackground(Color.WHITE);

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(new Color(248, 250, 252));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        txtNamaToko = new JTextField(28);
        txtNamaToko.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtNoTelp = new JTextField(28);
        txtNoTelp.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtAlamat = new JTextArea(3, 28);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(new JLabel("Nama Toko:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtNamaToko, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(new JLabel("Nomor Telepon:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtNoTelp, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(new JLabel("Alamat Lengkap:"), gbc);
        gbc.gridx = 1;
        formCard.add(new JScrollPane(txtAlamat), gbc);

        btnSimpan = new JButton("Simpan Pengaturan");
        btnSimpan.setBackground(new Color(18, 43, 41));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSimpan.setFocusPainted(false);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.fill = GridBagConstraints.NONE;
        formCard.add(btnSimpan, gbc);

        wrapper.add(formCard);
        add(wrapper, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanSetting());
        loadData();
    }

    private void loadData() {
        StoreSetting s = settingService.getSetting();
        txtNamaToko.setText(s.getNamaToko());
        txtNoTelp.setText(s.getNoTelp());
        txtAlamat.setText(s.getAlamat());
    }

    private void simpanSetting() {
        try {
            settingService.updateSetting(txtNamaToko.getText(), txtAlamat.getText(), txtNoTelp.getText());
            JOptionPane.showMessageDialog(this, "Profil toko berhasil diperbarui!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }
}
