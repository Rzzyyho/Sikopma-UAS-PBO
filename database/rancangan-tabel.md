# Rancangan Database SiKopma

**Nama aplikasi:** SiKopma — Sistem Informasi Kasir Koperasi Mahasiswa  
**NIM:** 202553084  
**Varian kasus:** Kasir Koperasi Mahasiswa  
**DBMS:** MySQL 8 atau MariaDB yang setara  
**Storage engine:** InnoDB

## 1. Tujuan database

Database `db_sikopma` dirancang untuk menyimpan akun petugas, data pelanggan, data produk, transaksi penjualan, dan rincian produk pada setiap transaksi. Rancangan menggunakan lima tabel sesuai batasan soal UAS.

Dokumen ini merupakan rancangan Hari 1. Perintah SQL untuk membuat database, tabel, indeks, relasi, serta data contoh disiapkan pada Hari 2 dalam file `schema.sql` dan `data-contoh.sql`.

## 2. Rancangan tabel

### 2.1 `petugas`

Menyimpan akun yang digunakan petugas untuk masuk ke aplikasi.

| Kolom | Tipe data | Aturan | Keterangan |
|---|---|---|---|
| `id_petugas` | INT | PK, AUTO_INCREMENT | Identitas petugas |
| `username` | VARCHAR(40) | NOT NULL, UNIQUE | Nama pengguna untuk login |
| `password_hash` | VARCHAR(255) | NOT NULL | Hash password, bukan password teks biasa |
| `nama` | VARCHAR(100) | NOT NULL | Nama petugas |

Catatan: atribut password tidak dimasukkan ke model `Petugas` pada fondasi OOP Hari 1. Pemeriksaan kredensial ditangani oleh proses autentikasi pada lapisan DAO/service. Kolom database tetap diperlukan untuk menyimpan hash password.

### 2.2 `pelanggan`

Menyimpan pelanggan umum dan anggota koperasi dalam satu tabel. Kolom `jenis` membedakan kedua jenis pelanggan.

| Kolom | Tipe data | Aturan | Keterangan |
|---|---|---|---|
| `id_pelanggan` | INT | PK, AUTO_INCREMENT | Identitas pelanggan |
| `kode_pelanggan` | VARCHAR(20) | NOT NULL, UNIQUE | Kode pelanggan |
| `nama` | VARCHAR(100) | NOT NULL | Nama pelanggan |
| `no_hp` | VARCHAR(20) | NULL | Nomor telepon |
| `jenis` | ENUM('UMUM','ANGGOTA') | NOT NULL | Pembeda subclass pelanggan |

### 2.3 `produk`

Menyimpan produk satuan dan produk timbang dalam satu tabel. Kolom `jenis` membedakan cara perhitungan jumlah produk.

| Kolom | Tipe data | Aturan | Keterangan |
|---|---|---|---|
| `id_produk` | INT | PK, AUTO_INCREMENT | Identitas produk |
| `kode_produk` | VARCHAR(20) | NOT NULL, UNIQUE | Kode produk |
| `nama` | VARCHAR(120) | NOT NULL | Nama produk |
| `jenis` | ENUM('SATUAN','TIMBANG') | NOT NULL | Pembeda subclass produk |
| `harga` | DECIMAL(15,2) | NOT NULL, CHECK harga >= 0 | Harga per unit atau per kilogram |
| `stok` | DECIMAL(15,3) | NOT NULL, CHECK stok >= 0 | Stok unit atau kilogram |

### 2.4 `penjualan`

Menyimpan header atau informasi utama transaksi.

