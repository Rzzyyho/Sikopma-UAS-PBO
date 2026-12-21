
package com.sikopma.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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

import com.sikopma.dao.PelangganDao;
import com.sikopma.model.AnggotaKoperasi;
import com.sikopma.model.Pelanggan;
import com.sikopma.model.Umum;

public class PelangganFrame extends JFrame {

    private final PelangganDao pelangganDao =
            new PelangganDao();

    private int selectedId = 0;

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();

    private final JTextField txtCari =
            new JTextField(18);

    private final JComboBox<String> cmbJenis =
            new JComboBox<>(
                new String[]{"UMUM", "ANGGOTA"}
            );

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                new String[]{
                    "ID", "Kode", "Nama", "No. HP", "Jenis"
                }, 0
            ) {
                @Override
                public boolean isCellEditable(
                        int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    public PelangganFrame(JFrame parent) {

        setTitle("SiKopma - Data Pelanggan");
        setSize(850, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(parent);

        initComponent();
        tampilkanPelanggan("");
    }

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

        panelCari.add(new JLabel("Cari pelanggan:"));
        panelCari.add(txtCari);
        panelCari.add(btnCari);
        panelCari.add(btnRefresh);

        btnCari.addActionListener(
            e -> tampilkanPelanggan(txtCari.getText())
        );

        txtCari.addActionListener(
            e -> tampilkanPelanggan(txtCari.getText())
        );

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            tampilkanPelanggan("");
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

        JScrollPane scrollPane =
                new JScrollPane(table);

        // PANEL FORM
        JPanel form = new JPanel(
            new GridLayout(4, 2, 10, 10)
        );

        form.setBorder(
            BorderFactory.createTitledBorder(
                "Form Data Pelanggan"
            )
        );

        form.add(new JLabel("Kode Pelanggan"));
        form.add(txtKode);

        form.add(new JLabel("Nama Pelanggan"));
        form.add(txtNama);

        form.add(new JLabel("Nomor HP"));
        form.add(txtNoHp);

        form.add(new JLabel("Jenis Pelanggan"));
        form.add(cmbJenis);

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
            e -> simpanPelanggan()
        );

        btnUbah.addActionListener(
            e -> ubahPelanggan()
        );

        btnHapus.addActionListener(
            e -> hapusPelanggan()
        );

        btnBersihkan.addActionListener(
            e -> bersihkanForm()
        );

        JPanel panelBawah =
            new JPanel(new BorderLayout());

        panelBawah.add(form, BorderLayout.CENTER);
        panelBawah.add(tombol, BorderLayout.SOUTH);

        utama.add(panelCari, BorderLayout.NORTH);
        utama.add(scrollPane, BorderLayout.CENTER);
        utama.add(panelBawah, BorderLayout.SOUTH);

        add(utama);
    }

    // Membuat object sesuai jenis pelanggan
    private Pelanggan buatObjekPelanggan(int id) {

        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String noHp = txtNoHp.getText().trim();

        String jenis = (String) cmbJenis.getSelectedItem();

        if (kode.isBlank() || nama.isBlank()) {
            throw new IllegalArgumentException(
                "Kode dan nama pelanggan wajib diisi."
            );
        }

        if ("ANGGOTA".equals(jenis)) {
            return new AnggotaKoperasi(
                id, kode, nama, noHp
            );
        }

        return new Umum(id, kode, nama, noHp);
    }

    // INSERT
    private void simpanPelanggan() {

        try {

            Pelanggan data = buatObjekPelanggan(0);

            pelangganDao.simpan(data);

            JOptionPane.showMessageDialog(
                this,
                "Data pelanggan berhasil disimpan."
            );

            bersihkanForm();
            tampilkanPelanggan("");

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

    // UPDATE
    private void ubahPelanggan() {

        if (selectedId == 0) {
            tampilkanPesan(
                "Pilih pelanggan yang ingin diubah.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {

            Pelanggan data =
                    buatObjekPelanggan(selectedId);

            pelangganDao.ubah(data);

            JOptionPane.showMessageDialog(
                this,
                "Data pelanggan berhasil diperbarui."
            );

            bersihkanForm();
            tampilkanPelanggan("");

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

    // DELETE
    private void hapusPelanggan() {

        if (selectedId == 0) {
            tampilkanPesan(
                "Pilih pelanggan yang ingin dihapus.",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data pelanggan?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            pelangganDao.hapus(selectedId);

            JOptionPane.showMessageDialog(
                this,
                "Data pelanggan berhasil dihapus."
            );

            bersihkanForm();
            tampilkanPelanggan("");

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // SELECT DAN PENCARIAN
    private void tampilkanPelanggan(String keyword) {

        try {

            List<Pelanggan> daftar;

            if (keyword == null || keyword.isBlank()) {
                daftar = pelangganDao.cariSemua();
            } else {
                daftar = pelangganDao.cari(keyword);
            }

            tableModel.setRowCount(0);

            for (Pelanggan data : daftar) {

                tableModel.addRow(
                    new Object[]{
                        data.getId(),
                        data.getKode(),
                        data.getNama(),
                        data.getNoHp(),
                        data.getJenis()
                    }
                );
            }

        } catch (SQLException e) {

            tampilkanError(e);
        }
    }

    // Mengambil data yang dipilih dari JTable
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

        Object noHp =
            tableModel.getValueAt(baris, 3);

        txtNoHp.setText(
            noHp == null ? "" : noHp.toString()
        );

        cmbJenis.setSelectedItem(
            tableModel.getValueAt(baris, 4).toString()
        );
    }

    // Mengosongkan form
    private void bersihkanForm() {

        selectedId = 0;

        txtKode.setText("");
        txtNama.setText("");
        txtNoHp.setText("");

        cmbJenis.setSelectedIndex(0);

        table.clearSelection();
        txtKode.requestFocus();
    }

    private void tampilkanPesan(
            String pesan,
            String judul,
            int jenis) {

        JOptionPane.showMessageDialog(
            this, pesan, judul, jenis
        );
    }

    private void tampilkanError(SQLException e) {

    String pesan;

    // Error karena pelanggan masih digunakan transaksi
    if (e.getErrorCode() == 1451) {

        pesan = "Pelanggan tidak dapat dihapus karena " +
                "masih memiliki riwayat transaksi.";

    }
    // Error karena kode pelanggan duplikat
    else if (e.getErrorCode() == 1062) {

        pesan = "Kode pelanggan sudah digunakan. " +
                "Silakan gunakan kode pelanggan lain.";

    }
    // Error lainnya
    else {

        pesan = "Operasi database gagal:\n" +
                e.getMessage();
    }

    tampilkanPesan(
        pesan,
        "Kesalahan Database",
        JOptionPane.ERROR_MESSAGE
    );
}
}
