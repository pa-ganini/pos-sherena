package com.orion.ui;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import com.orion.service.AuthService;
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
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private final MainFrame MainFrame;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    @PostConstruct
    public void initUI() {
        setTitle("Login - POS Sherena");
        setSize(400, 320);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        // HEADER
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(Color.WHITE);
        JLabel lblTitle = new JLabel("POS Sherena", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(new Color(18, 43, 41));

        JLabel lblSub = new JLabel("Silakan login untuk masuk ke sistem kasir", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(100, 116, 139));

        header.add(lblTitle);
        header.add(lblSub);
        root.add(header, BorderLayout.NORTH);

        // FORM INPUT
        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setBackground(Color.WHITE);

        txtUsername = new JTextField();
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        form.add(new JLabel("Username:"));
        form.add(txtUsername);
        form.add(new JLabel("Password:"));
        form.add(txtPassword);
        root.add(form, BorderLayout.CENTER);

        // TOMBOL LOGIN
        btnLogin = new JButton("MASUK KE SISTEM");
        btnLogin.setBackground(new Color(18, 43, 41));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setPreferredSize(new Dimension(0, 40));
        btnLogin.setFocusPainted(false);
        root.add(btnLogin, BorderLayout.SOUTH);

        setContentPane(root);

        // Tekan Enter di kolom password langsung proses login
        getRootPane().setDefaultButton(btnLogin);
        btnLogin.addActionListener(e -> prosesLogin());
    }

    private void prosesLogin() {
        try {
            String username = txtUsername.getText();
            String password = new String(txtPassword.getPassword());

            authService.login(username, password);

            // Bersihkan field & buka MainFrame
            txtPassword.setText("");
            this.dispose();
            MainFrame.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Gagal", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtUsername.requestFocus();
        }
    }
}
