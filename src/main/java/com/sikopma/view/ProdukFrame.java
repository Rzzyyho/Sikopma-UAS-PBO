
package com.sikopma.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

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

import com.sikopma.dao.ProdukDao;
import com.sikopma.model.Produk;
import com.sikopma.model.ProdukSatuan;
import com.sikopma.model.ProdukTimbang;

public class ProdukFrame extends JFrame {

    private final ProdukDao produkDao = new ProdukDao();

    private int selectedId = 0;

    // Komponen input
    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtStok = new JTextField();

    private final JTextField txtCari = new JTextField(18);

    private final JComboBox<String> cmbJenis =
            new JComboBox<>(new String[]{"SATUAN", "TIMBANG"});

    // Model tabel
    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                new String[]{
                    "ID",
                    "Kode",
                    "Nama",
                    "Jenis",
                    "Harga",
                    "Stok"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    // =========================================
    // CONSTRUCTOR
    // =========================================

    public ProdukFrame(JFrame parent) {

        setTitle("SiKopma - Data Produk");
        setSize(950, 650);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);

        initComponent();
        tampilkanProduk("");
    }

    // =========================================
    // MEMBUAT KOMPONEN TAMPILAN
    // =========================================

    private void initComponent() {

        JPanel utama = new JPanel(
            new BorderLayout(10, 10)
        );

        utama.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // PANEL PENCARIAN
        JPanel panelCari = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");

        panelCari.add(new JLabel("Cari produk:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnRefresh);

        btnCari.addActionListener(
            e -> tampilkanProduk(txtCari.getText())
        );

        txtCari.addActionListener(
            e -> tampilkanProduk(txtCari.getText())
        );

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            tampilkanProduk("");
        });

        // PANEL TABEL
        table.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        table.setRowHeight(25);

        table.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                isiFormDariTabel();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);

        // PANEL FORM
        JPanel form = new JPanel(
            new GridLayout(5, 2, 10, 10)
        );

        form.setBorder(
            BorderFactory.createTitledBorder(
                "Form Data Produk"
            )
        );

        form.add(new JLabel("Kode Produk"));
        form.add(txtKode);

        form.add(new JLabel("Nama Produk"));
        form.add(txtNama);

        form.add(new JLabel("Jenis Produk"));
        form.add(cmbJenis);

        form.add(new JLabel("Harga"));
        form.add(txtHarga);

        form.add(new JLabel("Stok"));
        form.add(txtStok);

        // PANEL TOMBOL
        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        btnSimpan.addActionListener(
            e -> simpanProduk()
        );

        btnUbah.addActionListener(
            e -> ubahProduk()
        );

        btnHapus.addActionListener(
            e -> hapusProduk()
        );

        btnBersihkan.addActionListener(
            e -> bersihkanForm()
        );

        JPanel panelBawah = new JPanel(
            new BorderLayout()
        );

        panelBawah.add(form, BorderLayout.CENTER);
        panelBawah.add(tombol, BorderLayout.SOUTH);

        utama.add(panelCari, BorderLayout.NORTH);
        utama.add(scrollPane, BorderLayout.CENTER);
        utama.add(panelBawah, BorderLayout.SOUTH);

