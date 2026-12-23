
package com.sikopma.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.sikopma.dao.PelangganDao;
import com.sikopma.dao.PenjualanDao;
import com.sikopma.dao.ProdukDao;
import com.sikopma.model.DetailPenjualan;
import com.sikopma.model.Pelanggan;
import com.sikopma.model.Penjualan;
import com.sikopma.model.Petugas;
import com.sikopma.model.Produk;
import com.sikopma.service.PenjualanService;

public class PenjualanFrame extends JFrame {

    // =========================================
    // OBJECT DAO DAN SERVICE
    // =========================================

    private final PelangganDao pelangganDao =
            new PelangganDao();

    private final ProdukDao produkDao =
            new ProdukDao();

    private final PenjualanDao penjualanDao =
            new PenjualanDao();

    private final PenjualanService penjualanService =
            new PenjualanService(penjualanDao);

    // Petugas yang sedang login
    private final Petugas petugas;

    // =========================================
    // KOMPONEN FORM
    // =========================================

    private final JComboBox<Pelanggan> cmbPelanggan =
            new JComboBox<>();

    private final JComboBox<Produk> cmbProduk =
            new JComboBox<>();

    private final JTextField txtJumlah =
            new JTextField("1", 10);

    // =========================================
    // KERANJANG TRANSAKSI
    // =========================================

    private final List<DetailPenjualan> keranjang =
            new ArrayList<>();

