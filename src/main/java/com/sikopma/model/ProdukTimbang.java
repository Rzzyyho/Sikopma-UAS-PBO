package com.sikopma.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProdukTimbang extends Produk {

    public ProdukTimbang() {
        super();
    }

    public ProdukTimbang(int id, String kode, String nama,
                         BigDecimal harga, BigDecimal stok) {

        super(id, kode, nama, harga, stok);
    }

    @Override
    public BigDecimal hitungSubtotal(BigDecimal berat) {

        if (berat == null || berat.signum() <= 0) {
            throw new IllegalArgumentException(
                "Berat harus lebih dari nol."
            );
        }

        if (berat.scale() > 3) {
            throw new IllegalArgumentException(
                "Berat maksimal tiga angka di belakang koma."
            );
        }

        return getHarga()
            .multiply(berat)
            .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getJenis() {
        return "TIMBANG";
    }

    @Override
    public String getSatuan() {
        return "kg";
    }
}