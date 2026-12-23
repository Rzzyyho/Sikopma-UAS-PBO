package com.sikopma.view;

import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import com.lowagie.text.DocumentException;
import com.sikopma.dao.LaporanDao;
import com.sikopma.dao.LaporanDao.BuktiPenjualan;
import com.sikopma.dao.LaporanDao.DetailBukti;
import com.sikopma.dao.LaporanDao.RekapPenjualan;
import com.sikopma.service.LaporanPdfService;
import com.sikopma.service.LaporanService;

public class LaporanFrame extends JFrame {

    // =====================================================
    // SERVICE
    // =====================================================

    private final LaporanService laporanService =
            new LaporanService(new LaporanDao());

    private final LaporanPdfService pdfService =
            new LaporanPdfService();

    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    // =====================================================
    // KOMPONEN L1
    // =====================================================

    private final JTextField txtNomorTransaksi =
            new JTextField(22);

    private final JLabel lblInfoBukti =
            new JLabel(
                    "Belum ada transaksi yang ditampilkan."
            );

    private final DefaultTableModel modelBukti =
            new DefaultTableModel(
                    new Object[]{
                            "Kode Produk",
                            "Nama Produk",
                            "Jenis",
                            "Jumlah",
                            "Harga",
                            "Subtotal"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(
                        int row,
                        int column
                ) {
                    return false;
                }
            };

    private final JTable tabelBukti =
            new JTable(modelBukti);

    private final JButton btnPreviewBukti =
            new JButton("Preview Bukti");

    private BuktiPenjualan buktiAktif;

    // =====================================================
    // KOMPONEN L2
    // =====================================================

    private final JTextField txtTanggalAwal =
            new JTextField(
                    LocalDate.now()
                            .withDayOfMonth(1)
                            .toString(),
                    12
            );

    private final JTextField txtTanggalAkhir =
            new JTextField(
                    LocalDate.now().toString(),
                    12
            );

    private final JLabel lblInfoRekap =
            new JLabel(
                    "Belum ada laporan yang ditampilkan."
            );

    private final DefaultTableModel modelRekap =
            new DefaultTableModel(
                    new Object[]{
                            "No",
                            "Kode Pelanggan",
                            "Nama Pelanggan",
                            "Jenis",
                            "Jumlah Transaksi",
                            "Subtotal",
                            "Diskon",
                            "Total Penjualan",
                            "Jumlah Detail"
                    },
                    0
            ) {
                @Override
                public boolean isCellEditable(
                        int row,
                        int column
                ) {
                    return false;
                }
            };

    private final JTable tabelRekap =
            new JTable(modelRekap);

    private final JButton btnSimpanRekap =
            new JButton("Cetak PDF dan Preview");

    private List<RekapPenjualan> rekapAktif =
            List.of();

    private LocalDate periodeAwalAktif;
    private LocalDate periodeAkhirAktif;

    private boolean rekapSudahDitampilkan = false;

    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public LaporanFrame() {

        setTitle("SiKopma - Laporan Penjualan");
        setSize(1150, 680);
        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                WindowConstants.DISPOSE_ON_CLOSE
        );

        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
                "LAPORAN PENJUALAN SIKOPMA",
                SwingConstants.CENTER
        );

        judul.setFont(
                judul.getFont().deriveFont(
                        Font.BOLD,
                        20f
                )
        );

        judul.setBorder(
                BorderFactory.createEmptyBorder(
                        14, 10, 10, 10
                )
        );

        JTabbedPane tab = new JTabbedPane();

        tab.addTab(
                "L1 - Bukti Transaksi",
                buatPanelBukti()
        );

        tab.addTab(
                "L2 - Rekap Periode",
                buatPanelRekap()
        );

        add(judul, BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);

