
package com.sikopma.dao;

import com.sikopma.model.DetailPenjualan;
import com.sikopma.model.Penjualan;
import com.sikopma.model.Produk;
import com.sikopma.model.ProdukSatuan;
import com.sikopma.model.ProdukTimbang;
import com.sikopma.util.Koneksi;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

public class PenjualanDao {

    // Menyimpan header, detail, dan mengurangi stok
    // dalam satu transaksi database.
    public void simpanTransaksi(Penjualan penjualan)
            throws SQLException {

        if (penjualan == null) {
            throw new IllegalArgumentException(
                "Data penjualan belum tersedia."
            );
        }

        if (penjualan.getPelanggan() == null
                || penjualan.getPetugas() == null) {

            throw new IllegalArgumentException(
                "Pelanggan dan petugas wajib dipilih."
            );
        }

        if (penjualan.getDetail() == null
                || penjualan.getDetail().isEmpty()) {

            throw new IllegalArgumentException(
                "Transaksi harus memiliki minimal satu produk."
            );
        }

        String sqlHeader = """
            INSERT INTO penjualan
            (no_transaksi, tanggal, id_pelanggan,
             id_petugas, subtotal, diskon, total)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        String sqlDetail = """
            INSERT INTO detail_penjualan
            (id_penjualan, id_produk, jumlah,
             harga_saat_transaksi, subtotal)
            VALUES (?, ?, ?, ?, ?)
            """;

        String sqlKurangiStok = """
            UPDATE produk
            SET stok = stok - ?
            WHERE id_produk = ?
              AND stok >= ?
            """;

        try (Connection conn = Koneksi.getConnection()) {

            // Memulai transaksi JDBC.
            conn.setAutoCommit(false);

            try {

                /*
                 * LANGKAH 1:
                 * Mengunci baris produk yang digunakan.
                 *
                 * ID diurutkan agar urutan penguncian
                 * konsisten dan mengurangi risiko deadlock.
                 */

                TreeSet<Integer> daftarIdProduk =
                        new TreeSet<>();

                for (DetailPenjualan item : penjualan.getDetail()) {

                    if (item == null
                            || item.getProduk() == null
                            || item.getJumlah() == null
                            || item.getJumlah().signum() <= 0) {

                        throw new IllegalArgumentException(
                            "Detail produk tidak valid."
                        );
                    }

                    daftarIdProduk.add(
                        item.getProduk().getId()
                    );
                }

                Map<Integer, Produk> produkTerkunci =
                        new HashMap<>();

                for (Integer idProduk : daftarIdProduk) {

                    Produk produk = ambilProdukTerkunci(
                        conn,
                        idProduk
                    );

                    if (produk == null) {
                        throw new SQLException(
                            "Produk dengan ID " + idProduk
                            + " tidak ditemukan."
                        );
                    }

                    produkTerkunci.put(idProduk, produk);
                }

                /*
                 * LANGKAH 2:
                 * Memvalidasi stok dan membuat ulang
                 * DetailPenjualan memakai harga terbaru
                 * dari database.
                 */

                List<DetailPenjualan> detailAktual =
                        new ArrayList<>();

                for (DetailPenjualan input : penjualan.getDetail()) {

                    int idProduk = input.getProduk().getId();

                    Produk produk = produkTerkunci.get(idProduk);

                    if (produk.getStok().compareTo(
                            input.getJumlah()) < 0) {

                        throw new SQLException(
                            "Stok " + produk.getNama()
                            + " tidak mencukupi. Stok tersedia: "
                            + produk.getStok().stripTrailingZeros()
                                .toPlainString()
                        );
                    }

                    detailAktual.add(
                        new DetailPenjualan(
                            produk,
                            input.getJumlah()
                        )
                    );
                }

                /*
                 * Mengganti detail dengan data aktual.
                 * Total dan diskon dihitung kembali.
                 */

                penjualan.setDetail(detailAktual);
                penjualan.hitungTotal();

                /*
                 * LANGKAH 3:
                 * Menyimpan HEADER penjualan.
                 */

                long idPenjualan;

                try (PreparedStatement ps =
                        conn.prepareStatement(
                            sqlHeader,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    ps.setString(
                        1,
                        penjualan.getNoTransaksi()
                    );

                    ps.setTimestamp(
                        2,
                        Timestamp.valueOf(
                            penjualan.getTanggal()
                        )
                    );

                    ps.setInt(
                        3,
                        penjualan.getPelanggan().getId()
                    );

                    ps.setInt(
                        4,
                        penjualan.getPetugas().getId()
                    );

                    ps.setBigDecimal(
                        5,
                        penjualan.getSubtotal()
                    );

                    ps.setBigDecimal(
                        6,
                        penjualan.getDiskon()
                    );

                    ps.setBigDecimal(
                        7,
                        penjualan.getTotal()
                    );

                    ps.executeUpdate();

                    try (ResultSet keys =
                            ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                "ID penjualan tidak berhasil dibuat."
                            );
                        }

                        idPenjualan = keys.getLong(1);
                    }
                }

                /*
                 * LANGKAH 4:
                 * Mengurangi stok dan menyimpan DETAIL.
                 */

                try (PreparedStatement psStok =
                        conn.prepareStatement(sqlKurangiStok);

                     PreparedStatement psDetail =
                        conn.prepareStatement(sqlDetail)) {

                    for (DetailPenjualan item : detailAktual) {

                        int idProduk =
                                item.getProduk().getId();

                        BigDecimal jumlah =
                                item.getJumlah();

                        // Mengurangi stok produk.
                        psStok.setBigDecimal(1, jumlah);
                        psStok.setInt(2, idProduk);
                        psStok.setBigDecimal(3, jumlah);

                        int stokBerubah =
                                psStok.executeUpdate();

                        if (stokBerubah == 0) {
                            throw new SQLException(
                                "Stok produk "
                                + item.getProduk().getNama()
                                + " tidak mencukupi."
                            );
                        }

                        // Menyimpan rincian penjualan.
                        psDetail.setLong(1, idPenjualan);
                        psDetail.setInt(2, idProduk);
                        psDetail.setBigDecimal(3, jumlah);

                        // Harga disimpan sebagai snapshot.
                        psDetail.setBigDecimal(
                            4,
                            item.getProduk().getHarga()
                        );

                        psDetail.setBigDecimal(
                            5,
                            item.getSubtotal()
                        );

                        psDetail.executeUpdate();
                    }
                }

                /*
                 * LANGKAH 5:
                 * Mengesahkan semua perubahan.
                 */

                conn.commit();

                penjualan.setId(idPenjualan);

            } catch (SQLException e) {

                // Jika terjadi error SQL, batalkan semua.
                rollback(conn, e);
                throw e;

            } catch (RuntimeException e) {

                // Jika terjadi error program, batalkan semua.
                rollback(conn, e);
                throw e;
            }
        }
    }

    // Mengambil produk sekaligus mengunci barisnya.
    private Produk ambilProdukTerkunci(
            Connection conn,
            int idProduk) throws SQLException {

        String sql = """
            SELECT id_produk, kode_produk, nama,
                   jenis, harga, stok
            FROM produk
            WHERE id_produk = ?
            FOR UPDATE
            """;

        try (PreparedStatement ps =
                conn.prepareStatement(sql)) {

            ps.setInt(1, idProduk);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                int id = rs.getInt("id_produk");
                String kode = rs.getString("kode_produk");
                String nama = rs.getString("nama");
                String jenis = rs.getString("jenis");

                BigDecimal harga =
                        rs.getBigDecimal("harga");

                BigDecimal stok =
                        rs.getBigDecimal("stok");

                if (harga == null || stok == null) {
                    throw new SQLException(
                        "Harga atau stok produk tidak valid."
                    );
                }

                return switch (jenis) {

                    case "SATUAN" -> new ProdukSatuan(
                        id, kode, nama, harga, stok
                    );

                    case "TIMBANG" -> new ProdukTimbang(
                        id, kode, nama, harga, stok
                    );

                    default -> throw new SQLException(
                        "Jenis produk tidak dikenal: " + jenis
                    );
                };
            }
        }
    }

    // Membatalkan seluruh operasi transaksi.
    private void rollback(
            Connection conn,
            Throwable penyebab) {

        try {
            conn.rollback();

        } catch (SQLException rollbackError) {

            penyebab.addSuppressed(rollbackError);
        }
    }
}
