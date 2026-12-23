package com.sikopma.service;

import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.sikopma.dao.LaporanDao.BuktiPenjualan;
import com.sikopma.dao.LaporanDao.DetailBukti;
import com.sikopma.dao.LaporanDao.HeaderBukti;
import com.sikopma.dao.LaporanDao.RekapPenjualan;

public class LaporanPdfService {

    private static final Color WARNA_HEADER =
            new Color(232, 72, 44);

    private static final Color WARNA_TOTAL =
            new Color(245, 235, 230);

    private static final NumberFormat FORMAT_RUPIAH =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    private static final DateTimeFormatter FORMAT_TANGGAL =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static final Font FONT_JUDUL =
            new Font(
                    Font.HELVETICA,
                    16,
                    Font.BOLD,
                    WARNA_HEADER
            );

    private static final Font FONT_NORMAL =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.NORMAL
            );

    private static final Font FONT_TEBAL =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.BOLD
            );

    private static final Font FONT_HEADER =
            new Font(
                    Font.HELVETICA,
                    9,
                    Font.BOLD,
                    Color.WHITE
            );

    private static final Font FONT_KECIL =
            new Font(
                    Font.HELVETICA,
                    8,
                    Font.NORMAL,
                    Color.GRAY
            );

    // =====================================================
    // L1 - PDF BUKTI TRANSAKSI
    // =====================================================

    public void buatPdfBukti(
            Path tujuan,
            BuktiPenjualan bukti
    ) throws IOException, DocumentException {

        if (bukti == null || bukti.header() == null) {
            throw new IllegalArgumentException(
                    "Data bukti transaksi tidak tersedia."
            );
        }

        if (tujuan == null) {
            throw new IllegalArgumentException(
                    "Lokasi PDF belum ditentukan."
            );
        }

        siapkanFolder(tujuan);

        Document document = new Document(
                PageSize.A4,
                40,
                40,
                40,
                40
        );

        boolean berhasil = false;

        try (OutputStream output =
                     Files.newOutputStream(tujuan)) {

            PdfWriter.getInstance(document, output);
            document.open();

            HeaderBukti h = bukti.header();

            // Judul
            Paragraph judul = new Paragraph(
                    "BUKTI PENJUALAN SIKOPMA",
                    FONT_JUDUL
            );

            judul.setAlignment(Element.ALIGN_CENTER);
            judul.setSpacingAfter(5);

            document.add(judul);

            Paragraph subjudul = new Paragraph(
                    "Sistem Informasi Kasir Koperasi Mahasiswa",
                    FONT_NORMAL
            );

            subjudul.setAlignment(Element.ALIGN_CENTER);
            subjudul.setSpacingAfter(20);

            document.add(subjudul);

            // Informasi transaksi
            PdfPTable informasi = new PdfPTable(
                    new float[]{28, 72}
            );

            informasi.setWidthPercentage(100);

            tambahInformasi(
                    informasi,
                    "Nomor Transaksi",
                    h.nomorTransaksi()
            );

            String tanggal = h.tanggal() == null
                    ? "-"
                    : h.tanggal().format(FORMAT_TANGGAL);

            tambahInformasi(
                    informasi,
                    "Tanggal",
                    tanggal
            );

            tambahInformasi(
                    informasi,
                    "Kode Pelanggan",
                    h.kodePelanggan()
            );

            tambahInformasi(
                    informasi,
                    "Nama Pelanggan",
                    h.namaPelanggan()
            );

            tambahInformasi(
                    informasi,
                    "Jenis Pelanggan",
                    h.jenisPelanggan()
            );

            tambahInformasi(
                    informasi,
                    "Nama Petugas",
                    h.namaPetugas()
            );

            tambahInformasi(
                    informasi,
                    "Username Petugas",
                    h.usernamePetugas()
            );

            document.add(informasi);
            document.add(new Paragraph(" "));

            // Tabel produk
            PdfPTable tabel = new PdfPTable(
                    new float[]{7, 14, 27, 12, 12, 14, 14}
            );

            tabel.setWidthPercentage(100);
            tabel.setHeaderRows(1);

            String[] header = {
                    "No",
                    "Kode",
                    "Nama Produk",
                    "Jenis",
                    "Jumlah",
                    "Harga",
                    "Subtotal"
            };

            for (String kolom : header) {
                tambahHeader(tabel, kolom);
            }

            int nomor = 1;

            for (DetailBukti detail : bukti.detail()) {

                String satuan =
                        "TIMBANG".equalsIgnoreCase(
                                detail.jenisProduk()
                        )
                                ? " kg"
                                : " unit";

                tambahSel(
                        tabel,
                        String.valueOf(nomor++),
                        Element.ALIGN_CENTER
                );

                tambahSel(
                        tabel,
                        detail.kodeProduk(),
                        Element.ALIGN_LEFT
                );

                tambahSel(
                        tabel,
                        detail.namaProduk(),
                        Element.ALIGN_LEFT
                );

                tambahSel(
                        tabel,
                        detail.jenisProduk(),
                        Element.ALIGN_CENTER
                );

                tambahSel(
                        tabel,
                        detail.jumlah()
                                .stripTrailingZeros()
                                .toPlainString() + satuan,
                        Element.ALIGN_RIGHT
                );

                tambahSel(
                        tabel,
                        rupiah(detail.harga()),
                        Element.ALIGN_RIGHT
                );

                tambahSel(
                        tabel,
                        rupiah(detail.subtotal()),
                        Element.ALIGN_RIGHT
                );
            }

            if (bukti.detail().isEmpty()) {
                Paragraph kosong = new Paragraph(
                        "Tidak ada detail produk pada transaksi ini.",
                        FONT_NORMAL
                );

                document.add(kosong);
            } else {
                document.add(tabel);
            }

            document.add(new Paragraph(" "));

            // Ringkasan pembayaran
            PdfPTable ringkasan = new PdfPTable(
                    new float[]{55, 45}
            );

            ringkasan.setWidthPercentage(55);
            ringkasan.setHorizontalAlignment(
                    Element.ALIGN_RIGHT
            );

            tambahRingkasan(
                    ringkasan,
                    "Subtotal",
                    rupiah(h.subtotal()),
                    FONT_NORMAL
            );

            tambahRingkasan(
                    ringkasan,
                    "Diskon",
                    rupiah(h.diskon()),
                    FONT_NORMAL
            );

            tambahRingkasan(
                    ringkasan,
                    "TOTAL BAYAR",
                    rupiah(h.total()),
                    FONT_TEBAL
            );

            document.add(ringkasan);

            Paragraph penutup = new Paragraph(
                    "\nTerima kasih telah berbelanja di koperasi kami.",
                    FONT_NORMAL
            );

            penutup.setAlignment(Element.ALIGN_CENTER);
            document.add(penutup);

            document.close();
            berhasil = true;

        } finally {

            if (document.isOpen()) {
                document.close();
            }

            if (!berhasil) {
                Files.deleteIfExists(tujuan);
            }
        }
    }

    // =====================================================
    // L2 - PDF REKAP PENJUALAN
    // =====================================================

    public void buatPdfRekap(
            Path tujuan,
            LocalDate awal,
            LocalDate akhir,
            List<RekapPenjualan> data
    ) throws IOException, DocumentException {

        if (tujuan == null) {
            throw new IllegalArgumentException(
                    "Lokasi PDF belum ditentukan."
            );
        }

        if (awal == null || akhir == null) {
            throw new IllegalArgumentException(
                    "Periode laporan belum lengkap."
            );
        }

        if (akhir.isBefore(awal)) {
            throw new IllegalArgumentException(
                    "Tanggal akhir tidak boleh sebelum tanggal awal."
            );
        }

        if (data == null) {
            throw new IllegalArgumentException(
                    "Data rekap tidak tersedia."
            );
        }

        siapkanFolder(tujuan);

        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        boolean berhasil = false;

        try (OutputStream output = Files.newOutputStream(tujuan)) {

            PdfWriter.getInstance(document, output);
            document.open();

            // Judul, subjudul, dan periode
            Paragraph judul = new Paragraph(
                    "REKAP PENJUALAN PER PERIODE", FONT_JUDUL);
            judul.setAlignment(Element.ALIGN_CENTER);
            document.add(judul);

            Paragraph subjudul = new Paragraph(
                    "SiKopma - Sistem Informasi Kasir Koperasi Mahasiswa",
                    FONT_KECIL);
            subjudul.setAlignment(Element.ALIGN_CENTER);
            subjudul.setSpacingAfter(12);
            document.add(subjudul);

            Paragraph periode = new Paragraph(
                    "Periode: " + awal + " s.d. " + akhir, FONT_TEBAL);
            periode.setAlignment(Element.ALIGN_CENTER);
            periode.setSpacingAfter(12);
            document.add(periode);

            // Tabel rekap
            PdfPTable tabel = new PdfPTable(
                    new float[]{6, 30, 16, 14, 12, 22});
            tabel.setWidthPercentage(100);
            tabel.setHeaderRows(1);

            for (String kolom : new String[]{
                    "No", "Pelanggan", "Jenis",
                    "Jml Transaksi", "Jml Item", "Total Penjualan"}) {
                tambahHeader(tabel, kolom);
            }

            int nomor = 1;
            int jumlahTransaksi = 0;
            int jumlahItem = 0;
            BigDecimal totalPenjualan = BigDecimal.ZERO;

            for (RekapPenjualan r : data) {
                tambahSel(tabel, String.valueOf(nomor++), Element.ALIGN_CENTER);
                tambahSel(tabel, r.namaPelanggan(), Element.ALIGN_LEFT);
                tambahSel(tabel, r.jenisPelanggan(), Element.ALIGN_LEFT);
                tambahSel(tabel, String.valueOf(r.jumlahTransaksi()), Element.ALIGN_CENTER);
                tambahSel(tabel, String.valueOf(r.jumlahDetail()), Element.ALIGN_CENTER);
                tambahSel(tabel, rupiah(r.totalPenjualan()), Element.ALIGN_RIGHT);

                jumlahTransaksi += r.jumlahTransaksi();
                jumlahItem += r.jumlahDetail();
                totalPenjualan = totalPenjualan.add(r.totalPenjualan());
            }

            // Baris total: "TOTAL" menggabungkan 3 kolom pertama
            tambahTotal(tabel, "TOTAL", 3, Element.ALIGN_RIGHT);
            tambahTotal(tabel, String.valueOf(jumlahTransaksi), 1, Element.ALIGN_CENTER);
            tambahTotal(tabel, String.valueOf(jumlahItem), 1, Element.ALIGN_CENTER);
            tambahTotal(tabel, rupiah(totalPenjualan), 1, Element.ALIGN_RIGHT);

            document.add(tabel);

            // Waktu cetak
            Paragraph dicetak = new Paragraph(
                    "Dicetak: " + LocalDateTime.now().format(FORMAT_TANGGAL),
                    FONT_KECIL);
            dicetak.setSpacingBefore(12);
            document.add(dicetak);

            document.close();
            berhasil = true;

        } finally {

            if (document.isOpen()) {
                document.close();
            }

            if (!berhasil) {
                Files.deleteIfExists(tujuan);
            }
        }
    }

    // =====================================================
    // HELPER TABEL PDF
    // =====================================================

    private void tambahHeader(
            PdfPTable tabel,
            String teks
    ) {

        PdfPCell cell = new PdfPCell(
                new Phrase(teks, FONT_HEADER)
        );

        cell.setBackgroundColor(WARNA_HEADER);
        cell.setHorizontalAlignment(
                Element.ALIGN_CENTER
        );
        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );
        cell.setPadding(7);

        tabel.addCell(cell);
    }

    private void tambahSel(
            PdfPTable tabel,
            String teks,
            int alignment
    ) {

        PdfPCell cell = new PdfPCell(
                new Phrase(
                        teks == null ? "-" : teks,
                        FONT_NORMAL
                )
        );

        cell.setHorizontalAlignment(alignment);
        cell.setVerticalAlignment(
                Element.ALIGN_MIDDLE
        );
        cell.setPadding(6);

        tabel.addCell(cell);
    }

    private void tambahTotal(
            PdfPTable tabel,
            String teks,
            int colspan,
            int alignment
    ) {

        PdfPCell cell = new PdfPCell(new Phrase(teks, FONT_TEBAL));
        cell.setColspan(colspan);
        cell.setHorizontalAlignment(alignment);
        cell.setBackgroundColor(WARNA_TOTAL);
        cell.setPadding(6);

        tabel.addCell(cell);
    }

    private void tambahInformasi(
            PdfPTable tabel,
            String label,
            String isi
    ) {

        PdfPCell kiri = new PdfPCell(
                new Phrase(label, FONT_TEBAL)
        );

        PdfPCell kanan = new PdfPCell(
                new Phrase(isi == null ? "-" : isi, FONT_NORMAL)
        );

        kiri.setBorder(Rectangle.NO_BORDER);
        kanan.setBorder(Rectangle.NO_BORDER);

        kiri.setPadding(4);
        kanan.setPadding(4);

        tabel.addCell(kiri);
        tabel.addCell(kanan);
    }

    private void tambahRingkasan(
            PdfPTable tabel,
            String label,
            String isi,
            Font font
    ) {

        PdfPCell kiri = new PdfPCell(
                new Phrase(label, font)
        );

        PdfPCell kanan = new PdfPCell(
                new Phrase(isi, font)
        );

        kiri.setPadding(7);
        kanan.setPadding(7);

        kiri.setBackgroundColor(WARNA_TOTAL);
        kanan.setBackgroundColor(WARNA_TOTAL);

        kanan.setHorizontalAlignment(
                Element.ALIGN_RIGHT
        );

        tabel.addCell(kiri);
        tabel.addCell(kanan);
    }

    // =====================================================
    // FORMAT RUPIAH
    // =====================================================

    private String rupiah(BigDecimal nilai) {

        BigDecimal aman = nilai == null
                ? BigDecimal.ZERO
                : nilai;

        return FORMAT_RUPIAH.format(aman)
                .replace('\u00A0', ' ');
    }

    // =====================================================
    // MENYIAPKAN LOKASI PDF
    // =====================================================

    private void siapkanFolder(Path tujuan)
            throws IOException {

        Path absolut = tujuan.toAbsolutePath();
        Path folder = absolut.getParent();

        if (folder != null) {
            Files.createDirectories(folder);
        }
    }
}