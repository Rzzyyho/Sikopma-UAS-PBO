package com.sikopma.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class ProdukSatuan extends Produk {

    public ProdukSatuan() {
        super();
    }

    public ProdukSatuan(int id, String kode, String nama,
                        BigDecimal harga, BigDecimal stok) {

        super(id, kode, nama, harga, stok);
    }

    @Override
    public BigDecimal hitungSubtotal(BigDecimal jumlah) {

        if (jumlah == null || jumlah.signum() <= 0
            || jumlah.stripTrailingZeros().scale() > 0) {

            throw new IllegalArgumentException(
                "Jumlah produk satuan harus bilangan bulat positif."
            );
        }

        return getHarga()
            .multiply(jumlah)
            .setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getJenis() {
        return "SATUAN";
    }

    @Override
    public String getSatuan() {
        return "unit";
    }
}