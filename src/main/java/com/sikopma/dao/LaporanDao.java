package com.sikopma.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.sikopma.util.Koneksi;

public class LaporanDao {

    // =====================================================
    // L1 - BUKTI TRANSAKSI
    // =====================================================

    public Optional<BuktiPenjualan> cariBuktiPenjualan(
            String nomorTransaksi
    ) throws SQLException {

        String sqlHeader = """
                SELECT
                    pj.id_penjualan,
                    pj.no_transaksi,
                    pj.tanggal,
                    pl.kode_pelanggan,
                    pl.nama AS nama_pelanggan,
                    pl.jenis AS jenis_pelanggan,
                    pt.username,
                    pt.nama AS nama_petugas,
                    pj.subtotal,
                    pj.diskon,
                    pj.total
                FROM penjualan pj
                INNER JOIN pelanggan pl
                    ON pj.id_pelanggan = pl.id_pelanggan
                INNER JOIN petugas pt
                    ON pj.id_petugas = pt.id_petugas
                WHERE pj.no_transaksi = ?
                """;

        String sqlDetail = """
                SELECT
                    pr.kode_produk,
                    pr.nama AS nama_produk,
                    pr.jenis AS jenis_produk,
                    dp.jumlah,
                    dp.harga_saat_transaksi,
                    dp.subtotal
                FROM detail_penjualan dp
                INNER JOIN produk pr
                    ON dp.id_produk = pr.id_produk
                WHERE dp.id_penjualan = ?
                ORDER BY dp.id_detail ASC
                """;

        try (Connection connection = Koneksi.getConnection()) {

            HeaderBukti header;

            // Mengambil header terlebih dahulu.
            try (PreparedStatement ps =
                         connection.prepareStatement(sqlHeader)) {

                ps.setString(1, nomorTransaksi);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        return Optional.empty();
                    }

                    Timestamp waktu = rs.getTimestamp("tanggal");

                    LocalDateTime tanggal = waktu == null
                            ? null
                            : waktu.toLocalDateTime();

                    header = new HeaderBukti(
                            rs.getLong("id_penjualan"),
                            rs.getString("no_transaksi"),
                            tanggal,
                            rs.getString("kode_pelanggan"),
                            rs.getString("nama_pelanggan"),
                            rs.getString("jenis_pelanggan"),
                            rs.getString("username"),
                            rs.getString("nama_petugas"),
                            aman(rs.getBigDecimal("subtotal")),
                            aman(rs.getBigDecimal("diskon")),
                            aman(rs.getBigDecimal("total"))
                    );
                }
            }

            // Mengambil detail berdasarkan ID penjualan.
            List<DetailBukti> daftarDetail = new ArrayList<>();

            try (PreparedStatement ps =
                         connection.prepareStatement(sqlDetail)) {

                ps.setLong(1, header.idPenjualan());

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        daftarDetail.add(
                                new DetailBukti(
                                        rs.getString("kode_produk"),
                                        rs.getString("nama_produk"),
                                        rs.getString("jenis_produk"),
                                        aman(rs.getBigDecimal("jumlah")),
                                        aman(rs.getBigDecimal(
                                                "harga_saat_transaksi")),
                                        aman(rs.getBigDecimal("subtotal"))
                                )
                        );
                    }
                }
            }

            return Optional.of(
                    new BuktiPenjualan(header, daftarDetail)
            );
        }
    }

    // =====================================================
    // L2 - REKAP PENJUALAN PER PERIODE
    // =====================================================

    public List<RekapPenjualan> rekapPeriode(
            LocalDate tanggalAwal,
            LocalDate tanggalAkhir
    ) throws SQLException {

        String sql = """
                SELECT
                    pl.id_pelanggan,
                    pl.kode_pelanggan,
                    pl.nama AS nama_pelanggan,
                    pl.jenis AS jenis_pelanggan,

                    COUNT(pj.id_penjualan) AS jumlah_transaksi,

                    SUM(pj.subtotal) AS total_subtotal,
                    SUM(pj.diskon) AS total_diskon,
                    SUM(pj.total) AS total_penjualan,

                    SUM(dp.jumlah_detail) AS jumlah_detail

                FROM pelanggan pl

                INNER JOIN penjualan pj
                    ON pl.id_pelanggan = pj.id_pelanggan

                INNER JOIN (
                    SELECT
                        id_penjualan,
                        COUNT(*) AS jumlah_detail
                    FROM detail_penjualan
                    GROUP BY id_penjualan
                ) dp
                    ON pj.id_penjualan = dp.id_penjualan

                WHERE pj.tanggal >= ?
                  AND pj.tanggal < ?

                GROUP BY
                    pl.id_pelanggan,
                    pl.kode_pelanggan,
                    pl.nama,
                    pl.jenis

                ORDER BY
                    total_penjualan DESC,
                    pl.nama ASC
                """;

        List<RekapPenjualan> hasil = new ArrayList<>();

        Timestamp batasAwal = Timestamp.valueOf(
                tanggalAwal.atStartOfDay()
        );

        Timestamp batasAkhir = Timestamp.valueOf(
                tanggalAkhir.plusDays(1).atStartOfDay()
        );

        try (Connection connection = Koneksi.getConnection();
             PreparedStatement ps =
                     connection.prepareStatement(sql)) {

            ps.setTimestamp(1, batasAwal);
            ps.setTimestamp(2, batasAkhir);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    hasil.add(
                            new RekapPenjualan(
                                    rs.getInt("id_pelanggan"),
                                    rs.getString("kode_pelanggan"),
                                    rs.getString("nama_pelanggan"),
                                    rs.getString("jenis_pelanggan"),
                                    rs.getInt("jumlah_transaksi"),
                                    aman(rs.getBigDecimal("total_subtotal")),
                                    aman(rs.getBigDecimal("total_diskon")),
                                    aman(rs.getBigDecimal("total_penjualan")),
                                    rs.getInt("jumlah_detail")
                            )
                    );
                }
            }
        }

        return hasil;
    }

    // =====================================================
    // HELPER
    // =====================================================

    private BigDecimal aman(BigDecimal nilai) {
        return nilai == null ? BigDecimal.ZERO : nilai;
    }

    // =====================================================
    // DTO L1
    // =====================================================

    public record HeaderBukti(
            long idPenjualan,
            String nomorTransaksi,
            LocalDateTime tanggal,
            String kodePelanggan,
            String namaPelanggan,
            String jenisPelanggan,
            String usernamePetugas,
            String namaPetugas,
            BigDecimal subtotal,
            BigDecimal diskon,
            BigDecimal total
    ) { }

    public record DetailBukti(
            String kodeProduk,
            String namaProduk,
            String jenisProduk,
            BigDecimal jumlah,
            BigDecimal harga,
            BigDecimal subtotal
    ) { }

    public record BuktiPenjualan(
            HeaderBukti header,
            List<DetailBukti> detail
    ) {
        public BuktiPenjualan {
            detail = List.copyOf(detail);
        }
    }

    // =====================================================
    // DTO L2
    // =====================================================

    public record RekapPenjualan(
            int idPelanggan,
            String kodePelanggan,
            String namaPelanggan,
            String jenisPelanggan,
            int jumlahTransaksi,
            BigDecimal subtotal,
            BigDecimal diskon,
            BigDecimal totalPenjualan,
            int jumlahDetail
    ) { }
}