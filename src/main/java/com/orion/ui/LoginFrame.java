package com.orion.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.orion.entity.User;
import com.orion.service.AuthService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.GeneralPath;

@Component
@RequiredArgsConstructor
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final ApplicationContext context;

    private JTextField txtLoginUser;
    private JPasswordField txtLoginPass;

    private final int CARD_W = 780;
    private final int CARD_H = 440;

    @PostConstruct
    public void initUI() {
        setTitle("POS Sherena - Login");
        setSize(CARD_W, CARD_H);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainCanvas = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                g2.setColor(Color.WHITE);
                g2.fillRect(0, 0, w, h);

                int overlayW = w / 2;
                int overlayX = w / 2;
                double curveDepth = 105.0;

                    GradientPaint gp = new GradientPaint(
                        overlayX, 0, new Color(16, 78, 128),
                        overlayX + overlayW, h, new Color(25, 118, 158)
                );

                g2.setPaint(gp);

                GeneralPath curve = new GeneralPath();
                curve.moveTo(overlayX + curveDepth, 0);
                curve.lineTo(w, 0);
                curve.lineTo(w, h);
                curve.lineTo(overlayX + curveDepth, h);
                curve.quadTo(overlayX - (curveDepth * 0.35), h / 2.0, overlayX + curveDepth, 0);
                curve.closePath();

                g2.fill(curve);
                g2.dispose();
            }
        };

        // PANEL FORM SIGN IN (Sisi Kiri)
        JPanel loginFormPanel = new JPanel();
        loginFormPanel.setOpaque(false);
        loginFormPanel.setLayout(new BoxLayout(loginFormPanel, BoxLayout.Y_AXIS));
        loginFormPanel.setBorder(BorderFactory.createEmptyBorder(65, 45, 50, 45));
        loginFormPanel.setBounds(0, 0, CARD_W / 2, CARD_H);

        JLabel title = new JLabel("Sign In");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(new Color(16, 78, 128));
        title.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Masukkan username dan password Anda");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        txtLoginUser = new JTextField();
        txtLoginUser.setMaximumSize(new Dimension(280, 40));
        txtLoginUser.setPreferredSize(new Dimension(280, 40));
        txtLoginUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtLoginUser.setBackground(new Color(238, 241, 241));
        txtLoginUser.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Username");
        txtLoginUser.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 0,12,0,12;");
        txtLoginUser.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        txtLoginPass = new JPasswordField();
        txtLoginPass.setMaximumSize(new Dimension(280, 40));
        txtLoginPass.setPreferredSize(new Dimension(280, 40));
        txtLoginPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtLoginPass.setBackground(new Color(238, 241, 241));
        txtLoginPass.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Password");
        txtLoginPass.putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderWidth: 0; margin: 0,12,0,12; showRevealButton: true;");
        txtLoginPass.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        txtLoginPass.addActionListener(e -> prosesLogin());

        JButton btnLogin = new JButton("SIGN IN");
        btnLogin.setMaximumSize(new Dimension(170, 40));
        btnLogin.setPreferredSize(new Dimension(170, 40));
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogin.setBackground(new Color(16, 78, 128));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.putClientProperty(FlatClientProperties.STYLE, "arc: 14; borderWidth: 0;");
        btnLogin.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> prosesLogin());

        loginFormPanel.add(title);
        loginFormPanel.add(Box.createVerticalStrut(8));
        loginFormPanel.add(sub);
        loginFormPanel.add(Box.createVerticalStrut(28));
        loginFormPanel.add(txtLoginUser);
        loginFormPanel.add(Box.createVerticalStrut(14));
        loginFormPanel.add(txtLoginPass);
        loginFormPanel.add(Box.createVerticalStrut(26));
        loginFormPanel.add(btnLogin);

        mainCanvas.add(loginFormPanel);

        // PANEL INFO BRAND (Sisi Kanan Melengkung)
        JPanel rightOverlayPanel = new JPanel();
        rightOverlayPanel.setOpaque(false);
        rightOverlayPanel.setLayout(new BoxLayout(rightOverlayPanel, BoxLayout.Y_AXIS));
        rightOverlayPanel.setBounds((CARD_W / 2) + 25, 135, (CARD_W / 2) - 35, 180);

        JLabel lblBrand = new JLabel("POS Sherena");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);

        JLabel lblDesc = new JLabel("<html><div style='text-align:center; width:220px;'>Sistem Kasir, Manajemen Stok, dan Laporan Penjualan Toko ATK.</div></html>");
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(220, 235, 233));
        lblDesc.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        lblDesc.setHorizontalAlignment(SwingConstants.CENTER);

        rightOverlayPanel.add(lblBrand);
        rightOverlayPanel.add(Box.createVerticalStrut(14));
        rightOverlayPanel.add(lblDesc);

        mainCanvas.add(rightOverlayPanel);
        setContentPane(mainCanvas);
    }

    private void prosesLogin() {
        try {
            User user = authService.login(txtLoginUser.getText(), new String(txtLoginPass.getPassword()));
            if (user != null) {
                txtLoginPass.setText("");
                this.dispose();
                MainFrame mainFrame = context.getBean(MainFrame.class);
                mainFrame.setVisible(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}