| Kolom | Tipe data | Aturan | Keterangan |
|---|---|---|---|
| `id_penjualan` | BIGINT | PK, AUTO_INCREMENT | Identitas transaksi |
| `no_transaksi` | VARCHAR(40) | NOT NULL, UNIQUE | Nomor transaksi yang dapat dibaca pengguna |
| `tanggal` | DATETIME | NOT NULL | Waktu transaksi |
| `id_pelanggan` | INT | FK ke `pelanggan.id_pelanggan` | Pelanggan yang melakukan transaksi |
| `id_petugas` | INT | FK ke `petugas.id_petugas` | Petugas yang melayani transaksi |
| `subtotal` | DECIMAL(15,2) | NOT NULL | Jumlah seluruh subtotal detail sebelum diskon |
| `diskon` | DECIMAL(15,2) | NOT NULL | Nominal potongan harga |
| `total` | DECIMAL(15,2) | NOT NULL | Subtotal dikurangi diskon |

### 2.5 `detail_penjualan`

Menyimpan baris produk yang dibeli pada suatu transaksi. Satu transaksi dapat memiliki beberapa baris detail.

| Kolom | Tipe data | Aturan | Keterangan |
|---|---|---|---|
| `id_detail` | BIGINT | PK, AUTO_INCREMENT | Identitas detail |
| `id_penjualan` | BIGINT | FK ke `penjualan.id_penjualan` | Transaksi pemilik detail |
| `id_produk` | INT | FK ke `produk.id_produk` | Produk yang dibeli |
| `jumlah` | DECIMAL(15,3) | NOT NULL, CHECK jumlah > 0 | Jumlah unit atau berat dalam kg |
| `harga_saat_transaksi` | DECIMAL(15,2) | NOT NULL | Salinan harga produk pada saat transaksi |
| `subtotal` | DECIMAL(15,2) | NOT NULL | `jumlah × harga_saat_transaksi` |

`harga_saat_transaksi` perlu disimpan sebagai snapshot agar perubahan harga pada tabel `produk` di kemudian hari tidak mengubah nilai transaksi lama. Pada implementasi transaksi, nilai ini diambil dari harga produk ketika transaksi dibuat.

## 3. Relasi antartabel

1. `petugas` ke `penjualan`: satu petugas dapat melayani nol atau banyak transaksi; setiap transaksi dilayani satu petugas.
2. `pelanggan` ke `penjualan`: satu pelanggan dapat melakukan nol atau banyak transaksi; setiap transaksi terkait satu pelanggan.
3. `penjualan` ke `detail_penjualan`: satu transaksi memiliki satu atau lebih detail; setiap detail hanya dimiliki satu transaksi.
4. `produk` ke `detail_penjualan`: satu produk dapat muncul pada nol atau banyak detail; setiap detail merujuk satu produk.

## 4. Strategi pemetaan inheritance

Jumlah tabel tetap lima. Dua hierarki OOP dipetakan ke tabel induknya dengan kolom pembeda (`jenis`):

- `Umum` dan `AnggotaKoperasi` dipetakan ke tabel `pelanggan`.
- `ProdukSatuan` dan `ProdukTimbang` dipetakan ke tabel `produk`.

Strategi ini sering disebut *single-table inheritance* pada tingkat rancangan objek-relasional.

## 5. Aturan integritas yang direncanakan

- Kode pelanggan, kode produk, username, dan nomor transaksi harus unik.
- Nama pelanggan dan nama produk wajib diisi.
- Harga, stok, dan jumlah transaksi tidak boleh bernilai negatif.
- Jumlah pada detail penjualan harus lebih besar dari nol.
- Foreign key menjaga agar transaksi tidak menunjuk ke pelanggan atau petugas yang tidak ada, dan detail tidak menunjuk ke transaksi atau produk yang tidak ada.
- Tabel menggunakan InnoDB agar transaksi JDBC dapat memakai `COMMIT` dan `ROLLBACK`.

## 6. Catatan tahap implementasi

Pada Hari 1, dokumen ini menjadi acuan ERD dan pemetaan class–tabel. Pada Hari 2, rancangan diterjemahkan menjadi query DDL dan data contoh. Nama kolom, tipe data, PK, FK, dan aturan bisnis pada implementasi harus tetap mengacu pada dokumen ini atau diperbarui secara konsisten bila rancangan berubah.
