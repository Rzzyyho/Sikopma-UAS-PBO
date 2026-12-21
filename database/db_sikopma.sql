
-- =====================================================
-- DATABASE SIKOPMA
-- Sistem Informasi Kasir Koperasi Mahasiswa
-- NIM: 202553084
-- Database: MySQL 8 / MariaDB
-- =====================================================

CREATE DATABASE IF NOT EXISTS db_sikopma
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE db_sikopma;


-- =====================================================
-- 1. TABEL PETUGAS
-- Menyimpan akun pengguna aplikasi
-- =====================================================

CREATE TABLE IF NOT EXISTS petugas (
    id_petugas INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama VARCHAR(100) NOT NULL
) ENGINE=InnoDB;


-- =====================================================
-- 2. TABEL PELANGGAN
-- Menyimpan pelanggan umum dan anggota koperasi
-- =====================================================

CREATE TABLE IF NOT EXISTS pelanggan (
    id_pelanggan INT AUTO_INCREMENT PRIMARY KEY,
    kode_pelanggan VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    no_hp VARCHAR(20),
    jenis ENUM('UMUM', 'ANGGOTA') NOT NULL,

    CONSTRAINT chk_jenis_pelanggan
    CHECK (jenis IN ('UMUM', 'ANGGOTA'))
) ENGINE=InnoDB;


-- =====================================================
-- 3. TABEL PRODUK
-- Menyimpan produk satuan dan produk timbang
-- =====================================================

CREATE TABLE IF NOT EXISTS produk (
    id_produk INT AUTO_INCREMENT PRIMARY KEY,
    kode_produk VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,

    jenis ENUM('SATUAN', 'TIMBANG') NOT NULL,

    harga DECIMAL(15,2) NOT NULL DEFAULT 0,
    stok DECIMAL(12,3) NOT NULL DEFAULT 0,

    CONSTRAINT chk_jenis_produk
    CHECK (jenis IN ('SATUAN', 'TIMBANG')),

    CONSTRAINT chk_harga_produk
    CHECK (harga >= 0),

    CONSTRAINT chk_stok_produk
    CHECK (stok >= 0)
) ENGINE=InnoDB;


-- =====================================================
-- 4. TABEL PENJUALAN
-- Menyimpan informasi utama transaksi
-- =====================================================

CREATE TABLE IF NOT EXISTS penjualan (
    id_penjualan BIGINT AUTO_INCREMENT PRIMARY KEY,

    no_transaksi VARCHAR(30) NOT NULL UNIQUE,

    tanggal DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    id_pelanggan INT NOT NULL,
    id_petugas INT NOT NULL,

    subtotal DECIMAL(15,2) NOT NULL DEFAULT 0,
    diskon DECIMAL(15,2) NOT NULL DEFAULT 0,
    total DECIMAL(15,2) NOT NULL DEFAULT 0,

    CONSTRAINT fk_penjualan_pelanggan
    FOREIGN KEY (id_pelanggan)
    REFERENCES pelanggan(id_pelanggan)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT fk_penjualan_petugas
    FOREIGN KEY (id_petugas)
    REFERENCES petugas(id_petugas)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT chk_penjualan_nilai
    CHECK (
        subtotal >= 0
        AND diskon >= 0
        AND total >= 0
        AND diskon <= subtotal
    ),

    INDEX idx_penjualan_tanggal (tanggal)
) ENGINE=InnoDB;


-- =====================================================
-- 5. TABEL DETAIL PENJUALAN
-- Menyimpan rincian produk dalam transaksi
-- =====================================================

CREATE TABLE IF NOT EXISTS detail_penjualan (
    id_detail BIGINT AUTO_INCREMENT PRIMARY KEY,

    id_penjualan BIGINT NOT NULL,
    id_produk INT NOT NULL,

    jumlah DECIMAL(12,3) NOT NULL,
    harga_saat_transaksi DECIMAL(15,2) NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,

    CONSTRAINT fk_detail_penjualan
    FOREIGN KEY (id_penjualan)
    REFERENCES penjualan(id_penjualan)
    ON UPDATE CASCADE
    ON DELETE CASCADE,

    CONSTRAINT fk_detail_produk
    FOREIGN KEY (id_produk)
    REFERENCES produk(id_produk)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT chk_detail_jumlah
    CHECK (jumlah > 0),

    CONSTRAINT chk_detail_harga
    CHECK (harga_saat_transaksi >= 0),

    CONSTRAINT chk_detail_subtotal
    CHECK (subtotal >= 0),

    INDEX idx_detail_produk (id_produk)
) ENGINE=InnoDB;