    // =========================================
    // TABEL DETAIL PENJUALAN
    // =========================================

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                new Object[]{
                    "Kode Produk",
                    "Nama Produk",
                    "Jumlah",
                    "Satuan",
                    "Harga",
                    "Subtotal"
                }, 0
            ) {

                @Override
                public boolean isCellEditable(
                        int row, int column) {

                    return false;
                }
            };

    private final JTable table =
            new JTable(tableModel);

    // =========================================
    // LABEL RINGKASAN
    // =========================================

    private final JLabel lblSubtotal =
            new JLabel("Subtotal: Rp0");

    private final JLabel lblDiskon =
            new JLabel("Diskon: Rp0");

    private final JLabel lblTotal =
            new JLabel("Total: Rp0");


    // =========================================
    // CONSTRUCTOR
    // =========================================

    public PenjualanFrame(Petugas petugas) {

        if (petugas == null) {
            throw new IllegalArgumentException(
                "Petugas belum login."
            );
        }

        this.petugas = petugas;

        setTitle("SiKopma - Transaksi Penjualan");
        setSize(1050, 650);

        setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
        );

        setLocationRelativeTo(null);

        initComponent();
        muatData();
        hitungRingkasan();
    }


    // =========================================
    // MEMBUAT KOMPONEN TAMPILAN
    // =========================================

    private void initComponent() {

        JPanel utama = new JPanel(
            new BorderLayout(10, 10)
        );

        utama.setBorder(
            BorderFactory.createEmptyBorder(
                15, 15, 15, 15
            )
        );


        // =====================================
        // PANEL HEADER
        // =====================================

        JPanel header = new JPanel(
            new BorderLayout()
        );

        JLabel judul = new JLabel(
            "TRANSAKSI PENJUALAN SIKOPMA"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 20)
        );

        JLabel infoPetugas = new JLabel(
            "Petugas: " + petugas.getNama()
        );

        header.add(judul, BorderLayout.NORTH);
        header.add(infoPetugas, BorderLayout.SOUTH);


        // =====================================
        // PANEL PEMILIHAN PELANGGAN DAN PRODUK
        // =====================================

        JPanel panelPilih = new JPanel(
            new GridLayout(3, 2, 10, 10)
        );

        panelPilih.setBorder(
            BorderFactory.createTitledBorder(
                "Informasi Penjualan"
            )
        );

        panelPilih.add(
            new JLabel("Pelanggan")
        );

        panelPilih.add(cmbPelanggan);

        panelPilih.add(
            new JLabel("Pilih Produk")
        );

        panelPilih.add(cmbProduk);

        panelPilih.add(
            new JLabel("Jumlah / Berat (kg)")
        );

        panelPilih.add(txtJumlah);


        // Tombol tambah produk
        JButton btnTambah = new JButton(
            "Tambah Produk"
        );

        JButton btnRefresh = new JButton(
            "Muat Ulang Data"
        );


        // Panel tombol tambah
        JPanel panelTambah = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        panelTambah.add(btnTambah);
        panelTambah.add(btnRefresh);


        // =====================================
        // PANEL ATAS
        // =====================================

        JPanel panelAtas = new JPanel(
            new BorderLayout(10, 10)
        );

        panelAtas.add(
            header,
            BorderLayout.NORTH
        );

        panelAtas.add(
            panelPilih,
            BorderLayout.CENTER
        );

        panelAtas.add(
            panelTambah,
            BorderLayout.SOUTH
        );


        // =====================================
        // PANEL TABEL
        // =====================================

        table.setRowHeight(28);

        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane =
                new JScrollPane(table);

        scrollPane.setBorder(
            BorderFactory.createTitledBorder(
                "Daftar Produk yang Dibeli"
            )
        );


        // =====================================
        // PANEL RINGKASAN TRANSAKSI
        // =====================================

        JPanel ringkasan = new JPanel(
            new GridLayout(3, 1, 5, 5)
        );

        ringkasan.setBorder(
            BorderFactory.createTitledBorder(
                "Ringkasan Pembayaran"
            )
        );

        lblSubtotal.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        lblDiskon.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        lblTotal.setFont(
            new Font("Arial", Font.BOLD, 18)
        );

        ringkasan.add(lblSubtotal);
        ringkasan.add(lblDiskon);
        ringkasan.add(lblTotal);


        // =====================================
        // PANEL TOMBOL
        // =====================================

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        JButton btnHapusItem =
                new JButton("Hapus Item");

        JButton btnBersihkan =
                new JButton("Bersihkan Keranjang");

        JButton btnSimpan =
                new JButton("Simpan Transaksi");

        tombol.add(btnHapusItem);
        tombol.add(btnBersihkan);
        tombol.add(btnSimpan);


        // =====================================
        // PANEL BAWAH
        // =====================================

        JPanel bawah = new JPanel(
            new BorderLayout(10, 10)
        );

        bawah.add(
            ringkasan,
            BorderLayout.CENTER
        );

        bawah.add(
            tombol,
            BorderLayout.SOUTH
        );


        // =====================================
        // ACTION LISTENER
        // =====================================

        btnTambah.addActionListener(
            e -> tambahItem()
        );

        btnRefresh.addActionListener(
            e -> muatData()
        );

        btnHapusItem.addActionListener(
            e -> hapusItem()
        );

        btnBersihkan.addActionListener(
            e -> bersihkanKeranjang()
        );

        btnSimpan.addActionListener(
            e -> simpanTransaksi()
        );

        cmbPelanggan.addActionListener(
            e -> hitungRingkasan()
        );

        cmbProduk.addActionListener(
            e -> txtJumlah.requestFocus()
        );


        // =====================================
        // MENAMPILKAN PANEL
        // =====================================

        utama.add(
            panelAtas,
            BorderLayout.NORTH
        );

        utama.add(
            scrollPane,
            BorderLayout.CENTER
        );

        utama.add(
            bawah,
            BorderLayout.SOUTH
        );

        add(utama);
    }


    // =========================================
    // MEMUAT DATA PELANGGAN DAN PRODUK
    // =========================================

    private void muatData() {

        try {

            // Memuat pelanggan
            cmbPelanggan.removeAllItems();

            List<Pelanggan> daftarPelanggan =
                    pelangganDao.cariSemua();

            for (Pelanggan pelanggan : daftarPelanggan) {

                cmbPelanggan.addItem(pelanggan);
            }


            // Memuat produk
            cmbProduk.removeAllItems();

            List<Produk> daftarProduk =
                    produkDao.cariSemua();

            for (Produk produk : daftarProduk) {

                cmbProduk.addItem(produk);
            }

            if (daftarPelanggan.isEmpty()) {

                tampilkanPesan(
                    "Belum ada data pelanggan.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } else if (daftarProduk.isEmpty()) {

                tampilkanPesan(
                    "Belum ada data produk.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

            hitungRingkasan();

        } catch (Exception e) {

            tampilkanError(
                "Gagal memuat data pelanggan atau produk.\n"
                + e.getMessage()
            );
        }
    }


    // =========================================
    // MEMBACA JUMLAH ATAU BERAT
    // =========================================

    private BigDecimal bacaJumlah() {

        String input = txtJumlah.getText()
                .trim()
                .replace(",", ".");

        if (input.isBlank()) {

            throw new IllegalArgumentException(
                "Jumlah atau berat wajib diisi."
            );
        }

        BigDecimal jumlah;

        try {

            jumlah = new BigDecimal(input);

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                "Jumlah atau berat harus berupa angka."
            );
        }

        // Menghilangkan angka nol di belakang koma
        // agar input 2,500 dapat dinormalisasi menjadi 2,5.
        jumlah = jumlah.stripTrailingZeros();

        if (jumlah.signum() <= 0) {

            throw new IllegalArgumentException(
                "Jumlah harus lebih dari nol."
            );
        }

        if (jumlah.scale() > 3) {

            throw new IllegalArgumentException(
                "Jumlah maksimal tiga angka desimal."
            );
        }

        return jumlah;
    }


    // =========================================
    // MENAMBAHKAN PRODUK KE KERANJANG
    // =========================================

    private void tambahItem() {

        try {

            Produk produk =
                    (Produk) cmbProduk.getSelectedItem();

            if (produk == null) {

                throw new IllegalArgumentException(
                    "Pilih produk terlebih dahulu."
                );
            }

            BigDecimal jumlah = bacaJumlah();


            // Cari apakah produk sudah ada di keranjang.
            int index = -1;

            for (int i = 0; i < keranjang.size(); i++) {

                if (keranjang.get(i)
                        .getProduk().getId()
                        == produk.getId()) {

                    index = i;
                    break;
                }
            }


            BigDecimal jumlahTotal = jumlah;

            if (index >= 0) {

                jumlahTotal = jumlahTotal.add(
                    keranjang.get(index).getJumlah()
                );
            }


            // Memeriksa stok keseluruhan produk.
            if (produk.getStok().compareTo(jumlahTotal) < 0) {

                throw new IllegalArgumentException(
                    "Stok " + produk.getNama()
                    + " tidak mencukupi.\n"
                    + "Stok tersedia: "
                    + produk.getStok()
                        .stripTrailingZeros()
                        .toPlainString()
                    + "\nJumlah yang diminta: "
                    + jumlahTotal
                        .stripTrailingZeros()
                        .toPlainString()
                );
            }


            // Membuat detail berdasarkan polymorphism.
            DetailPenjualan detailBaru =
                    new DetailPenjualan(
                        produk,
                        jumlahTotal
                    );


            // Menambahkan atau memperbarui keranjang.
            if (index >= 0) {

                keranjang.set(index, detailBaru);

            } else {

                keranjang.add(detailBaru);
            }


            tampilkanKeranjang();
            hitungRingkasan();

            txtJumlah.setText("1");

            cmbProduk.requestFocus();

        } catch (IllegalArgumentException e) {

            tampilkanPesan(
                e.getMessage(),
                "Validasi Produk",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }


    // =========================================
    // MENAMPILKAN KERANJANG KE TABEL
    // =========================================

    private void tampilkanKeranjang() {

        tableModel.setRowCount(0);

        for (DetailPenjualan item : keranjang) {

            Produk produk = item.getProduk();

            tableModel.addRow(
                new Object[]{

                    produk.getKode(),

                    produk.getNama(),

                    item.getJumlah()
                        .stripTrailingZeros()
                        .toPlainString(),

                    produk.getSatuan(),

                    formatRupiah(
                        produk.getHarga()
                    ),

                    formatRupiah(
                        item.getSubtotal()
                    )
                }
            );
        }
    }


    // =========================================
    // MENGHAPUS ITEM DARI KERANJANG
    // =========================================

    private void hapusItem() {

        int baris = table.getSelectedRow();

        if (baris < 0) {

            tampilkanPesan(
                "Pilih item yang ingin dihapus.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        keranjang.remove(baris);

        tampilkanKeranjang();
        hitungRingkasan();
    }


    // =========================================
    // MENGHITUNG TOTAL TRANSAKSI
    // =========================================

    private void hitungRingkasan() {

        BigDecimal subtotal = BigDecimal.ZERO;

        for (DetailPenjualan item : keranjang) {

            subtotal = subtotal.add(
                item.getSubtotal()
            );
        }


        // Diskon menggunakan polymorphism.
        Pelanggan pelanggan =
                (Pelanggan) cmbPelanggan.getSelectedItem();

        BigDecimal diskon = BigDecimal.ZERO;

        if (pelanggan != null) {

            diskon = pelanggan.hitungDiskon(subtotal);
        }


        BigDecimal total = subtotal.subtract(diskon);


        lblSubtotal.setText(
            "Subtotal: " + formatRupiah(subtotal)
        );

        lblDiskon.setText(
            "Diskon: " + formatRupiah(diskon)
        );

        lblTotal.setText(
            "TOTAL PEMBAYARAN: " + formatRupiah(total)
        );
    }


    // =========================================
    // MENYIMPAN TRANSAKSI PENJUALAN
    // =========================================

    private void simpanTransaksi() {

        try {

            Pelanggan pelanggan =
                    (Pelanggan) cmbPelanggan.getSelectedItem();

            if (pelanggan == null) {

                throw new IllegalArgumentException(
                    "Pilih pelanggan terlebih dahulu."
                );
            }

            if (keranjang.isEmpty()) {

                throw new IllegalArgumentException(
                    "Tambahkan minimal satu produk."
                );
            }


            // Konfirmasi transaksi.
            int konfirmasi =
                    JOptionPane.showConfirmDialog(
                        this,
                        "Apakah transaksi ini akan disimpan?",
                        "Konfirmasi Penjualan",
                        JOptionPane.YES_NO_OPTION
                    );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }


            // Membuat object header penjualan.
            Penjualan penjualan = new Penjualan(
                "DRAFT",
                pelanggan,
                petugas
            );


            // Service memproses nomor transaksi,
            // detail, perhitungan, dan penyimpanan.
            Penjualan hasil =
                    penjualanService.proses(
                        penjualan,
                        new ArrayList<>(keranjang)
                    );


            // Menampilkan hasil transaksi.
            String pesan =
                    "TRANSAKSI BERHASIL DISIMPAN!\n\n"
                    + "Nomor Transaksi: "
                    + hasil.getNoTransaksi() + "\n"
                    + "Tanggal: "
                    + hasil.getTanggal() + "\n"
                    + "Pelanggan: "
                    + hasil.getPelanggan().getNama() + "\n"
                    + "Jenis: "
                    + hasil.getPelanggan().getJenis() + "\n"
                    + "Petugas: "
                    + hasil.getPetugas().getNama() + "\n\n"
                    + "Subtotal: "
                    + formatRupiah(hasil.getSubtotal()) + "\n"
                    + "Diskon: "
                    + formatRupiah(hasil.getDiskon()) + "\n"
                    + "Total: "
                    + formatRupiah(hasil.getTotal());


            JOptionPane.showMessageDialog(
                this,
                pesan,
                "Penjualan Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );


            // Keranjang dibersihkan hanya setelah
            // transaksi berhasil disimpan.
            bersihkanKeranjang();

            // Muat stok terbaru dari database.
            muatData();

        } catch (Exception e) {

            tampilkanError(
                "Transaksi gagal disimpan.\n\n"
                + e.getMessage()
            );
        }
    }


    // =========================================
    // MEMBERSIHKAN KERANJANG
    // =========================================

    private void bersihkanKeranjang() {

        int konfirmasi =
                JOptionPane.showConfirmDialog(
                    this,
                    "Bersihkan seluruh produk dalam keranjang?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
                );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        keranjang.clear();

        tableModel.setRowCount(0);

        txtJumlah.setText("1");

        hitungRingkasan();
    }


    // =========================================
    // FORMAT RUPIAH
    // =========================================

    private String formatRupiah(BigDecimal nilai) {

        NumberFormat format =
                NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
                );

        format.setMaximumFractionDigits(2);
        format.setMinimumFractionDigits(2);

        return format.format(nilai);
    }


    // =========================================
    // MENAMPILKAN PESAN INFORMASI
    // =========================================

    private void tampilkanPesan(
            String pesan,
            String judul,
            int jenis) {

        JOptionPane.showMessageDialog(
            this,
            pesan,
            judul,
            jenis
        );
    }


    // =========================================
    // MENANGANI KESALAHAN
    // =========================================

    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Kesalahan Transaksi",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
