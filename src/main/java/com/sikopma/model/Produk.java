package com.sikopma.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Produk {

    private int id;
    private String kode;
    private String nama;
    private BigDecimal harga = BigDecimal.ZERO;
    private BigDecimal stok = BigDecimal.ZERO;

    public Produk() {
    }

    public Produk(int id, String kode, String nama,
                  BigDecimal harga, BigDecimal stok) {

        setId(id);
        setKode(kode);
        setNama(nama);
        setHarga(harga);
        setStok(stok);
    }

    public abstract BigDecimal hitungSubtotal(BigDecimal jumlah);

    public abstract String getJenis();

    public abstract String getSatuan();

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException(
                "ID produk tidak valid."
            );
        }
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException(
                "Kode produk wajib diisi."
            );
        }
        this.kode = kode.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException(
                "Nama produk wajib diisi."
            );
        }
        this.nama = nama.trim();
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        if (harga == null || harga.signum() < 0) {
            throw new IllegalArgumentException(
                "Harga tidak boleh negatif."
            );
        }

        this.harga = harga.setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getStok() {
        return stok;
    }

    public void setStok(BigDecimal stok) {
        if (stok == null || stok.signum() < 0) {
            throw new IllegalArgumentException(
                "Stok tidak boleh negatif."
            );
        }

        this.stok = stok.setScale(3, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}