-- =====================================================
-- SELESAI
-- Database db_sikopma dan 5 tabel berhasil dirancang.
-- =====================================================

SHOW TABLES;


-- =====================================================
-- DATA CONTOH SIKOPMA
-- =====================================================

USE db_sikopma;

START TRANSACTION;


-- =====================================================
-- 1. DATA PETUGAS
-- Username : admin
-- Password : Admin123!
-- Format password: PBKDF2-HMAC-SHA256
-- =====================================================

INSERT INTO petugas
(id_petugas, username, password_hash, nama)
VALUES
(
    1,
    'admin',
    'pbkdf2_sha256$210000$U2lLb3BtYS1EZW1vLVNhbHQx$0N+eGsR5cdQ4cEZEhY+xWAr+0gl4UOhu08B3Qechn4E=',
    'Administrator Koperasi'
);


-- =====================================================
-- 2. DATA PELANGGAN
-- =====================================================

INSERT INTO pelanggan
(id_pelanggan, kode_pelanggan, nama, no_hp, jenis)
VALUES
(1, 'PLG001', 'Andi Pratama', '081234567801', 'UMUM'),
(2, 'PLG002', 'Siti Aisyah', '081234567802', 'ANGGOTA'),
(3, 'PLG003', 'Budi Santoso', '081234567803', 'UMUM'),
(4, 'PLG004', 'Rina Amelia', '081234567804', 'ANGGOTA'),
(5, 'PLG005', 'Dimas Saputra', '081234567805', 'UMUM');


-- =====================================================
-- 3. DATA PRODUK
-- Stok merupakan stok akhir setelah transaksi contoh.
-- =====================================================

INSERT INTO produk
(id_produk, kode_produk, nama, jenis, harga, stok)
VALUES
(1, 'PRD001', 'Buku Tulis', 'SATUAN', 5000, 96),
(2, 'PRD002', 'Pensil', 'SATUAN', 2500, 97),
(3, 'PRD003', 'Penghapus', 'SATUAN', 1500, 50),
(4, 'PRD004', 'Beras Medium', 'TIMBANG', 15000, 97.500),
(5, 'PRD005', 'Gula Pasir', 'TIMBANG', 17000, 99);


-- =====================================================
-- 4. DATA TRANSAKSI
-- =====================================================

INSERT INTO penjualan
(id_penjualan, no_transaksi, tanggal,
 id_pelanggan, id_petugas, subtotal, diskon, total)
VALUES

-- Transaksi pertama: Pelanggan umum
(1, 'TRX-20261221-001', '2026-12-21 09:00:00',
 1, 1, 12500, 0, 12500),

-- Transaksi kedua: Anggota koperasi (diskon 5%)
(2, 'TRX-20261221-002', '2026-12-21 10:00:00',
 2, 1, 32500, 1625, 30875),

-- Transaksi ketiga: Pelanggan umum
(3, 'TRX-20261221-003', '2026-12-21 11:00:00',
 3, 1, 37000, 0, 37000);


-- =====================================================
-- 5. DATA DETAIL PENJUALAN
-- =====================================================

INSERT INTO detail_penjualan
(id_detail, id_penjualan, id_produk,
 jumlah, harga_saat_transaksi, subtotal)
VALUES

-- Detail transaksi pertama
(1, 1, 1, 2, 5000, 10000),
(2, 1, 2, 1, 2500, 2500),

-- Detail transaksi kedua
(3, 2, 1, 2, 5000, 10000),
(4, 2, 4, 1.500, 15000, 22500),

-- Detail transaksi ketiga
(5, 3, 4, 1, 15000, 15000),
(6, 3, 5, 1, 17000, 17000),
(7, 3, 2, 2, 2500, 5000);


COMMIT;


-- =====================================================
-- 6. PEMERIKSAAN DATA
-- =====================================================

SELECT * FROM petugas;

SELECT * FROM pelanggan;

SELECT * FROM produk;

SELECT * FROM penjualan;

SELECT * FROM detail_penjualan;
