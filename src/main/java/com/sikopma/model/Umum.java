package com.sikopma.model;

import java.math.BigDecimal;

public class Umum extends Pelanggan {

    public Umum() {
        super();
    }

    public Umum(int id, String kode,
                 String nama, String noHp) {

        super(id, kode, nama, noHp);
    }

    @Override
    public BigDecimal hitungDiskon(BigDecimal subtotal) {

        return nilaiDiskon(subtotal, BigDecimal.ZERO);
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }
}