package com.orion.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.orion.entity.StoreSetting;
import com.orion.entity.Transaction;
import com.orion.entity.TransactionDetail;
import com.orion.repository.StoreSettingRepository;
import com.orion.util.CurrencyFormatterUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PdfService {

    private final StoreSettingRepository storeSettingRepository;
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd MMM yyyy");

    // Palet warna senada dengan UI Kasir
    private static final Color PRIMARY_BLUE = new Color(16, 78, 128);
    private static final Color TEXT_DARK = new Color(24, 34, 48);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color BORDER_LIGHT = new Color(226, 232, 240);
    private static final Color BG_SOFT = new Color(248, 250, 252);
    private static final Color BG_HEADER_TBL = new Color(241, 245, 249);
    private static final Color GREEN_BG = new Color(220, 252, 231);
    private static final Color GREEN_TEXT = new Color(21, 128, 61);
    private static final Color BLUE_BADGE_BG = new Color(219, 234, 254);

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
        Document document = new Document(PageSize.A5, 22, 22, 22, 22);
        PdfWriter.getInstance(document, new FileOutputStream(targetFile));
        document.open();

        Font fStoreName = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, Color.WHITE);
        Font fStoreSub = FontFactory.getFont(FontFactory.HELVETICA, 8, new Color(226, 232, 240));
        Font fNotaLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.WHITE);
        Font fLabel = FontFactory.getFont(FontFactory.HELVETICA, 8, TEXT_MUTED);
        Font fValueBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, TEXT_DARK);
        Font fTblHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, TEXT_DARK);
        Font fTblBody = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, TEXT_DARK);
        Font fTotalLabel = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, TEXT_DARK);
        Font fTotalValue = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, PRIMARY_BLUE);
        Font fChange = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, GREEN_TEXT);
        Font fFooter = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, TEXT_MUTED);

        // ==========================================
        // 1. HEADER BANNER BIRU
        // ==========================================
        PdfPTable headerTable = new PdfPTable(new float[]{6.5f, 3.5f});
        headerTable.setWidthPercentage(100);
        headerTable.setSpacingAfter(12);

        PdfPCell leftHeader = new PdfPCell();
        leftHeader.setBackgroundColor(PRIMARY_BLUE);
        leftHeader.setBorder(Rectangle.NO_BORDER);
        leftHeader.setPadding(12);
        leftHeader.addElement(new Paragraph(store.getNamaToko().toUpperCase(), fStoreName));
        Paragraph pAlamat = new Paragraph(store.getAlamat() + "\nWA / Telp: " + store.getNoTelp(), fStoreSub);
        pAlamat.setSpacingBefore(3);
        leftHeader.addElement(pAlamat);

        PdfPCell rightHeader = new PdfPCell();
        rightHeader.setBackgroundColor(PRIMARY_BLUE);
        rightHeader.setBorder(Rectangle.NO_BORDER);
        rightHeader.setVerticalAlignment(Element.ALIGN_MIDDLE);
        rightHeader.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rightHeader.setPadding(12);
        Paragraph pNota = new Paragraph("NOTA\nPENJUALAN", fNotaLabel);
        pNota.setAlignment(Element.ALIGN_RIGHT);
        rightHeader.addElement(pNota);

        headerTable.addCell(leftHeader);
        headerTable.addCell(rightHeader);
        document.add(headerTable);

        // ==========================================
        // 2. KOTAK INFO TRANSAKSI
        // ==========================================
        PdfPTable infoTable = new PdfPTable(new float[]{4f, 3.5f, 2.5f});
        infoTable.setWidthPercentage(100);
        infoTable.setSpacingAfter(12);

        infoTable.addCell(createInfoCell("NO. NOTA", trx.getNoInvoice(), fLabel, fValueBold, Element.ALIGN_LEFT));
        infoTable.addCell(createInfoCell("TANGGAL", trx.getTanggalWaktu().format(dtf), fLabel, fValueBold, Element.ALIGN_LEFT));

        PdfPCell methodCell = new PdfPCell();
        methodCell.setBackgroundColor(BG_SOFT);
        methodCell.setBorderColor(BORDER_LIGHT);
        methodCell.setBorderWidth(0.5f);
        methodCell.setPadding(8);
        methodCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph pMethodLbl = new Paragraph("METODE", fLabel);
        pMethodLbl.setAlignment(Element.ALIGN_RIGHT);
        Font fMethodVal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, PRIMARY_BLUE);
        Paragraph pMethodVal = new Paragraph(trx.getMetodePembayaran() != null ? trx.getMetodePembayaran() : "TUNAI", fMethodVal);
        pMethodVal.setAlignment(Element.ALIGN_RIGHT);
        methodCell.addElement(pMethodLbl);
        methodCell.addElement(pMethodVal);
        infoTable.addCell(methodCell);

        document.add(infoTable);

        // ==========================================
        // 3. TABEL DAFTAR BARANG (MINIMALIS TANPA GARIS VERTIKAL)
        // ==========================================
        PdfPTable table = new PdfPTable(new float[]{4.4f, 1.3f, 2.1f, 2.2f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(12);

        String[] headers = {"NAMA BARANG", "QTY", "HARGA", "SUBTOTAL"};
        int[] aligns = {Element.ALIGN_LEFT, Element.ALIGN_CENTER, Element.ALIGN_RIGHT, Element.ALIGN_RIGHT};

        for (int i = 0; i < headers.length; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(headers[i], fTblHeader));
            cell.setBackgroundColor(BG_HEADER_TBL);
            cell.setHorizontalAlignment(aligns[i]);
            cell.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
            cell.setBorderColor(BORDER_LIGHT);
            cell.setBorderWidth(0.8f);
            cell.setPaddingTop(7);
            cell.setPaddingBottom(7);
            cell.setPaddingLeft(6);
            cell.setPaddingRight(6);
            table.addCell(cell);
        }

        boolean zebra = false;
        for (TransactionDetail d : trx.getDetails()) {
            Color rowBg = zebra ? BG_SOFT : Color.WHITE;
            zebra = !zebra;

            // Tampilkan nama barang apa adanya (sudah termasuk "(Pcs)" / "(Pack)" dari snapshot)
            table.addCell(createItemCell(d.getNamaBarangSnapshot(), fTblBody, Element.ALIGN_LEFT, rowBg));
            table.addCell(createItemCell(String.valueOf(d.getQty()), fTblBody, Element.ALIGN_CENTER, rowBg));
            table.addCell(createItemCell(CurrencyFormatterUtil.formatRupiah(d.getHargaSatuan()), fTblBody, Element.ALIGN_RIGHT, rowBg));
            table.addCell(createItemCell(CurrencyFormatterUtil.formatRupiah(d.getSubtotal()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, TEXT_DARK), Element.ALIGN_RIGHT, rowBg));
        }
        document.add(table);

        // ==========================================
        // 4. RINGKASAN PEMBAYARAN (KANAN BAWAH)
        // ==========================================
        PdfPTable summaryWrap = new PdfPTable(new float[]{4.2f, 5.8f});
        summaryWrap.setWidthPercentage(100);
        summaryWrap.setSpacingAfter(18);

        // Kolom kiri kosong (bisa dipakai catatan singkat)
        PdfPCell noteCell = new PdfPCell();
        noteCell.setBorder(Rectangle.NO_BORDER);
        noteCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        noteCell.setPaddingRight(10);
        Paragraph pNote = new Paragraph("Catatan:\nBarang yang sudah dibeli dapat dicek kembali bersama kasir.", fFooter);
        noteCell.addElement(pNote);
        summaryWrap.addCell(noteCell);

        // Kolom kanan: Tabel rincian angka
        PdfPTable sumTable = new PdfPTable(new float[]{5f, 5f});
        sumTable.setWidthPercentage(100);

        addSummaryRow(sumTable, "Total Belanja", CurrencyFormatterUtil.formatRupiah(trx.getTotalHarga()),
                fTotalLabel, fTotalValue, Color.WHITE, false);
        addSummaryRow(sumTable, "Uang Bayar", CurrencyFormatterUtil.formatRupiah(trx.getUangBayar()),
                fLabel, fValueBold, Color.WHITE, false);
        addSummaryRow(sumTable, "Kembalian", CurrencyFormatterUtil.formatRupiah(trx.getKembalian()),
                fChange, fChange, GREEN_BG, true);

        PdfPCell rightSumCell = new PdfPCell(sumTable);
        rightSumCell.setBorder(Rectangle.NO_BORDER);
        summaryWrap.addCell(rightSumCell);

        document.add(summaryWrap);

        // ==========================================
        // 5. FOOTER
        // ==========================================
        PdfPTable footerLine = new PdfPTable(1);
        footerLine.setWidthPercentage(100);
        PdfPCell lineCell = new PdfPCell(new Phrase("Terima kasih telah berbelanja di " + store.getNamaToko() + "!", fFooter));
        lineCell.setBorder(Rectangle.TOP);
        lineCell.setBorderColor(BORDER_LIGHT);
        lineCell.setBorderWidth(0.8f);
        lineCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        lineCell.setPaddingTop(10);
        footerLine.addCell(lineCell);
        document.add(footerLine);

        document.close();
    }

    public void generateLaporanPenjualanPdf(List<Transaction> transactions, LocalDate start, LocalDate end, File targetFile) throws Exception {
        StoreSetting store = getStoreInfo();
        Document document = new Document(PageSize.A4, 30, 30, 30, 30);
        PdfWriter.getInstance(document, new FileOutputStream(targetFile));
        document.open();

        Font fTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.WHITE);
        Font fSub = FontFactory.getFont(FontFactory.HELVETICA, 9, new Color(226, 232, 240));
        Font fTblHeader = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, TEXT_DARK);
        Font fTblBody = FontFactory.getFont(FontFactory.HELVETICA, 9, TEXT_DARK);
        Font fTotalLbl = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, TEXT_DARK);
        Font fTotalVal = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, PRIMARY_BLUE);

        // Header Banner Laporan
        PdfPTable header = new PdfPTable(1);
        header.setWidthPercentage(100);
        header.setSpacingAfter(14);
        PdfPCell hCell = new PdfPCell();
        hCell.setBackgroundColor(PRIMARY_BLUE);
        hCell.setBorder(Rectangle.NO_BORDER);
        hCell.setPadding(14);
        hCell.addElement(new Paragraph("LAPORAN PENJUALAN - " + store.getNamaToko().toUpperCase(), fTitle));
        hCell.addElement(new Paragraph("Periode: " + start.format(df) + " s/d " + end.format(df), fSub));
        header.addCell(hCell);
        document.add(header);

        // Tabel Laporan
        PdfPTable table = new PdfPTable(new float[]{0.9f, 3.1f, 2.5f, 1.8f, 2.7f});
        table.setWidthPercentage(100);
        table.setSpacingAfter(14);

        String[] cols = {"NO", "NO. NOTA", "TANGGAL", "METODE", "TOTAL TRANSAKSI"};
        int[] aligns = {Element.ALIGN_CENTER, Element.ALIGN_LEFT, Element.ALIGN_LEFT, Element.ALIGN_CENTER, Element.ALIGN_RIGHT};

        for (int i = 0; i < cols.length; i++) {
            PdfPCell cell = new PdfPCell(new Phrase(cols[i], fTblHeader));
            cell.setBackgroundColor(BG_HEADER_TBL);
            cell.setHorizontalAlignment(aligns[i]);
            cell.setBorder(Rectangle.TOP | Rectangle.BOTTOM);
            cell.setBorderColor(BORDER_LIGHT);
            cell.setBorderWidth(0.8f);
            cell.setPadding(7);
            table.addCell(cell);
        }

        int no = 1;
        boolean zebra = false;
        BigDecimal grandTotal = BigDecimal.ZERO;
        for (Transaction t : transactions) {
            Color rowBg = zebra ? BG_SOFT : Color.WHITE;
            zebra = !zebra;

            table.addCell(createItemCell(String.valueOf(no++), fTblBody, Element.ALIGN_CENTER, rowBg));
            table.addCell(createItemCell(t.getNoInvoice(), fTblBody, Element.ALIGN_LEFT, rowBg));
            table.addCell(createItemCell(t.getTanggalWaktu().format(dtf), fTblBody, Element.ALIGN_LEFT, rowBg));
            table.addCell(createItemCell(t.getMetodePembayaran(), fTblBody, Element.ALIGN_CENTER, rowBg));
            table.addCell(createItemCell(CurrencyFormatterUtil.formatRupiah(t.getTotalHarga()),
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, TEXT_DARK), Element.ALIGN_RIGHT, rowBg));

            grandTotal = grandTotal.add(t.getTotalHarga());
        }
        document.add(table);

        // Kotak Total Pendapatan
        PdfPTable totalBox = new PdfPTable(new float[]{6f, 4f});
        totalBox.setWidthPercentage(100);
        PdfPCell empty = new PdfPCell(new Phrase(""));
        empty.setBorder(Rectangle.NO_BORDER);
        totalBox.addCell(empty);

        PdfPCell totCell = new PdfPCell();
        totCell.setBackgroundColor(BLUE_BADGE_BG);
        totCell.setBorder(Rectangle.NO_BORDER);
        totCell.setPadding(12);
        Paragraph pLbl = new Paragraph("TOTAL PENDAPATAN", fTotalLbl);
        pLbl.setAlignment(Element.ALIGN_RIGHT);
        Paragraph pVal = new Paragraph(CurrencyFormatterUtil.formatRupiah(grandTotal), fTotalVal);
        pVal.setAlignment(Element.ALIGN_RIGHT);
        totCell.addElement(pLbl);
        totCell.addElement(pVal);
        totalBox.addCell(totCell);

        document.add(totalBox);
        document.close();
    }

    // ==========================================
    // HELPER CELL STYLING
    // ==========================================
    private PdfPCell createInfoCell(String label, String value, Font fLabel, Font fValue, int align) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(BG_SOFT);
        cell.setBorderColor(BORDER_LIGHT);
        cell.setBorderWidth(0.5f);
        cell.setPadding(8);
        Paragraph pLbl = new Paragraph(label, fLabel);
        pLbl.setAlignment(align);
        Paragraph pVal = new Paragraph(value != null ? value : "-", fValue);
        pVal.setAlignment(align);
        cell.addElement(pLbl);
        cell.addElement(pVal);
        return cell;
    }

    private PdfPCell createItemCell(String text, Font font, int align, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "", font));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(align);
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(BORDER_LIGHT);
        cell.setBorderWidth(0.5f);
        cell.setPaddingTop(6);
        cell.setPaddingBottom(6);
        cell.setPaddingLeft(6);
        cell.setPaddingRight(6);
        return cell;
    }

    private void addSummaryRow(PdfPTable table, String label, String value,
                               Font fLabel, Font fValue, Color bg, boolean isHighlight) {
        PdfPCell cLbl = new PdfPCell(new Phrase(label, fLabel));
        cLbl.setBackgroundColor(bg);
        cLbl.setBorder(isHighlight ? Rectangle.NO_BORDER : Rectangle.BOTTOM);
        cLbl.setBorderColor(BORDER_LIGHT);
        cLbl.setBorderWidth(0.5f);
        cLbl.setPadding(isHighlight ? 8 : 5);
        cLbl.setHorizontalAlignment(Element.ALIGN_LEFT);

        PdfPCell cVal = new PdfPCell(new Phrase(value, fValue));
        cVal.setBackgroundColor(bg);
        cVal.setBorder(isHighlight ? Rectangle.NO_BORDER : Rectangle.BOTTOM);
        cVal.setBorderColor(BORDER_LIGHT);
        cVal.setBorderWidth(0.5f);
        cVal.setPadding(isHighlight ? 8 : 5);
        cVal.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(cLbl);
        table.addCell(cVal);
    }
}