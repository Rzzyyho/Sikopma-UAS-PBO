package com.sikopma.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DetailPenjualan {

    private Produk produk;
    private BigDecimal jumlah;
    private BigDecimal subtotal;

    public DetailPenjualan() {
    }

    public DetailPenjualan(Produk produk, BigDecimal jumlah) {
        setProduk(produk);
        setJumlah(jumlah);
        hitungSubtotal();
    }

    public void hitungSubtotal() {
        this.subtotal = produk.hitungSubtotal(jumlah);
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        if (produk == null) {
            throw new IllegalArgumentException(
                "Produk wajib dipilih."
            );
        }

        this.produk = produk;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public void setJumlah(BigDecimal jumlah) {
        if (jumlah == null || jumlah.signum() <= 0) {
            throw new IllegalArgumentException(
                "Jumlah harus lebih dari nol."
            );
        }

        this.jumlah = jumlah.setScale(
            Math.min(Math.max(jumlah.scale(), 0), 3),
            RoundingMode.HALF_UP
        );
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}