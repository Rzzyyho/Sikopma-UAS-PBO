# Deskripsi Sistem SiKopma

## 1. Identitas aplikasi

- **Nama:** SiKopma — Sistem Informasi Kasir Koperasi Mahasiswa
- **NIM:** 202553084
- **Varian UAS:** Kasir Koperasi Mahasiswa
- **Mata kuliah:** Praktik Pemrograman Berorientasi Objek (SOB213)
- **Platform:** Aplikasi desktop Java
- **GUI:** Java Swing
- **Database:** MySQL 8 atau MariaDB setara
- **Akses database:** JDBC

## 2. Gambaran umum

SiKopma merupakan aplikasi desktop untuk membantu petugas koperasi mahasiswa mengelola data pelanggan, produk, dan transaksi penjualan. Aplikasi membedakan pelanggan umum dengan anggota koperasi, serta membedakan produk yang dijual per satuan dengan produk yang dijual berdasarkan berat.

Dalam satu transaksi, petugas dapat memilih seorang pelanggan dan menambahkan satu atau beberapa produk. Sistem menghitung subtotal setiap produk, diskon berdasarkan jenis pelanggan, dan total pembayaran. Sistem juga perlu memeriksa ketersediaan stok sebelum transaksi disimpan.

## 3. Tujuan

1. Memusatkan pencatatan data pelanggan dan produk koperasi.
2. Memudahkan petugas melakukan transaksi penjualan dengan beberapa item.
3. Menghitung subtotal, diskon, dan total pembayaran secara konsisten.
4. Menjaga agar stok produk diperbarui sesuai transaksi yang berhasil.
5. Menyediakan bukti transaksi dan rekap penjualan berdasarkan periode.

## 4. Pengguna sistem

Pengguna aplikasi pada lingkup proyek ini adalah **petugas koperasi**. Petugas masuk melalui form login, mengelola data master, membuat transaksi, dan melihat atau mencetak laporan.

Pelanggan umum dan anggota koperasi merupakan data pihak yang dilayani. Keduanya bukan pengguna yang login ke aplikasi pada lingkup UAS ini.

## 5. Ruang lingkup fitur

1. Login petugas.
2. Pengelolaan data pelanggan: tambah, tampil, ubah, hapus, dan cari.
3. Pengelolaan data produk: tambah, tampil, ubah, hapus, dan cari.
4. Transaksi penjualan yang memiliki satu atau beberapa detail produk.
5. Perhitungan subtotal, diskon, dan total pembayaran.
6. Pemeriksaan dan pembaruan stok.
7. Bukti transaksi berdasarkan nomor transaksi.
8. Rekap penjualan berdasarkan rentang tanggal.

## 6. Batasan rancangan

- Database dibatasi menjadi lima tabel: `petugas`, `pelanggan`, `produk`, `penjualan`, dan `detail_penjualan`.
- Hierarki pelanggan dipetakan ke tabel `pelanggan` dengan kolom `jenis`.
- Hierarki produk dipetakan ke tabel `produk` dengan kolom `jenis`.
- Aplikasi dibuat sebagai desktop GUI, bukan aplikasi konsol.
- Koneksi database menggunakan JDBC tanpa ORM.
- Persentase diskon anggota 5% merupakan asumsi aturan bisnis proyek, bukan angka yang ditentukan dalam soal UAS.
