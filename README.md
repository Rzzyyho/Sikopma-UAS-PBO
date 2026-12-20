# SiKopma — Sistem Informasi Kasir Koperasi Mahasiswa

Proyek Ujian Akhir Semester (UAS) mata kuliah **Praktik Pemrograman Berorientasi Objek (SOB213)**, Program Studi Sistem Informasi, Universitas Muria Kudus.

## Identitas Proyek

| Keterangan | Informasi |
|---|---|
| Nama aplikasi | SiKopma — Sistem Informasi Kasir Koperasi Mahasiswa |
| NIM | 202553084 |
| Varian kasus | Kasir Koperasi Mahasiswa |
| Bahasa pemrograman | Java SE (JDK 17 atau lebih baru) |
| IDE | Visual Studio Code |
| Build tool | Apache Maven |
| GUI | Java Swing |
| Database | MySQL 8 atau MariaDB yang setara |
| Akses database | JDBC |

> **Status pengerjaan:** Proyek dikembangkan bertahap selama Hari 1–5. Pada tahap Hari 1, fokusnya adalah rancangan sistem, struktur proyek, dan fondasi pemrograman berorientasi objek. Fitur database, GUI, CRUD, transaksi, dan laporan ditambahkan pada tahap berikutnya.

## Deskripsi Aplikasi

SiKopma dirancang sebagai aplikasi kasir sederhana untuk membantu petugas koperasi mengelola data pelanggan, produk, dan transaksi penjualan. Pelanggan dibedakan menjadi pelanggan umum dan anggota koperasi. Produk dibedakan menjadi produk satuan dan produk timbang.

Sistem direncanakan memiliki alur utama: petugas masuk ke aplikasi, mengelola data pelanggan dan produk, membuat transaksi yang dapat berisi beberapa produk, menghitung subtotal dan diskon, menyimpan transaksi, memperbarui stok, serta menampilkan bukti dan rekap penjualan.

## Ruang Lingkup

Database dirancang dengan lima tabel utama:

1. `petugas` — menyimpan akun dan identitas petugas.
2. `pelanggan` — menyimpan pelanggan umum dan anggota koperasi.
3. `produk` — menyimpan produk satuan dan produk timbang.
4. `penjualan` — menyimpan informasi utama transaksi.
5. `detail_penjualan` — menyimpan rincian produk pada setiap transaksi.

## Aturan Bisnis Rancangan

- Pelanggan umum mendapatkan diskon 0%.
- Anggota koperasi mendapatkan diskon 5%.
- Produk satuan dihitung berdasarkan jumlah unit.
- Produk timbang dihitung berdasarkan berat dalam kilogram.
- Harga, stok, dan jumlah transaksi harus divalidasi agar tidak bernilai negatif atau tidak sah.
- Satu transaksi dapat mempunyai satu atau beberapa detail produk.

**Catatan:** Diskon anggota sebesar 5% merupakan asumsi rancangan proyek karena angka diskon tidak ditentukan secara khusus dalam soal UAS. Nilai ini dapat disesuaikan apabila ada arahan dosen atau ketentuan koperasi.

## Penerapan Konsep OOP

Rancangan class model utama:

| Class | Peran |
|---|---|
| `Pelanggan` | Abstract class untuk pelanggan |
| `Umum` | Subclass pelanggan umum |
| `AnggotaKoperasi` | Subclass anggota koperasi |
| `Produk` | Abstract class untuk produk |
| `ProdukSatuan` | Subclass produk satuan |
| `ProdukTimbang` | Subclass produk timbang |
| `Petugas` | Model petugas |
| `Penjualan` | Model transaksi penjualan |
| `DetailPenjualan` | Rincian produk dalam transaksi |

Konsep OOP yang diterapkan meliputi class dan object, constructor, method overloading, encapsulation, inheritance, overriding, polymorphism, serta interaksi antar-object.

## Struktur Proyek

