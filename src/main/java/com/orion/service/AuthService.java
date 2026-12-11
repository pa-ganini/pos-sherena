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

        Optional<User> userOpt = userRepository.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            throw new IllegalArgumentException("Username atau password salah!");
        }

        User user = userOpt.get();
        String hashedInput = hashPassword(rawPassword);

        // Hanya bandingkan dengan hasil hash
        if (!user.getPassword().equals(hashedInput)) {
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
    
    public User updateCurrentUserCredentials(String passwordLama, String usernameBaru, String passwordBaru) {
        if (currentUser == null) {
            throw new IllegalStateException("Sesi login tidak ditemukan. Silakan login ulang.");
        }
        if (passwordLama == null || passwordLama.isEmpty()) {
            throw new IllegalArgumentException("Password saat ini wajib diisi untuk verifikasi!");
        }

        // Cocokkan password lama dengan hash di database
        String hashedOld = hashPassword(passwordLama);
        if (!currentUser.getPassword().equals(hashedOld)) {
            throw new IllegalArgumentException("Password saat ini salah!");
        }

        boolean adaPerubahan = false;

        // Ubah username jika diisi dan berbeda dari yang sekarang
        if (usernameBaru != null && !usernameBaru.trim().isEmpty()) {
            String cleanUsername = usernameBaru.trim();
            if (!cleanUsername.equalsIgnoreCase(currentUser.getUsername())) {
                if (userRepository.findByUsername(cleanUsername).isPresent()) {
                    throw new IllegalArgumentException("Username '" + cleanUsername + "' sudah digunakan!");
                }
                currentUser.setUsername(cleanUsername);
                adaPerubahan = true;
            }
        }

        // Ubah password jika diisi
        if (passwordBaru != null && !passwordBaru.isEmpty()) {
            if (passwordBaru.length() < 4) {
                throw new IllegalArgumentException("Password baru minimal 4 karakter!");
            }
            currentUser.setPassword(hashPassword(passwordBaru));
            adaPerubahan = true;
        }

        if (!adaPerubahan) {
            throw new IllegalArgumentException("Isi username baru atau password baru yang ingin diubah!");
        }

        this.currentUser = userRepository.save(currentUser);
        return this.currentUser;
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