        btnPreviewBukti.setEnabled(false);
        btnSimpanRekap.setEnabled(false);
    }

    // =====================================================
    // PANEL L1
    // =====================================================

    private JPanel buatPanelBukti() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        JPanel filter = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        filter.setBorder(
                BorderFactory.createTitledBorder(
                        "Pencarian Bukti Transaksi"
                )
        );

        JButton btnTampilkan =
                new JButton("Tampilkan Bukti");

        filter.add(
                new JLabel("Nomor Transaksi:")
        );

        filter.add(txtNomorTransaksi);
        filter.add(btnTampilkan);
        filter.add(btnPreviewBukti);

        tabelBukti.setRowHeight(25);
        tabelBukti.setAutoCreateRowSorter(true);
        tabelBukti.setFillsViewportHeight(true);

        panel.add(filter, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(tabelBukti),
                BorderLayout.CENTER
        );

        panel.add(
                lblInfoBukti,
                BorderLayout.SOUTH
        );

        btnTampilkan.addActionListener(
                event -> tampilkanBukti()
        );

        txtNomorTransaksi.addActionListener(
                event -> tampilkanBukti()
        );

        btnPreviewBukti.addActionListener(
                event -> bukaPreviewBukti()
        );

        return panel;
    }

    // =====================================================
    // PANEL L2
    // =====================================================

    private JPanel buatPanelRekap() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10)
        );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        15, 15, 15, 15
                )
        );

        JPanel filter = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        filter.setBorder(
                BorderFactory.createTitledBorder(
                        "Filter Periode (YYYY-MM-DD)"
                )
        );

        JButton btnTampilkan =
                new JButton("Tampilkan Rekap");

        filter.add(new JLabel("Dari:"));
        filter.add(txtTanggalAwal);

        filter.add(new JLabel("Sampai:"));
        filter.add(txtTanggalAkhir);

        filter.add(btnTampilkan);
        filter.add(btnSimpanRekap);

        tabelRekap.setRowHeight(25);
        tabelRekap.setAutoCreateRowSorter(true);
        tabelRekap.setFillsViewportHeight(true);

        panel.add(filter, BorderLayout.NORTH);

        panel.add(
                new JScrollPane(tabelRekap),
                BorderLayout.CENTER
        );

        panel.add(
                lblInfoRekap,
                BorderLayout.SOUTH
        );

        btnTampilkan.addActionListener(
                event -> tampilkanRekap()
        );

        btnSimpanRekap.addActionListener(
                event -> simpanRekapPdf()
        );

        return panel;
    }

    // =====================================================
    // L1 - MENCARI TRANSAKSI
    // =====================================================

    private void tampilkanBukti() {

        try {

            String nomor =
                    txtNomorTransaksi.getText().trim();

            BuktiPenjualan hasil =
                    laporanService.cariBuktiPenjualan(
                            nomor
                    );

            buktiAktif = hasil;

            modelBukti.setRowCount(0);

            for (DetailBukti detail : hasil.detail()) {

                String satuan =
                        "TIMBANG".equalsIgnoreCase(
                                detail.jenisProduk()
                        )
                                ? " kg"
                                : " unit";

                modelBukti.addRow(
                        new Object[]{
                                detail.kodeProduk(),
                                detail.namaProduk(),
                                detail.jenisProduk(),
                                detail.jumlah()
                                        .stripTrailingZeros()
                                        .toPlainString()
                                        + satuan,
                                rupiah(detail.harga()),
                                rupiah(detail.subtotal())
                        }
                );
            }

            var h = hasil.header();

            lblInfoBukti.setText(
                    "Nomor: " + h.nomorTransaksi()
                            + " | Tanggal: " + h.tanggal()
                            + " | Pelanggan: " + h.namaPelanggan()
                            + " (" + h.jenisPelanggan() + ")"
                            + " | Petugas: " + h.namaPetugas()
                            + " | Total: " + rupiah(h.total())
            );

            btnPreviewBukti.setEnabled(true);

        } catch (IllegalArgumentException ex) {

            buktiAktif = null;
            modelBukti.setRowCount(0);
            btnPreviewBukti.setEnabled(false);

            lblInfoBukti.setText(
                    "Bukti transaksi belum ditemukan."
            );

            tampilkanPeringatan(ex.getMessage());

        } catch (SQLException ex) {

            tampilkanErrorDatabase(ex);
        }
    }

    // =====================================================
    // L1 - MEMBUKA PREVIEW
    // =====================================================

    private void bukaPreviewBukti() {

        if (buktiAktif == null) {
            tampilkanPeringatan(
                    "Cari transaksi terlebih dahulu."
            );
            return;
        }

        NotaPreviewFrame preview =
                new NotaPreviewFrame(
                        this,
                        buktiAktif
                );

        preview.setVisible(true);
    }

    // =====================================================
    // L2 - MENAMPILKAN REKAP
    // =====================================================

    private void tampilkanRekap() {

        try {

            LocalDate awal = LocalDate.parse(
                    txtTanggalAwal.getText().trim()
            );

            LocalDate akhir = LocalDate.parse(
                    txtTanggalAkhir.getText().trim()
            );

            List<RekapPenjualan> hasil =
                    laporanService.rekapPeriode(
                            awal,
                            akhir
                    );

            rekapAktif = hasil;
            periodeAwalAktif = awal;
            periodeAkhirAktif = akhir;

            modelRekap.setRowCount(0);

            BigDecimal totalSubtotal = BigDecimal.ZERO;
            BigDecimal totalDiskon = BigDecimal.ZERO;
            BigDecimal totalPenjualan = BigDecimal.ZERO;

            int jumlahTransaksi = 0;
            int jumlahDetail = 0;

            for (RekapPenjualan r : hasil) {

                modelRekap.addRow(
                        new Object[]{
                                modelRekap.getRowCount() + 1,
                                r.kodePelanggan(),
                                r.namaPelanggan(),
                                r.jenisPelanggan(),
                                r.jumlahTransaksi(),
                                rupiah(r.subtotal()),
                                rupiah(r.diskon()),
                                rupiah(r.totalPenjualan()),
                                r.jumlahDetail()
                        }
                );

                totalSubtotal = totalSubtotal.add(
                        r.subtotal()
                );

                totalDiskon = totalDiskon.add(
                        r.diskon()
                );

                totalPenjualan = totalPenjualan.add(
                        r.totalPenjualan()
                );

                jumlahTransaksi += r.jumlahTransaksi();
                jumlahDetail += r.jumlahDetail();
            }

            lblInfoRekap.setText(
                    "Pelanggan: " + hasil.size()
                            + " | Transaksi: " + jumlahTransaksi
                            + " | Detail: " + jumlahDetail
                            + " | Subtotal: " + rupiah(totalSubtotal)
                            + " | Diskon: " + rupiah(totalDiskon)
                            + " | Total: " + rupiah(totalPenjualan)
            );

            rekapSudahDitampilkan = true;
            btnSimpanRekap.setEnabled(true);

            if (hasil.isEmpty()) {

                tampilkanInformasi(
                        "Tidak ada transaksi pada periode tersebut."
                );
            }

        } catch (DateTimeParseException ex) {

            tampilkanPeringatan(
                    "Format tanggal tidak valid. "
                            + "Gunakan format YYYY-MM-DD."
            );

        } catch (IllegalArgumentException ex) {

            tampilkanPeringatan(ex.getMessage());

        } catch (SQLException ex) {

            tampilkanErrorDatabase(ex);
        }
    }

    // =====================================================
    // L2 - SIMPAN PDF
    // =====================================================

    private void simpanRekapPdf() {

        if (!rekapSudahDitampilkan) {

            tampilkanPeringatan(
                    "Tampilkan rekap terlebih dahulu."
            );

            return;
        }

        try {

            String namaFile =
                    "Rekap_"
                            + periodeAwalAktif
                            + "_sd_"
                            + periodeAkhirAktif
                            + ".pdf";

            Path lokasi = pilihLokasiPdf(namaFile);

            if (lokasi == null) {
                return;
            }

            pdfService.buatPdfRekap(
                    lokasi,
                    periodeAwalAktif,
                    periodeAkhirAktif,
                    rekapAktif
            );

            suksesMembuatPdf(lokasi);

        } catch (IOException | DocumentException ex) {

            tampilkanErrorPdf(ex);

        } catch (IllegalArgumentException ex) {

            tampilkanPeringatan(ex.getMessage());
        }
    }

    // =====================================================
    // MEMILIH LOKASI PDF
    // =====================================================

    private Path pilihLokasiPdf(String namaFile)
            throws IOException {

        Path folder = Path.of("reports");

        Files.createDirectories(folder);

        JFileChooser chooser =
                new JFileChooser(folder.toFile());

        chooser.setDialogTitle(
                "Simpan Laporan SiKopma"
        );

        chooser.setFileFilter(
                new FileNameExtensionFilter(
                        "PDF Document (*.pdf)",
                        "pdf"
                )
        );

        chooser.setSelectedFile(
                folder.resolve(namaFile).toFile()
        );

        int pilihan = chooser.showSaveDialog(this);

        if (pilihan != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = chooser.getSelectedFile();

        if (!file.getName().toLowerCase(
                Locale.ROOT
        ).endsWith(".pdf")) {

            file = new File(
                    file.getAbsolutePath() + ".pdf"
            );
        }

        if (file.exists()) {

            int konfirmasi =
                    JOptionPane.showConfirmDialog(
                            this,
                            "File sudah ada. Apakah ingin menggantinya?",
                            "Konfirmasi",
                            JOptionPane.YES_NO_OPTION
                    );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return null;
            }
        }

        return file.toPath();
    }

    // =====================================================
    // SUKSES MEMBUAT PDF
    // =====================================================

    private void suksesMembuatPdf(Path lokasi) {

        JOptionPane.showMessageDialog(
                this,
                "PDF berhasil dibuat:\n\n"
                        + lokasi.toAbsolutePath(),
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
        );

        if (Desktop.isDesktopSupported()) {

            try {

                Desktop.getDesktop().open(
                        lokasi.toFile()
                );

            } catch (IOException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "PDF berhasil disimpan, tetapi tidak "
                                + "dapat dibuka otomatis.\n"
                                + ex.getMessage(),
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }

    // =====================================================
    // HELPER FORMAT
    // =====================================================

    private String rupiah(BigDecimal nilai) {

        return RUPIAH.format(
                nilai == null
                        ? BigDecimal.ZERO
                        : nilai
        ).replace('\u00A0', ' ');
    }

    // =====================================================
    // PESAN
    // =====================================================

    private void tampilkanPeringatan(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void tampilkanInformasi(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void tampilkanErrorDatabase(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                "Gagal mengambil data dari database.\n"
                        + ex.getMessage(),
                "Kesalahan Database",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void tampilkanErrorPdf(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                "Gagal membuat PDF.\n"
                        + ex.getMessage(),
                "Kesalahan PDF",
                JOptionPane.ERROR_MESSAGE
        );
    }
}