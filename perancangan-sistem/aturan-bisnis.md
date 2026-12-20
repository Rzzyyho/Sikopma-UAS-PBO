# Aturan Bisnis SiKopma

Dokumen ini menjadi acuan perilaku aplikasi. Nilai yang tidak ditetapkan secara eksplisit pada soal UAS ditandai sebagai asumsi rancangan.

## 1. Aturan pelanggan

| Jenis pelanggan | Class Java | Diskon |
|---|---|---:|
| Umum | `Umum` | 0% |
| Anggota koperasi | `AnggotaKoperasi` | 5% (asumsi rancangan) |

Diskon dihitung dari subtotal seluruh item dalam satu transaksi. Perhitungan diskon dilakukan melalui overriding method `hitungDiskon()` pada hierarki `Pelanggan`.

## 2. Aturan produk

| Jenis produk | Class Java | Satuan perhitungan |
|---|---|---|
| Satuan | `ProdukSatuan` | Unit/buah, jumlah bilangan bulat positif |
| Timbang | `ProdukTimbang` | Kilogram (kg), jumlah boleh pecahan sampai tiga angka desimal |

Harga produk satuan merupakan harga per unit. Harga produk timbang merupakan harga per kilogram.

## 3. Aturan validasi data

1. Kode pelanggan dan kode produk wajib diisi serta tidak boleh duplikat.
2. Nama pelanggan dan nama produk wajib diisi.
3. Harga produk tidak boleh negatif.
4. Stok produk tidak boleh negatif.
5. Jumlah pembelian harus lebih besar dari nol.
6. Jumlah produk satuan harus berupa bilangan bulat.
7. Jumlah produk timbang menggunakan satuan kilogram dan maksimal tiga angka di belakang koma.
8. Pelanggan, petugas, dan produk yang dipakai transaksi harus merupakan data yang valid.

## 4. Aturan perhitungan

- Subtotal detail = harga produk × jumlah atau berat.
- Subtotal transaksi = jumlah seluruh subtotal detail.
- Diskon = subtotal transaksi × persentase diskon pelanggan.
- Total pembayaran = subtotal transaksi − diskon.
- Perhitungan nilai uang menggunakan `BigDecimal` agar perhitungan desimal lebih terkontrol.

## 5. Aturan stok

1. Sebelum transaksi disimpan, sistem memeriksa stok setiap produk.
2. Transaksi ditolak apabila stok salah satu produk tidak mencukupi.
3. Stok dikurangi sesuai jumlah atau berat produk yang terjual setelah transaksi berhasil.
4. Perubahan header transaksi, detail transaksi, dan stok dilakukan dalam satu transaksi database JDBC.
5. Jika salah satu proses gagal, perubahan database dibatalkan menggunakan `ROLLBACK`.

## 6. Riwayat harga

Harga produk pada saat transaksi harus disimpan pada kolom `harga_saat_transaksi` di tabel `detail_penjualan`. Tujuannya agar bukti dan rekap transaksi lama tetap menggunakan harga saat transaksi dibuat, meskipun harga pada master produk kemudian berubah.

## 7. Aturan jumlah detail

Satu transaksi harus memiliki minimal satu detail penjualan. Satu transaksi dapat memiliki beberapa detail produk.

## 8. Catatan asumsi

Diskon anggota sebesar 5% dipilih sebagai aturan contoh agar overriding dapat didemonstrasikan. Nilai tersebut dapat diubah apabila dosen atau ketentuan koperasi menetapkan persentase lain. Setiap perubahan harus diterapkan konsisten pada dokumen, kode, pengujian, dan laporan.
