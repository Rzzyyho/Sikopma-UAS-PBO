
package com.sikopma.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.sikopma.model.Petugas;

public class MainFrame extends JFrame {

    private final Petugas petugas;

    public MainFrame(Petugas petugas) {

        this.petugas = petugas;

        setTitle("SiKopma - Menu Utama");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        initComponent();
    }

    private void initComponent() {

        // ==================================
        // PANEL HEADER
        // ==================================

        JPanel header = new JPanel(new BorderLayout());

        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel judul = new JLabel(
            "Sistem Informasi Kasir Koperasi"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        JLabel namaPetugas = new JLabel(
            "Login sebagai: " + petugas.getNama()
        );

        header.add(judul, BorderLayout.NORTH);
        header.add(namaPetugas, BorderLayout.SOUTH);


        // ==================================
        // PANEL MENU UTAMA
        // ==================================

        // Diubah menjadi 4 baris karena ada menu laporan.
        JPanel menu = new JPanel(
            new GridLayout(4, 1, 10, 12)
        );

        menu.setBorder(
            BorderFactory.createEmptyBorder(25, 100, 25, 100)
        );

        JButton btnPelanggan =
                new JButton("Data Pelanggan");

        JButton btnProduk =
                new JButton("Data Produk");

        JButton btnPenjualan =
                new JButton("Transaksi Penjualan");

        JButton btnLaporan =
                new JButton("Laporan Penjualan");


        // ==================================
        // STATUS FITUR
        // ==================================

        btnPelanggan.setEnabled(true);
        btnProduk.setEnabled(true);
        btnPenjualan.setEnabled(true);
        btnLaporan.setEnabled(true);


        // ==================================
        // MEMASUKKAN TOMBOL KE MENU
        // ==================================

        menu.add(btnPelanggan);
        menu.add(btnProduk);
        menu.add(btnPenjualan);
        menu.add(btnLaporan);


        // ==================================
        // PANEL FOOTER
        // ==================================

        JPanel footer = new JPanel();

        JButton btnLogout = new JButton("Logout");

        footer.add(btnLogout);


        // ==================================
        // ACTION LISTENER
        // ==================================

        // Membuka halaman Data Pelanggan.
        btnPelanggan.addActionListener(e -> {
            new PelangganFrame(this).setVisible(true);
        });


        // Membuka halaman Data Produk.
        btnProduk.addActionListener(e -> {
            new ProdukFrame(this).setVisible(true);
        });


        // Membuka halaman Transaksi Penjualan.
        btnPenjualan.addActionListener(e -> {
            new PenjualanFrame(petugas).setVisible(true);
        });


        // Membuka halaman Laporan Penjualan.
        btnLaporan.addActionListener(e -> {
            new LaporanFrame().setVisible(true);
        });


        // ==================================
        // LOGOUT
        // ==================================

        btnLogout.addActionListener(e -> {

            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi == JOptionPane.YES_OPTION) {

                dispose();

                new LoginFrame().setVisible(true);
            }
        });


        // ==================================
        // MENAMPILKAN PANEL KE FRAME
        // ==================================

        add(header, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }
}
