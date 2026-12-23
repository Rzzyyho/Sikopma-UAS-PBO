package com.sikopma.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.sikopma.dao.LaporanDao;
import com.sikopma.dao.LaporanDao.BuktiPenjualan;
import com.sikopma.dao.LaporanDao.RekapPenjualan;

public class LaporanService {

    private final LaporanDao laporanDao;

    public LaporanService(LaporanDao laporanDao) {

        if (laporanDao == null) {
            throw new IllegalArgumentException(
                    "LaporanDao tidak boleh kosong."
            );
        }

        this.laporanDao = laporanDao;
    }

    // =====================================================
    // L1 - CARI BUKTI TRANSAKSI
    // =====================================================

    public BuktiPenjualan cariBuktiPenjualan(
            String nomorTransaksi
    ) throws SQLException {

        if (nomorTransaksi == null
                || nomorTransaksi.isBlank()) {

            throw new IllegalArgumentException(
                    "Nomor transaksi wajib diisi."
            );
        }

        Optional<BuktiPenjualan> hasil =
                laporanDao.cariBuktiPenjualan(
                        nomorTransaksi.trim()
                );

        return hasil.orElseThrow(
                () -> new IllegalArgumentException(
                        "Nomor transaksi tidak ditemukan."
                )
        );
    }

    // =====================================================
    // L2 - REKAP PERIODE
    // =====================================================

    public List<RekapPenjualan> rekapPeriode(
            LocalDate tanggalAwal,
            LocalDate tanggalAkhir
    ) throws SQLException {

        if (tanggalAwal == null || tanggalAkhir == null) {
            throw new IllegalArgumentException(
                    "Tanggal awal dan akhir wajib diisi."
            );
        }

        if (tanggalAkhir.isBefore(tanggalAwal)) {
            throw new IllegalArgumentException(
                    "Tanggal akhir tidak boleh sebelum tanggal awal."
            );
        }

        return laporanDao.rekapPeriode(
                tanggalAwal,
                tanggalAkhir
        );
    }
}