package com.orion;

import com.orion.ui.MainFrame;
import com.formdev.flatlaf.FlatLightLaf;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

@SpringBootApplication
public class PosSherenaApplication {

	public static void main(String[] args) {
        // 1. Pasang tema UI modern FlatLaf
        FlatLightLaf.setup();

        // 2. Jalankan Spring Boot dalam mode Desktop (bukan Web)
        ConfigurableApplicationContext context = new SpringApplicationBuilder(PosSherenaApplication.class)
                .headless(false)
                .web(WebApplicationType.NONE)
                .run(args);

        // 3. Tes tampilkan jendela awal
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = context.getBean(MainFrame.class);
            mainFrame.setVisible(true);
        });
    }
}
