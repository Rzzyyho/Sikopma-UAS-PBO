package com.sikopma.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Koneksi {

    private static final String FILE_CONFIG = "config/db.properties";

    public static Connection getConnection() throws SQLException {

        Properties properties = new Properties();

        Path lokasiFile = Path.of(FILE_CONFIG);

        // Memeriksa keberadaan file konfigurasi
        if (!Files.exists(lokasiFile)) {
            throw new SQLException(
                "File config/db.properties tidak ditemukan!"
            );
        }

        // Membaca konfigurasi database
        try (var reader = Files.newBufferedReader(
                lokasiFile, StandardCharsets.UTF_8)) {

            properties.load(reader);

        } catch (IOException e) {

            throw new SQLException(
                "Gagal membaca konfigurasi database!", e
            );
        }

        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password", "");

        if (url == null || username == null) {
            throw new SQLException(
                "Konfigurasi URL atau username database belum tersedia!"
            );
        }

        // Membuat koneksi ke database
        return DriverManager.getConnection(
            url,
            username,
            password
        );
    }
}