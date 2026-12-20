package com.sikopma.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Penjualan {

    private long id;
    private String noTransaksi;
    private LocalDateTime tanggal = LocalDateTime.now();

    private Pelanggan pelanggan;
    private Petugas petugas;

    private final List<DetailPenjualan> detail =
        new ArrayList<>();

    private BigDecimal subtotal = BigDecimal.ZERO;
    private BigDecimal diskon = BigDecimal.ZERO;
    private BigDecimal total = BigDecimal.ZERO;

    public Penjualan() {
    }

    public Penjualan(String noTransaksi,
                     Pelanggan pelanggan,
                     Petugas petugas) {

        setNoTransaksi(noTransaksi);
        setPelanggan(pelanggan);
        setPetugas(petugas);
    }

    // Method overloading pertama
    public void tambahDetail(DetailPenjualan item) {

        if (item == null) {
            throw new IllegalArgumentException(
                "Detail tidak boleh kosong."
            );
        }

        detail.add(item);
        hitungTotal();
    }

    // Method overloading kedua
    public void tambahDetail(Produk produk, BigDecimal jumlah) {

        tambahDetail(new DetailPenjualan(produk, jumlah));
    }

    public void setDetail(List<DetailPenjualan> items) {
        detail.clear();

        if (items != null) {
            detail.addAll(items);
        }

        hitungTotal();
    }

    // Menghitung subtotal, diskon, dan total
    public void hitungTotal() {

        subtotal = detail.stream()
            .map(DetailPenjualan::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .setScale(2, RoundingMode.HALF_UP);

        diskon = pelanggan == null
            ? BigDecimal.ZERO
            : pelanggan.hitungDiskon(subtotal);

        total = subtotal.subtract(diskon)
            .setScale(2, RoundingMode.HALF_UP);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException(
                "ID transaksi tidak valid."
            );
        }
        this.id = id;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String noTransaksi) {
        if (noTransaksi == null || noTransaksi.isBlank()) {
            throw new IllegalArgumentException(
                "Nomor transaksi wajib diisi."
            );
        }
        this.noTransaksi = noTransaksi.trim();
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException(
                "Tanggal wajib diisi."
            );
        }
        this.tanggal = tanggal;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan pelanggan) {
        if (pelanggan == null) {
            throw new IllegalArgumentException(
                "Pelanggan wajib dipilih."
            );
        }

        this.pelanggan = pelanggan;
        hitungTotal();
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException(
                "Petugas wajib dipilih."
            );
        }

        this.petugas = petugas;
    }

    public List<DetailPenjualan> getDetail() {
        return Collections.unmodifiableList(detail);
    }

    public BigDecimal getSubtotal() {
        hitungTotal();
        return subtotal;
    }

    public BigDecimal getDiskon() {
        hitungTotal();
        return diskon;
    }

    public BigDecimal getTotal() {
        hitungTotal();
        return total;
    }
}