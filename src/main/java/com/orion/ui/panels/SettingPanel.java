package com.orion.ui.panels;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.StoreSetting;
import com.orion.entity.User;
import com.orion.service.AuthService;
import com.orion.service.SettingService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Component
@RequiredArgsConstructor
public class SettingPanel extends JPanel {

    private final SettingService settingService;
    private final AuthService authService;

    // Komponen Profil Toko
    private JTextField txtNamaToko, txtNoTelp;
    private JTextArea txtAlamat;
    private JButton btnSimpan;

    // Komponen Pengaturan Akun
    private JTextField txtUsernameBaru;
    private JPasswordField txtPasswordLama, txtPasswordBaru;
    private JButton btnSimpanAkun;

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout(0, 20));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Pengaturan Toko & Akun");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(title, BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        wrapper.setBackground(Color.WHITE);

        // ==========================================
        // KARTU 1: PROFIL TOKO (KOP STRUK)
        // ==========================================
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

        JLabel lblCardToko = new JLabel("Profil Toko (Kop Struk)");
        lblCardToko.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formCard.add(lblCardToko, gbc);
        gbc.gridwidth = 1;

        txtNamaToko = new JTextField(22);
        txtNamaToko.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtNoTelp = new JTextField(22);
        txtNoTelp.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtAlamat = new JTextArea(3, 22);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(new JLabel("Nama Toko:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtNamaToko, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formCard.add(new JLabel("Nomor Telepon:"), gbc);
        gbc.gridx = 1;
        formCard.add(txtNoTelp, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formCard.add(new JLabel("Alamat Lengkap:"), gbc);
        gbc.gridx = 1;
        formCard.add(new JScrollPane(txtAlamat), gbc);

        btnSimpan = new JButton("Simpan Profil Toko");
        btnSimpan.setBackground(new Color(18, 43, 41));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSimpan.setFocusPainted(false);

        gbc.gridx = 1; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        formCard.add(btnSimpan, gbc);

        // ==========================================
        // KARTU 2: PENGATURAN AKUN LOGIN
        // ==========================================
        JPanel accountCard = new JPanel(new GridBagLayout());
        accountCard.setBackground(new Color(248, 250, 252));
        accountCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));

        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(8, 8, 8, 8);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.anchor = GridBagConstraints.NORTHWEST;

        JLabel lblCardAkun = new JLabel("Ubah Username & Password");
        lblCardAkun.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.gridwidth = 2;
        accountCard.add(lblCardAkun, gbc2);
        gbc2.gridwidth = 1;

        txtUsernameBaru = new JTextField(22);
        txtUsernameBaru.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtPasswordLama = new JPasswordField(22);
        txtPasswordLama.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPasswordLama.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Wajib diisi untuk konfirmasi");
        txtPasswordLama.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true;");

        txtPasswordBaru = new JPasswordField(22);
        txtPasswordBaru.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPasswordBaru.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Kosongkan jika tidak ganti");
        txtPasswordBaru.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true;");

        gbc2.gridx = 0; gbc2.gridy = 1;
        accountCard.add(new JLabel("Username:"), gbc2);
        gbc2.gridx = 1;
        formCard.getLayout();
        accountCard.add(txtUsernameBaru, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 2;
        accountCard.add(new JLabel("Password Saat Ini:"), gbc2);
        gbc2.gridx = 1;
        accountCard.add(txtPasswordLama, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 3;
        accountCard.add(new JLabel("Password Baru:"), gbc2);
        gbc2.gridx = 1;
        accountCard.add(txtPasswordBaru, gbc2);

        btnSimpanAkun = new JButton("Simpan Akun");
        btnSimpanAkun.setBackground(new Color(18, 43, 41));
        btnSimpanAkun.setForeground(Color.WHITE);
        btnSimpanAkun.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnSimpanAkun.setFocusPainted(false);

        gbc2.gridx = 1; gbc2.gridy = 4;
        gbc2.fill = GridBagConstraints.NONE;
        accountCard.add(btnSimpanAkun, gbc2);

        wrapper.add(formCard);
        wrapper.add(accountCard);
        add(wrapper, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanSetting());
        btnSimpanAkun.addActionListener(e -> simpanAkun());
        loadData();
    }

    private void loadData() {
        StoreSetting s = settingService.getSetting();
        txtNamaToko.setText(s.getNamaToko());
        txtNoTelp.setText(s.getNoTelp());
        txtAlamat.setText(s.getAlamat());

        User current = authService.getCurrentUser();
        if (current != null) {
            txtUsernameBaru.setText(current.getUsername());
        }
    }

    private void simpanSetting() {
        try {
            settingService.updateSetting(txtNamaToko.getText(), txtAlamat.getText(), txtNoTelp.getText());
            JOptionPane.showMessageDialog(this, "Profil toko berhasil diperbarui!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void simpanAkun() {
        try {
            User updated = authService.updateCurrentUserCredentials(
                    new String(txtPasswordLama.getPassword()),
                    txtUsernameBaru.getText(),
                    new String(txtPasswordBaru.getPassword())
            );
            txtUsernameBaru.setText(updated.getUsername());
            txtPasswordLama.setText("");
            txtPasswordBaru.setText("");
            JOptionPane.showMessageDialog(this, "Username / Password berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Peringatan", JOptionPane.WARNING_MESSAGE);
        }
    }
}