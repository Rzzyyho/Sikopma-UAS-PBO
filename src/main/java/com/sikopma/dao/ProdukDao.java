package com.sikopma.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.sikopma.model.Produk;
import com.sikopma.model.ProdukSatuan;
import com.sikopma.model.ProdukTimbang;
import com.sikopma.util.Koneksi;

public class ProdukDao implements Dao<Produk> {

    // INSERT: Menambahkan produk baru
    @Override
    public void simpan(Produk data) throws SQLException {

        String sql = """
            INSERT INTO produk
            (kode_produk, nama, jenis, harga, stok)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, data.getKode());
            ps.setString(2, data.getNama());
            ps.setString(3, data.getJenis());

            // Harga dan stok menggunakan BigDecimal
            ps.setBigDecimal(4, data.getHarga());
            ps.setBigDecimal(5, data.getStok());

            ps.executeUpdate();
        }
    }

    // UPDATE: Memperbarui data produk
    @Override
    public void ubah(Produk data) throws SQLException {

        String sql = """
            UPDATE produk
            SET kode_produk = ?,
                nama = ?,
                jenis = ?,
                harga = ?,
                stok = ?
            WHERE id_produk = ?
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, data.getKode());
            ps.setString(2, data.getNama());
            ps.setString(3, data.getJenis());
            ps.setBigDecimal(4, data.getHarga());
            ps.setBigDecimal(5, data.getStok());
            ps.setInt(6, data.getId());

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                    "Produk tidak ditemukan."
                );
            }
        }
    }

    // DELETE: Menghapus produk berdasarkan ID
    @Override
    public void hapus(int id) throws SQLException {

        String sql = """
            DELETE FROM produk
            WHERE id_produk = ?
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                    "Produk tidak ditemukan."
                );
            }
        }
    }

    // SELECT: Mengambil seluruh produk
    @Override
    public List<Produk> cariSemua() throws SQLException {

        String sql = """
            SELECT id_produk, kode_produk,
                   nama, jenis, harga, stok
            FROM produk
            ORDER BY id_produk DESC
            """;

        List<Produk> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(mappingProduk(rs));
            }
        }

        return daftar;
    }

    // SEARCH: Mencari berdasarkan kode atau nama produk
    public List<Produk> cari(String keyword)
            throws SQLException {

        String sql = """
            SELECT id_produk, kode_produk,
                   nama, jenis, harga, stok
            FROM produk
            WHERE kode_produk LIKE ?
               OR nama LIKE ?
            ORDER BY id_produk DESC
            """;

        List<Produk> daftar = new ArrayList<>();

        String pola = "%" +
                (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pola);
            ps.setString(2, pola);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    daftar.add(mappingProduk(rs));
                }
            }
        }

        return daftar;
    }

    // Mapping: Mengubah data database menjadi objek Java
    private Produk mappingProduk(ResultSet rs)
            throws SQLException {

        int id = rs.getInt("id_produk");
        String kode = rs.getString("kode_produk");
        String nama = rs.getString("nama");
        String jenis = rs.getString("jenis");

        BigDecimal harga = rs.getBigDecimal("harga");
        BigDecimal stok = rs.getBigDecimal("stok");

        if (harga == null || stok == null) {
            throw new SQLException(
                "Harga atau stok produk tidak boleh kosong."
            );
        }

        return switch (jenis) {

            case "SATUAN" -> new ProdukSatuan(
                id,
                kode,
                nama,
                harga,
                stok
            );

            case "TIMBANG" -> new ProdukTimbang(
                id,
                kode,
                nama,
                harga,
                stok
            );

            default -> throw new SQLException(
                "Jenis produk tidak dikenal: " + jenis
            );
        };
    }
}