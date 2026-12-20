# Pemetaan Class Java ke Tabel Database

Dokumen ini menjaga agar model OOP dan rancangan lima tabel menggunakan istilah serta relasi yang konsisten.

## 1. Pemetaan class ke tabel

| Class Java | Tabel MySQL | Strategi |
|---|---|---|
| `Pelanggan` | `pelanggan` | Abstract superclass; atribut umum pelanggan |
| `Umum` | `pelanggan` | Subclass; `jenis = 'UMUM'` |
| `AnggotaKoperasi` | `pelanggan` | Subclass; `jenis = 'ANGGOTA'` |
| `Produk` | `produk` | Abstract superclass; atribut umum produk |
| `ProdukSatuan` | `produk` | Subclass; `jenis = 'SATUAN'` |
| `ProdukTimbang` | `produk` | Subclass; `jenis = 'TIMBANG'` |
| `Petugas` | `petugas` | Model identitas petugas |
| `Penjualan` | `penjualan` | Header transaksi |
| `DetailPenjualan` | `detail_penjualan` | Item/detail transaksi |

## 2. Pemetaan atribut utama

### `Pelanggan` → `pelanggan`

| Atribut Java | Kolom MySQL |
|---|---|
| `id` | `id_pelanggan` |
| `kode` | `kode_pelanggan` |
| `nama` | `nama` |
| `noHp` | `no_hp` |
| hasil `getJenis()` | `jenis` |

`Umum` dan `AnggotaKoperasi` menggunakan tabel yang sama. Nilai `jenis` diisi berdasarkan subclass yang digunakan.

### `Produk` → `produk`

| Atribut Java | Kolom MySQL |
|---|---|
| `id` | `id_produk` |
| `kode` | `kode_produk` |
| `nama` | `nama` |
| `harga` | `harga` |
| `stok` | `stok` |
| hasil `getJenis()` | `jenis` |

`ProdukSatuan` dan `ProdukTimbang` menggunakan tabel yang sama. Nilai `jenis` membedakan cara menghitung jumlah dan satuan produk.

### `Petugas` → `petugas`

| Atribut Java | Kolom MySQL |
|---|---|
| `id` | `id_petugas` |
| `username` | `username` |
| `nama` | `nama` |
| — | `password_hash` |

Kolom `password_hash` tetap berada di database untuk autentikasi. Pada model Hari 1, atribut password tidak dimasukkan ke `Petugas`; autentikasi akan ditangani melalui DAO/service agar hash password tidak menjadi bagian data identitas yang ditampilkan.

### `Penjualan` → `penjualan`

| Atribut Java | Kolom MySQL |
|---|---|
| `id` | `id_penjualan` |
| `noTransaksi` | `no_transaksi` |
| `tanggal` | `tanggal` |
| `pelanggan.id` | `id_pelanggan` |
| `petugas.id` | `id_petugas` |
| `subtotal` | `subtotal` |
| `diskon` | `diskon` |
| `total` | `total` |

Daftar `detail` pada object `Penjualan` disimpan sebagai beberapa baris pada tabel `detail_penjualan`, bukan sebagai satu kolom di tabel `penjualan`.

### `DetailPenjualan` → `detail_penjualan`

| Informasi object | Kolom MySQL |
|---|---|
| identitas penjualan pemilik detail | `id_penjualan` |
| `produk.id` | `id_produk` |
| `jumlah` | `jumlah` |
| harga produk saat transaksi | `harga_saat_transaksi` |
| `subtotal` | `subtotal` |

Catatan implementasi: model Hari 1 menyimpan referensi `Produk`, `jumlah`, dan `subtotal`. Saat DAO transaksi dibuat pada Hari 4, harga produk yang berlaku ketika transaksi disimpan harus disalin ke kolom `harga_saat_transaksi`. Jika aplikasi nantinya perlu memuat ulang detail transaksi lama sebagai object lengkap setelah harga master berubah, model `DetailPenjualan` sebaiknya ditambah atribut snapshot `hargaSaatTransaksi`.

## 3. Pemetaan relasi

1. `Penjualan` memiliki referensi satu `Pelanggan` dan satu `Petugas`.
2. `Penjualan` memiliki daftar `DetailPenjualan`.
3. Setiap `DetailPenjualan` merujuk satu `Produk`.
4. Di database, relasi tersebut direalisasikan menggunakan foreign key pada `penjualan` dan `detail_penjualan`.

## 4. Mengapa sembilan class model hanya menggunakan lima tabel?

Karena class abstract dan subclass tidak semuanya memerlukan tabel sendiri. `Umum` dan `AnggotaKoperasi` berbagi tabel `pelanggan`; `ProdukSatuan` dan `ProdukTimbang` berbagi tabel `produk`. Kolom `jenis` berfungsi sebagai discriminator. Strategi ini mempertahankan batas lima tabel dari soal UAS.