        add(utama);
    }

    // =========================================
    // VALIDASI ANGKA
    // =========================================

    private BigDecimal bacaAngka(
            String nilai,
            String namaField,
            int maksimalDesimal) {

        String teks = nilai.trim().replace(",", ".");

        if (teks.isBlank()) {
            throw new IllegalArgumentException(
                namaField + " wajib diisi."
            );
        }

        if (!teks.matches("\\d+(\\.\\d+)?")) {
            throw new IllegalArgumentException(
                namaField + " harus berupa angka yang valid."
            );
        }

        BigDecimal angka = new BigDecimal(teks);

        if (angka.stripTrailingZeros().scale() > maksimalDesimal) {
            throw new IllegalArgumentException(
                namaField + " maksimal memiliki "
                + maksimalDesimal + " angka desimal."
            );
        }

        return angka;
    }

    // =========================================
    // VALIDASI BATAS DECIMAL DATABASE
    // =========================================

    private void validasiBatasDecimal(
            BigDecimal nilai,
            int totalDigit,
            int digitDesimal,
            String namaField) {

        int digitSebelumKoma = Math.max(
            0,
            nilai.precision() - nilai.scale()
        );

        if (digitSebelumKoma > totalDigit - digitDesimal) {
            throw new IllegalArgumentException(
                namaField + " melebihi kapasitas database."
            );
        }
    }

    // =========================================
    // MEMBUAT OBJEK BERDASARKAN JENIS PRODUK
    // =========================================

    private Produk buatObjekProduk(int id) {

        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();

        String jenis = (String) cmbJenis.getSelectedItem();

        if (kode.isBlank() || nama.isBlank()) {
            throw new IllegalArgumentException(
                "Kode dan nama produk wajib diisi."
            );
        }

        if (kode.length() > 20) {
            throw new IllegalArgumentException(
                "Kode produk maksimal 20 karakter."
            );
        }

        if (nama.length() > 100) {
            throw new IllegalArgumentException(
                "Nama produk maksimal 100 karakter."
            );
        }

        BigDecimal harga = bacaAngka(
            txtHarga.getText(),
            "Harga",
            2
        );

        BigDecimal stok = bacaAngka(
            txtStok.getText(),
            "Stok",
            3
        );

        if (harga.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Harga harus lebih dari nol."
            );
        }

        if (stok.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "Stok tidak boleh negatif."
            );
        }

        // SATUAN harus bilangan bulat
        if ("SATUAN".equals(jenis)
                && stok.stripTrailingZeros().scale() > 0) {

            throw new IllegalArgumentException(
                "Stok produk satuan harus berupa bilangan bulat."
            );
        }

        // Memeriksa batas DECIMAL(15,2) dan DECIMAL(12,3)
        validasiBatasDecimal(
            harga, 15, 2, "Harga"
        );

        validasiBatasDecimal(
            stok, 12, 3, "Stok"
        );

        // Membuat objek sesuai jenis produk
        if ("SATUAN".equals(jenis)) {

            return new ProdukSatuan(
                id,
                kode,
                nama,
                harga,
                stok
            );
        }

        return new ProdukTimbang(
            id,
            kode,
            nama,
            harga,
            stok
        );
    }

    // =========================================
    // INSERT: MENYIMPAN PRODUK
    // =========================================

    private void simpanProduk() {

        try {

            Produk data = buatObjekProduk(0);

            produkDao.simpan(data);

            JOptionPane.showMessageDialog(
                this,
                "Data produk berhasil disimpan."
            );

            bersihkanForm();
            tampilkanProduk("");

        } catch (IllegalArgumentException e) {

            tampilkanPesan(
                e.getMessage(),
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // =========================================
    // UPDATE: MENGUBAH PRODUK
    // =========================================

    private void ubahProduk() {

        if (selectedId == 0) {

            tampilkanPesan(
                "Pilih produk yang ingin diubah.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        try {

            Produk data = buatObjekProduk(selectedId);

            produkDao.ubah(data);

            JOptionPane.showMessageDialog(
                this,
                "Data produk berhasil diperbarui."
            );

            bersihkanForm();
            tampilkanProduk("");

        } catch (IllegalArgumentException e) {

            tampilkanPesan(
                e.getMessage(),
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // =========================================
    // DELETE: MENGHAPUS PRODUK
    // =========================================

    private void hapusProduk() {

        if (selectedId == 0) {

            tampilkanPesan(
                "Pilih produk yang ingin dihapus.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus produk yang dipilih?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            produkDao.hapus(selectedId);

            JOptionPane.showMessageDialog(
                this,
                "Data produk berhasil dihapus."
            );

            bersihkanForm();
            tampilkanProduk("");

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // =========================================
    // SELECT DAN PENCARIAN PRODUK
    // =========================================

    private void tampilkanProduk(String keyword) {

        try {

            List<Produk> daftar;

            if (keyword == null || keyword.isBlank()) {
                daftar = produkDao.cariSemua();
            } else {
                daftar = produkDao.cari(keyword);
            }

            tableModel.setRowCount(0);

            for (Produk data : daftar) {

                tableModel.addRow(
                    new Object[]{
                        data.getId(),
                        data.getKode(),
                        data.getNama(),
                        data.getJenis(),
                        data.getHarga(),
                        data.getStok()
                    }
                );
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // =========================================
    // MENGAMBIL DATA DARI TABEL KE FORM
    // =========================================

    private void isiFormDariTabel() {

        int baris = table.getSelectedRow();

        if (baris < 0) {
            return;
        }

        selectedId = Integer.parseInt(
            tableModel.getValueAt(baris, 0).toString()
        );

        txtKode.setText(
            tableModel.getValueAt(baris, 1).toString()
        );

        txtNama.setText(
            tableModel.getValueAt(baris, 2).toString()
        );

        cmbJenis.setSelectedItem(
            tableModel.getValueAt(baris, 3).toString()
        );

        txtHarga.setText(
            tableModel.getValueAt(baris, 4).toString()
        );

        txtStok.setText(
            tableModel.getValueAt(baris, 5).toString()
        );
    }

    // =========================================
    // BERSIHKAN FORM
    // =========================================

    private void bersihkanForm() {

        selectedId = 0;

        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");

        cmbJenis.setSelectedIndex(0);

        table.clearSelection();

        txtKode.requestFocus();
    }

    // =========================================
    // MENAMPILKAN PESAN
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
    // PENANGANAN ERROR DATABASE
    // =========================================

    private void tampilkanError(SQLException e) {

        String pesan;

        if (e.getErrorCode() == 1062) {

            pesan = "Kode produk sudah digunakan. "
                    + "Silakan gunakan kode produk lain.";

        } else if (e.getErrorCode() == 1451) {

            pesan = "Produk tidak dapat dihapus karena "
                    + "masih digunakan dalam transaksi.";

        } else {

            pesan = "Operasi database gagal:\n"
                    + e.getMessage();
        }

        tampilkanPesan(
            pesan,
            "Kesalahan Database",
            JOptionPane.ERROR_MESSAGE
        );
    }
}
