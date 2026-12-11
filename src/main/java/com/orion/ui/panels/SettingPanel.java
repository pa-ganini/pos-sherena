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

    private static final Color PAGE_BG = new Color(243, 246, 250);
    private static final Color CARD_BORDER = new Color(226, 232, 240);
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);

    @PostConstruct
    public void initUI() {
        setLayout(new BorderLayout());
        setBackground(PAGE_BG);

        JPanel gridContainer = new JPanel(new GridBagLayout());
        gridContainer.setBackground(PAGE_BG);

        GridBagConstraints rootGbc = new GridBagConstraints();
        rootGbc.gridy = 0;
        rootGbc.weightx = 0.5;
        rootGbc.weighty = 1.0;
        rootGbc.fill = GridBagConstraints.HORIZONTAL;
        rootGbc.anchor = GridBagConstraints.NORTH;

        // ==========================================
        // KARTU 1: PROFIL TOKO (KOP STRUK)
        // ==========================================
        JPanel storeCard = createRoundedCard();
        storeCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 6, 8, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        JPanel headerToko = createCardHeader(
                "Profil Toko (Kop Struk)",
                "Informasi ini akan dicetak pada bagian atas struk transaksi kasir",
                new Color(13, 148, 136),
                new Color(204, 251, 241),
                "STORE"
        );
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; gbc.weightx = 1.0;
        gbc.insets = new Insets(0, 0, 18, 0);
        storeCard.add(headerToko, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 4, 8, 8);

        txtNamaToko = createStyledTextField("Contoh: TOKO ATK SHERENA");
        txtNoTelp = createStyledTextField("Contoh: 0812-3456-7890");

        txtAlamat = new JTextArea(3, 24);
        txtAlamat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setBackground(new Color(248, 250, 252));
        txtAlamat.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        JScrollPane spAlamat = new JScrollPane(txtAlamat);
        spAlamat.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1, true));

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        storeCard.add(createFieldLabel("Nama Toko"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        storeCard.add(txtNamaToko, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        storeCard.add(createFieldLabel("Nomor Telepon"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        storeCard.add(txtNoTelp, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        storeCard.add(createFieldLabel("Alamat Lengkap"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        storeCard.add(spAlamat, gbc);

        btnSimpan = createPrimaryButton("Simpan Profil Toko", PRIMARY_BLUE);
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(16, 4, 4, 4);
        storeCard.add(btnSimpan, gbc);

        // ==========================================
        // KARTU 2: KEAMANAN & AKUN LOGIN
        // ==========================================
        JPanel accountCard = createRoundedCard();
        accountCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(8, 6, 8, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        gbc2.anchor = GridBagConstraints.NORTHWEST;

        JPanel headerAkun = createCardHeader(
                "Keamanan Akun Login",
                "Perbarui username atau ganti password akses masuk aplikasi",
                new Color(37, 99, 235),
                new Color(219, 234, 254),
                "LOCK"
        );
        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.gridwidth = 2; gbc2.weightx = 1.0;
        gbc2.insets = new Insets(0, 0, 18, 0);
        accountCard.add(headerAkun, gbc2);

        gbc2.gridwidth = 1;
        gbc2.insets = new Insets(8, 4, 8, 8);

        txtUsernameBaru = createStyledTextField("Masukkan username baru");
        txtPasswordLama = createStyledPasswordField("Wajib diisi untuk verifikasi");
        txtPasswordBaru = createStyledPasswordField("Kosongkan jika tidak ganti password");

        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0.35;
        accountCard.add(createFieldLabel("Username"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 0.65;
        accountCard.add(txtUsernameBaru, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.weightx = 0.35;
        accountCard.add(createFieldLabel("Password Saat Ini"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 0.65;
        accountCard.add(txtPasswordLama, gbc2);

        gbc2.gridx = 0; gbc2.gridy = 3; gbc2.weightx = 0.35;
        accountCard.add(createFieldLabel("Password Baru"), gbc2);
        gbc2.gridx = 1; gbc2.weightx = 0.65;
        accountCard.add(txtPasswordBaru, gbc2);

        btnSimpanAkun = createPrimaryButton("Simpan Perubahan Akun", new Color(13, 148, 136));
        gbc2.gridx = 1; gbc2.gridy = 4;
        gbc2.fill = GridBagConstraints.NONE;
        gbc2.insets = new Insets(16, 4, 4, 4);
        accountCard.add(btnSimpanAkun, gbc2);

        // Pasang kedua kartu berdampingan
        rootGbc.gridx = 0;
        rootGbc.insets = new Insets(0, 0, 0, 10);
        gridContainer.add(storeCard, rootGbc);

        rootGbc.gridx = 1;
        rootGbc.insets = new Insets(0, 10, 0, 0);
        gridContainer.add(accountCard, rootGbc);

        add(gridContainer, BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpanSetting());
        btnSimpanAkun.addActionListener(e -> simpanAkun());
        loadData();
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
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        return card;
    }

    private JPanel createCardHeader(String title, String subtitle, Color fg, Color bg, String iconType) {
        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(241, 245, 249)),
                BorderFactory.createEmptyBorder(0, 0, 14, 0)
        ));

        JPanel iconBox = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconBox.setOpaque(false);
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.add(new JLabel(new HeaderIcon(iconType, 20, fg)));

        JPanel textCol = new JPanel();
        textCol.setOpaque(false);
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(new Color(24, 34, 48));

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(100, 116, 139));

        textCol.add(lblTitle);
        textCol.add(Box.createVerticalStrut(2));
        textCol.add(lblSub);

        header.add(iconBox, BorderLayout.WEST);
        header.add(textCol, BorderLayout.CENTER);
        return header;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(51, 65, 85));
        return lbl;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField tf = new JTextField();
        tf.setPreferredSize(new Dimension(240, 38));
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(new Color(248, 250, 252));
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #E2E8F0; margin: 0,10,0,10;");
        return tf;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.setPreferredSize(new Dimension(240, 38));
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pf.setBackground(new Color(248, 250, 252));
        pf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        pf.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #E2E8F0; margin: 0,10,0,10; showRevealButton: true;");
        return pf;
    }

    private JButton createPrimaryButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 8,18,8,18;");
        return btn;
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
            JOptionPane.showMessageDialog(this, "Profil toko berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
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

    private static class HeaderIcon implements Icon {
        private final String type;
        private final int size;
        private final Color color;

        public HeaderIcon(String type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            if ("STORE".equals(type)) {
                g2.drawRect(3, 8, s - 6, s - 10);
                g2.drawLine(2, 8, 5, 3);
                g2.drawLine(s - 2, 8, s - 5, 3);
                g2.drawLine(5, 3, s - 5, 3);
            } else {
                g2.drawRoundRect(4, 9, s - 8, s - 11, 4, 4);
                g2.drawArc(6, 3, s - 12, 10, 0, 180);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }
    }
}