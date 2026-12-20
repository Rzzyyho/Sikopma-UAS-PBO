package com.sikopma.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Pelanggan {

    private int id;
    private String kode;
    private String nama;
    private String noHp;

    // Constructor kosong
    public Pelanggan() {
    }

    // Constructor berparameter
    public Pelanggan(int id, String kode,
                     String nama, String noHp) {

        setId(id);
        setKode(kode);
        setNama(nama);
        setNoHp(noHp);
    }

    // Method abstract
    public abstract BigDecimal hitungDiskon(BigDecimal subtotal);

    public abstract String getJenis();

    // Getter dan setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException(
                "ID pelanggan tidak boleh negatif."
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
                "Kode pelanggan wajib diisi."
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
                "Nama pelanggan wajib diisi."
            );
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp == null ? "" : noHp.trim();
    }

    // Method untuk menghitung nilai diskon
    protected BigDecimal nilaiDiskon(
        BigDecimal subtotal,
        BigDecimal persen
    ) {
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException(
                "Subtotal tidak valid."
            );
        }

        return subtotal.multiply(persen)
            .divide(new BigDecimal("100"),
                    2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return nama + " (" + kode + ") - " + getJenis();
    }
}