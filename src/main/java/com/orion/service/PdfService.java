/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.service;

import com.orion.util.CurrencyFormatterUtil;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.orion.entity.StoreSetting;
import com.orion.entity.Transaction;
import com.orion.entity.TransactionDetail;
import com.orion.repository.StoreSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
/**
 *
 * @author Aksara
 */
@Service
@RequiredArgsConstructor
public class PdfService {

    private final StoreSettingRepository storeSettingRepository;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private StoreSetting getStoreInfo() {
        return storeSettingRepository.findAll().stream().findFirst().orElseGet(() -> {
            StoreSetting s = new StoreSetting();
            s.setNamaToko("TOKO ATK SHERENA");
            s.setAlamat("Jl. Raya Pendidikan No. 10");
            s.setNoTelp("0812-3456-7890");
            return s;
        });
    }

    public void generateStrukPdf(Transaction trx, File targetFile) throws Exception {
        StoreSetting store = getStoreInfo();
        Document document = new Document(PageSize.A5, 24, 24, 24, 24);
        PdfWriter.getInstance(document, new FileOutputStream(targetFile));
        document.open();

        Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
        Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 9);

        // Header Toko
        Paragraph header = new Paragraph(store.getNamaToko() + "\n", fontTitle);
        header.setAlignment(Element.ALIGN_CENTER);
        document.add(header);

        Paragraph subHeader = new Paragraph(store.getAlamat() + "\nTelp: " + store.getNoTelp() + "\n--------------------------------------------------\n", fontNormal);
        subHeader.setAlignment(Element.ALIGN_CENTER);
        document.add(subHeader);

        // Info Transaksi
        document.add(new Paragraph("No. Nota : " + trx.getNoInvoice(), fontNormal));
        document.add(new Paragraph("Tanggal  : " + trx.getTanggalWaktu().format(dtf), fontNormal));
        document.add(new Paragraph("Metode   : " + trx.getMetodePembayaran() + "\n\n", fontNormal));

        // Tabel Item
        PdfPTable table = new PdfPTable(new float[]{4f, 1.2f, 2.2f, 2.5f});
        table.setWidthPercentage(100);

        String[] headers = {"Barang", "Qty", "Harga", "Subtotal"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, fontBold));
            cell.setBackgroundColor(new Color(240, 240, 240));
            cell.setPadding(5);
            table.addCell(cell);
        }

        for (TransactionDetail d : trx.getDetails()) {
            String satuan = (d.getProduct() != null && d.getProduct().getSatuan() != null)
                    ? " " + d.getProduct().getSatuan() : "";
            table.addCell(new Phrase(d.getNamaBarangSnapshot(), fontNormal));
            table.addCell(new Phrase(d.getQty() + satuan, fontNormal));
            table.addCell(new Phrase(CurrencyFormatterUtil.formatRupiah(d.getHargaSatuan()), fontNormal));
            table.addCell(new Phrase(CurrencyFormatterUtil.formatRupiah(d.getSubtotal()), fontNormal));
        }
        document.add(table);

        // Ringkasan Pembayaran
        Paragraph summary = new Paragraph("\nTotal Belanja : " + CurrencyFormatterUtil.formatRupiah(trx.getTotalHarga())
                + "\nUang Bayar    : " + CurrencyFormatterUtil.formatRupiah(trx.getUangBayar())
                + "\nKembalian     : " + CurrencyFormatterUtil.formatRupiah(trx.getKembalian()), fontBold);
        summary.setAlignment(Element.ALIGN_RIGHT);
        document.add(summary);

        Paragraph footer = new Paragraph("\nTerima Kasih Atas Kunjungan Anda!", fontNormal);
        footer.setAlignment(Element.ALIGN_CENTER);
        document.add(footer);

        document.close();
    }

    public void generateLaporanPenjualanPdf(List<Transaction> transactions, LocalDate start, LocalDate end, File targetFile) throws Exception {
        StoreSetting store = getStoreInfo();
        Document document = new Document(PageSize.A4, 30, 30, 30, 30);
        PdfWriter.getInstance(document, new FileOutputStream(targetFile));
        document.open();

        Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
        Font fontBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        Font fontNormal = FontFactory.getFont(FontFactory.HELVETICA, 10);

        Paragraph title = new Paragraph("LAPORAN PENJUALAN - " + store.getNamaToko(), fontTitle);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        Paragraph period = new Paragraph("Periode: " + start + " s/d " + end + "\n\n", fontNormal);
        period.setAlignment(Element.ALIGN_CENTER);
        document.add(period);

        PdfPTable table = new PdfPTable(new float[]{1f, 3f, 2.8f, 2f, 2.5f});
        table.setWidthPercentage(100);

        String[] cols = {"No", "No. Nota", "Tanggal", "Metode", "Total Transaksi"};
        for (String col : cols) {
            PdfPCell cell = new PdfPCell(new Phrase(col, fontBold));
            cell.setBackgroundColor(new Color(226, 232, 240));
            cell.setPadding(6);
            table.addCell(cell);
        }

        int no = 1;
        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Transaction t : transactions) {
            table.addCell(new Phrase(String.valueOf(no++), fontNormal));
            table.addCell(new Phrase(t.getNoInvoice(), fontNormal));
            table.addCell(new Phrase(t.getTanggalWaktu().format(dtf), fontNormal));
            table.addCell(new Phrase(t.getMetodePembayaran(), fontNormal));
            table.addCell(new Phrase(CurrencyFormatterUtil.formatRupiah(t.getTotalHarga()), fontNormal));
            grandTotal = grandTotal.add(t.getTotalHarga());
        }
        document.add(table);

        Paragraph totalText = new Paragraph("\nTotal Pendapatan Periode Ini: " + CurrencyFormatterUtil.formatRupiah(grandTotal), fontTitle);
        totalText.setAlignment(Element.ALIGN_RIGHT);
        document.add(totalText);

        document.close();
    }
}
