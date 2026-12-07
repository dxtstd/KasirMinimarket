# Kasir Minimarket

Aplikasi POS desktop Java Swing, Java 25, Maven, JDBC, dan MySQL untuk
25210098 - Sulmawati Katili (NIM genap).

Antarmuka menggunakan tata letak sederhana dengan latar netral, panel putih,
aksen biru, tabel yang mudah dibaca, dan form yang dikelompokkan per bagian.

## Menyiapkan database

1. Jalankan `db_kasir_098.sql` menggunakan akun administrator MySQL. Skrip
   membuat database, tabel, akun contoh, 15 barang, dan 10 transaksi contoh.
2. Opsional: jalankan `db_user_kasir_098.sql` untuk membuat akun aplikasi
   terbatas `app_kasir`.
3. Pastikan URL, username, dan password di `DatabaseConnection.java` sesuai
   dengan server MySQL yang memang disediakan untuk pengujian.
4. Buka folder proyek melalui Apache NetBeans, lalu jalankan `com.minimarket.kasir.Main`.

Dependency JDBC MySQL dikelola Maven. Build dapat diperiksa dengan:

```text
mvn clean package
```

Kredensial akun database dapat diatur melalui environment variable
`KASIR_DB_USER` dan `KASIR_DB_PASSWORD`; default akun aplikasi adalah
`app_kasir` / `Kasir098!`.

## Akun demo

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Kasir | `kasir` | `kasir123` |

## Status persiapan UAS

- Laporan pemeriksaan dan status pengujian: `docs/Laporan_Pengujian_UAS_25210098.md`
- Checklist pengumpulan dan panduan demonstrasi: `docs/Checklist_Pengumpulan.md`
- Pengujian UI belum tuntas; laporan membedakan hasil build dan pemeriksaan
  seed SQL dari pengujian aplikasi yang memerlukan database aktif.
- Screenshot dan PDF struk/laporan hasil cetak belum dilampirkan. Lengkapi
  bukti tersebut setelah menjalankan aplikasi pada database uji.
