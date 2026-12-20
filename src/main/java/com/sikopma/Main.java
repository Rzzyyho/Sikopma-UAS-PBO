package com.sikopma;

import com.sikopma.model.*;
import java.math.BigDecimal;

public class Main {

    public static void main(String[] args) {

        Petugas petugas = new Petugas(
            1,
            "admin",
            "Administrator Koperasi"
        );

        Pelanggan anggota = new AnggotaKoperasi(
            2,
            "PLG002",
            "Siti Aisyah",
            "081234567802"
        );

        Produk buku = new ProdukSatuan(
            1,
            "PRD001",
            "Buku Tulis",
            new BigDecimal("5000"),
            new BigDecimal("20")
        );

        Produk beras = new ProdukTimbang(
            2,
            "PRD004",
            "Beras Medium",
            new BigDecimal("15000"),
            new BigDecimal("30")
        );

        // Demonstrasi polymorphism pelanggan
        BigDecimal subtotal =
            new BigDecimal("100000");

        System.out.println(
            "=== POLYMORPHISM PELANGGAN ==="
        );

        Pelanggan umum = new Umum(
            1, "PLG001",
            "Andi Pratama",
            "081234567801"
        );

        System.out.println(
            umum.getNama() + " | " +
            umum.getJenis() + " | diskon Rp" +
            umum.hitungDiskon(subtotal)
        );

        System.out.println(
            anggota.getNama() + " | " +
            anggota.getJenis() + " | diskon Rp" +
            anggota.hitungDiskon(subtotal)
        );

        // Demonstrasi polymorphism produk
        System.out.println(
            "\n=== POLYMORPHISM PRODUK ==="
        );

        System.out.println(
            buku.getNama() +
            " | 2 unit | subtotal Rp" +
            buku.hitungSubtotal(new BigDecimal("2"))
        );

        System.out.println(
            beras.getNama() +
            " | 1.5 kg | subtotal Rp" +
            beras.hitungSubtotal(new BigDecimal("1.5"))
        );

        // Demonstrasi method overloading
        System.out.println(
            "\n=== TRANSAKSI PENJUALAN ==="
        );

        Penjualan transaksi = new Penjualan(
            "TRX-DEMO-001",
            anggota,
            petugas
        );

        transaksi.tambahDetail(
            buku,
            new BigDecimal("2")
        );

        transaksi.tambahDetail(
            new DetailPenjualan(
                beras,
                new BigDecimal("1.5")
            )
        );

        System.out.println(
            "No transaksi : " +
            transaksi.getNoTransaksi()
        );

        System.out.println(
            "Pelanggan : " +
            transaksi.getPelanggan().getNama()
        );

        System.out.println(
            "Petugas : " +
            transaksi.getPetugas().getNama()
        );

        System.out.println(
            "Subtotal : Rp" +
            transaksi.getSubtotal()
        );

        System.out.println(
            "Diskon : Rp" +
            transaksi.getDiskon()
        );

        System.out.println(
            "Total : Rp" +
            transaksi.getTotal()
        );
    }
}