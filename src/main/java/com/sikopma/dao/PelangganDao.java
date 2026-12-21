
package com.sikopma.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.sikopma.model.AnggotaKoperasi;
import com.sikopma.model.Pelanggan;
import com.sikopma.model.Umum;
import com.sikopma.util.Koneksi;

public class PelangganDao implements Dao<Pelanggan> {

    @Override
    public void simpan(Pelanggan data) throws SQLException {

        String sql = """
            INSERT INTO pelanggan
            (kode_pelanggan, nama, no_hp, jenis)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, data.getKode());
            ps.setString(2, data.getNama());
            ps.setString(3, data.getNoHp());
            ps.setString(4, data.getJenis());

            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan data) throws SQLException {

        String sql = """
            UPDATE pelanggan
            SET kode_pelanggan = ?,
                nama = ?,
                no_hp = ?,
                jenis = ?
            WHERE id_pelanggan = ?
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, data.getKode());
            ps.setString(2, data.getNama());
            ps.setString(3, data.getNoHp());
            ps.setString(4, data.getJenis());
            ps.setInt(5, data.getId());

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                    "Pelanggan tidak ditemukan."
                );
            }
        }
    }

    @Override
    public void hapus(int id) throws SQLException {

        String sql = """
            DELETE FROM pelanggan
            WHERE id_pelanggan = ?
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new SQLException(
                    "Pelanggan tidak ditemukan."
                );
            }
        }
    }

    @Override
    public List<Pelanggan> cariSemua() throws SQLException {

        String sql = """
            SELECT id_pelanggan, kode_pelanggan,
                   nama, no_hp, jenis
            FROM pelanggan
            ORDER BY id_pelanggan DESC
            """;

        List<Pelanggan> daftar = new ArrayList<>();

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(mappingPelanggan(rs));
            }
        }

        return daftar;
    }

    public List<Pelanggan> cari(String keyword)
            throws SQLException {

        String sql = """
            SELECT id_pelanggan, kode_pelanggan,
                   nama, no_hp, jenis
            FROM pelanggan
            WHERE kode_pelanggan LIKE ?
               OR nama LIKE ?
               OR no_hp LIKE ?
            ORDER BY id_pelanggan DESC
            """;

        List<Pelanggan> daftar = new ArrayList<>();

        String pola = "%" +
                (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftar.add(mappingPelanggan(rs));
                }
            }
        }

        return daftar;
    }

    private Pelanggan mappingPelanggan(ResultSet rs)
            throws SQLException {

        int id = rs.getInt("id_pelanggan");
        String kode = rs.getString("kode_pelanggan");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        String jenis = rs.getString("jenis");

        return switch (jenis) {
            case "UMUM" ->
                new Umum(id, kode, nama, noHp);

            case "ANGGOTA" ->
                new AnggotaKoperasi(id, kode, nama, noHp);

            default ->
                throw new SQLException(
                    "Jenis pelanggan tidak dikenal: " + jenis
                );
        };
    }
}
