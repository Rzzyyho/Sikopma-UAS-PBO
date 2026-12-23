
package com.sikopma.service;

import com.sikopma.dao.PenjualanDao;
import com.sikopma.model.DetailPenjualan;
import com.sikopma.model.Penjualan;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PenjualanService {

    private final PenjualanDao penjualanDao;

    public PenjualanService(PenjualanDao penjualanDao) {

        if (penjualanDao == null) {
            throw new IllegalArgumentException(
                "PenjualanDao tidak boleh kosong."
            );
        }

        this.penjualanDao = penjualanDao;
    }

    // Memproses satu transaksi penjualan.
    public Penjualan proses(
            Penjualan penjualan,
            List<DetailPenjualan> inputDetail)
            throws SQLException {

        if (penjualan == null) {
            throw new IllegalArgumentException(
                "Transaksi belum dibuat."
            );
        }

        if (penjualan.getPelanggan() == null) {
            throw new IllegalArgumentException(
                "Pelanggan wajib dipilih."
            );
        }

        if (penjualan.getPetugas() == null) {
            throw new IllegalArgumentException(
                "Petugas belum teridentifikasi."
            );
        }

        if (inputDetail == null || inputDetail.isEmpty()) {
            throw new IllegalArgumentException(
                "Tambahkan minimal satu produk."
            );
        }

        List<DetailPenjualan> detailValid =
                new ArrayList<>();

        for (DetailPenjualan item : inputDetail) {

            if (item == null || item.getProduk() == null) {
                throw new IllegalArgumentException(
                    "Detail produk tidak valid."
                );
            }

            // Membuat salinan detail yang valid.
            detailValid.add(
                new DetailPenjualan(
                    item.getProduk(),
                    item.getJumlah()
                )
            );
        }

        // Membuat nomor transaksi unik.
        String nomorTransaksi = buatNomorTransaksi();

        penjualan.setNoTransaksi(nomorTransaksi);
        penjualan.setTanggal(LocalDateTime.now());

        // Menghubungkan detail dengan header penjualan.
        penjualan.setDetail(detailValid);

        // Menghitung subtotal, diskon, dan total.
        penjualan.hitungTotal();

        // Menyimpan transaksi melalui DAO.
        penjualanDao.simpanTransaksi(penjualan);

        return penjualan;
    }

    private String buatNomorTransaksi() {

        String waktu = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
        );

        String kodeUnik = UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();

        return "TRX-" + waktu + "-" + kodeUnik;
    }
}
