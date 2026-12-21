
package com.sikopma.view;

import com.sikopma.model.Petugas;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final Petugas petugas;

    public MainFrame(Petugas petugas) {

        this.petugas = petugas;

        setTitle("SiKopma - Menu Utama");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponent();
    }

    private void initComponent() {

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

        JPanel menu = new JPanel(
            new GridLayout(3, 1, 10, 12)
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

        // Fitur dikembangkan pada Hari 3 dan Hari 4.
        btnProduk.setEnabled(false);
        btnPenjualan.setEnabled(false);

        menu.add(btnPelanggan);
        menu.add(btnProduk);
        menu.add(btnPenjualan);

        JPanel footer = new JPanel();

        JButton btnLogout = new JButton("Logout");

        footer.add(btnLogout);

        btnPelanggan.addActionListener(e -> {
            new PelangganFrame(this).setVisible(true);
        });

        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        add(header, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }
}
