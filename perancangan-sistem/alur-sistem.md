# Alur Sistem SiKopma

## 1. Alur login petugas

1. Petugas membuka aplikasi SiKopma.
2. Aplikasi menampilkan form login.
3. Petugas memasukkan username dan password.
4. Sistem memeriksa kredensial terhadap data petugas.
5. Jika valid, aplikasi membuka menu utama.
6. Jika tidak valid, aplikasi menampilkan pesan yang mudah dipahami dan tetap berada di form login.

## 2. Alur pengelolaan pelanggan

1. Petugas membuka menu pelanggan.
2. Aplikasi menampilkan daftar pelanggan.
3. Petugas dapat menambah, mengubah, menghapus, atau mencari pelanggan.
4. Sistem memvalidasi kode dan nama pelanggan.
5. Jenis pelanggan ditetapkan sebagai `UMUM` atau `ANGGOTA`.
6. Data disimpan dan daftar diperbarui.

## 3. Alur pengelolaan produk

1. Petugas membuka menu produk.
2. Aplikasi menampilkan daftar produk.
3. Petugas dapat menambah, mengubah, menghapus, atau mencari produk.
4. Petugas menentukan jenis `SATUAN` atau `TIMBANG`.
5. Sistem memvalidasi kode, nama, harga, dan stok.
6. Data disimpan dan daftar diperbarui.

## 4. Alur transaksi penjualan

1. Petugas membuka form penjualan.
2. Petugas memilih pelanggan.
3. Petugas memilih satu atau beberapa produk.
4. Petugas memasukkan jumlah unit atau berat dalam kilogram.
5. Sistem memvalidasi jumlah dan memeriksa stok setiap produk.
6. Sistem menghitung subtotal untuk setiap detail.
7. Sistem menjumlahkan seluruh subtotal.
8. Sistem menghitung diskon berdasarkan jenis pelanggan.
9. Sistem menghitung total pembayaran.
10. Petugas memeriksa rincian transaksi.
11. Sistem menyimpan header transaksi, detail transaksi, dan perubahan stok dalam satu transaksi JDBC.
12. Jika seluruh proses berhasil, sistem melakukan `COMMIT`.
13. Jika terjadi kegagalan, sistem melakukan `ROLLBACK` dan menampilkan pesan yang sesuai.
14. Setelah berhasil, petugas dapat membuka bukti transaksi.

## 5. Alur laporan

### L1 — Bukti transaksi

1. Petugas memasukkan atau memilih nomor transaksi.
2. Sistem mengambil data header transaksi, pelanggan, petugas, dan detail produk.
3. Sistem menampilkan preview bukti transaksi.
4. Petugas dapat mencetak atau menyimpan hasil sebagai PDF.

### L2 — Rekap penjualan per periode

1. Petugas memilih tanggal awal dan tanggal akhir.
2. Sistem mengambil data penjualan dengan JOIN tabel yang diperlukan.
3. Sistem menghitung agregasi, misalnya jumlah transaksi dan total penjualan.
4. Sistem mengelompokkan hasil sesuai kebutuhan laporan.
5. Sistem menampilkan preview rekap yang dapat dicetak atau disimpan sebagai PDF.

## 6. Ringkasan alur utama

```text
Login Petugas
    ↓
Menu Utama
    ├── Kelola Pelanggan
    ├── Kelola Produk
    ├── Transaksi Penjualan
    │      ↓
    │   Pilih Pelanggan
    │      ↓
    │   Pilih Produk dan Jumlah/Berat
    │      ↓
    │   Validasi Stok
    │      ↓
    │   Hitung Subtotal dan Diskon
    │      ↓
    │   Simpan Header + Detail + Stok
    │      ↓
    │   COMMIT / ROLLBACK
    └── Laporan
           ├── Bukti Transaksi (L1)
           └── Rekap Periode (L2)
```

Catatan: alur ini merupakan rancangan proses. Implementasi GUI, JDBC, transaksi, dan laporan dilakukan bertahap pada Hari 2 sampai Hari 5.
