
package com.sikopma.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.sikopma.model.Petugas;
import com.sikopma.util.Koneksi;

public class PetugasDao {

    public record Kredensial(
            Petugas petugas,
            String passwordHash) {
    }

    public Optional<Kredensial> cariKredensial(
            String username) throws SQLException {

        String sql = """
            SELECT id_petugas, username, password_hash, nama
            FROM petugas
            WHERE username = ?
            """;

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    return Optional.empty();
                }

                Petugas petugas = new Petugas(
                    rs.getInt("id_petugas"),
                    rs.getString("username"),
                    rs.getString("nama")
                );

                return Optional.of(
                    new Kredensial(
                        petugas,
                        rs.getString("password_hash")
                    )
                );
            }
        }
    }
}
