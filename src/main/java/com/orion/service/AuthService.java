/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.service;

import com.orion.entity.User;
import com.orion.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;
/**
 *
 * @author Aksara
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private User currentUser;

    @PostConstruct
    public void initDefaultAdmin() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(hashPassword("admin123"));
            admin.setNama("Administrator Toko");
            userRepository.save(admin);
        }
    }

    public User login(String username, String rawPassword) {
        if (username == null || username.trim().isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Username dan password wajib diisi!");
        }

        // Menggunakan Parameterized Query (PreparedStatement) via JPA -> kebal SQL Injection
        Optional<User> userOpt = userRepository.findByUsername(username.trim());

        if (userOpt.isEmpty()) {
            // Pesan error disamakan agar penyerang tidak bisa menebak username yang terdaftar
            throw new IllegalArgumentException("Username atau password salah!");
        }

        User user = userOpt.get();
        String hashedInput = hashPassword(rawPassword);

        // Verifikasi password dilakukan di Java, bukan di query SQL
        if (!user.getPassword().equals(hashedInput) && !user.getPassword().equals(rawPassword)) {
            throw new IllegalArgumentException("Username atau password salah!");
        }

        this.currentUser = user;
        return user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public static String hashPassword(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Gagal mengenkripsi password", e);
        }
    }
}
