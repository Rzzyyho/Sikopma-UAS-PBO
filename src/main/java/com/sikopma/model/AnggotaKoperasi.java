package com.sikopma.model;

import java.math.BigDecimal;

public class AnggotaKoperasi extends Pelanggan {

    private static final BigDecimal PERSEN_DISKON =
        new BigDecimal("5");

    public AnggotaKoperasi() {
        super();
    }

    public AnggotaKoperasi(int id, String kode,
                           String nama, String noHp) {

        super(id, kode, nama, noHp);
    }

    @Override
    public BigDecimal hitungDiskon(BigDecimal subtotal) {

        return nilaiDiskon(subtotal, PERSEN_DISKON);
    }

    @Override
    public String getJenis() {
        return "ANGGOTA";
    }
}