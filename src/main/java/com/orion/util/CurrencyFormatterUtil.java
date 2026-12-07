/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.util;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
/**
 *
 * @author Aksara
 */
public class CurrencyFormatterUtil {

    private static final DecimalFormat FORMATTER;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        FORMATTER = new DecimalFormat("#,###", symbols);
        FORMATTER.setGroupingUsed(true);
    }

    /**
     * 1. Pasang auto-format titik ribuan secara real-time pada JTextField
     */
    public static void apply(JTextField textField) {
        textField.getDocument().addDocumentListener(new DocumentListener() {
            private boolean isUpdating = false;

            private void formatText() {
                if (isUpdating) return;
                SwingUtilities.invokeLater(() -> {
                    isUpdating = true;
                    try {
                        String raw = textField.getText().replaceAll("[^0-9]", "");
                        if (raw.isEmpty()) {
                            if (!textField.getText().isEmpty()) {
                                textField.setText("");
                            }
                        } else {
                            long value = Long.parseLong(raw);
                            String formatted = FORMATTER.format(value);
                            if (!textField.getText().equals(formatted)) {
                                textField.setText(formatted);
                                textField.setCaretPosition(formatted.length());
                            }
                        }
                    } catch (NumberFormatException ignored) {
                    } finally {
                        isUpdating = false;
                    }
                });
            }

            @Override
            public void insertUpdate(DocumentEvent e) { formatText(); }

            @Override
            public void removeUpdate(DocumentEvent e) { formatText(); }

            @Override
            public void changedUpdate(DocumentEvent e) { formatText(); }
        });
    }

    /**
     * 2. Mengubah teks bertitik ("10.000") kembali menjadi BigDecimal murni (10000)
     */
    public static BigDecimal parseToBigDecimal(String text) {
        if (text == null || text.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        String digitsOnly = text.replaceAll("[^0-9]", "");
        if (digitsOnly.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(digitsOnly);
    }

    /**
     * 3. Memformat angka menjadi String bertitik tanpa "Rp" dan tanpa ",00" -> "10.000"
     */
    public static String formatNumber(Number number) {
        if (number == null) return "";
        return FORMATTER.format(number.longValue());
    }

    /**
     * 4. Memformat angka menjadi Rupiah bertitik TANPA ",00" -> "Rp 10.000"
     */
    public static String formatRupiah(Number number) {
        if (number == null) return "Rp 0";
        return "Rp " + FORMATTER.format(number.longValue());
    }
}