Struktur proyek disusun dan dikembangkan secara bertahap. Susunan utama yang direncanakan adalah:

```text
Sikopma/
├── docs/
│   ├── ERD-SiKopma.png
│   └── Class-Diagram-SiKopma.png
├── perancangan-sistem/
│   ├── deskripsi-sistem.md
│   ├── aturan-bisnis.md
│   ├── alur-sistem.md
│   └── pemetaan-class-tabel.md
├── database/
│   ├── rancangan-tabel.md
│   ├── schema.sql              # ditambahkan pada tahap implementasi database
│   └── data-contoh.sql         # ditambahkan pada tahap implementasi database
├── src/
│   ├── main/java/com/sikopma/
│   │   ├── Main.java
│   │   └── model/
│   └── test/java/com/sikopma/
├── pom.xml
├── .gitignore
└── README.md
```

Folder `docs` digunakan untuk menyimpan gambar ERD dan Class Diagram. Dokumen penjelasan rancangan disimpan di `perancangan-sistem`, sedangkan rancangan serta script SQL disimpan di `database`.

## Persyaratan Pengembangan

- JDK 17 atau lebih baru.
- Visual Studio Code dan Extension Pack for Java.
- Apache Maven untuk build dan pengelolaan dependensi.
- MySQL 8 atau MariaDB untuk implementasi database pada tahap berikutnya.

**Catatan Hari 1:** Demonstrasi class model dan OOP dapat dikompilasi serta dijalankan dengan JDK tanpa mengaktifkan MySQL. Koneksi database baru diperlukan ketika fitur JDBC mulai dikerjakan.

## Menjalankan Program Demonstrasi Hari 1

Buka terminal PowerShell pada folder utama proyek.

### Menggunakan JDK langsung

```powershell
New-Item -ItemType Directory -Force .\out
$files = Get-ChildItem .\src\main\java -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -d .\out $files
java -cp .\out com.sikopma.Main
```

Perintah tersebut mengompilasi source Java utama ke folder `out`, kemudian menjalankan class `Main`. Pastikan JDK 17 atau lebih baru sudah terpasang dan perintah `java` serta `javac` tersedia di terminal.

### Menggunakan Maven

Setelah Apache Maven terpasang dan dikenali terminal:

```powershell
mvn clean test
mvn package
```

## Rencana Tahapan Pengerjaan

| Hari | Target utama |
|---|---|
| Hari 1 | ERD, Class Diagram, dokumentasi rancangan, struktur proyek, dan fondasi OOP |
| Hari 2 | Lima tabel database, data contoh, koneksi JDBC, DAO, login, dan CRUD pelanggan |
| Hari 3 | CRUD produk, pencarian, dan validasi |
| Hari 4 | Transaksi penjualan, detail transaksi, diskon, stok, commit, dan rollback |
| Hari 5 | Laporan, pengujian, exception handling, refactoring, dan finalisasi |
| Hari 6 | Ujian praktik, modifikasi fitur, dan debugging langsung |

## Git dan Riwayat Pengerjaan

Setiap tahap pengerjaan dicatat menggunakan Git. Contoh perintah untuk menyimpan perubahan:

```powershell
git status
git add .
git commit -m "hari-1: setup proyek, ERD, CD, dan fondasi OOP"
git push
```

Pesan commit harus menggambarkan pekerjaan yang benar-benar sudah diselesaikan. Jangan memasukkan password database, token, atau informasi rahasia ke repository.

## Dokumentasi

- Gambar ERD dan Class Diagram tersedia di folder `docs/`.
- Deskripsi sistem, aturan bisnis, alur sistem, dan pemetaan class-tabel tersedia di folder `perancangan-sistem/`.
- Rancangan struktur tabel tersedia di folder `database/rancangan-tabel.md`.

---

**SiKopma — Proyek UAS Praktik Pemrograman Berorientasi Objek**  
Universitas Muria Kudus | Program Studi Sistem Informasi
