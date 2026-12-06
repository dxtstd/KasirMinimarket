# Kasir Warung

Aplikasi POS desktop Java Swing, Java 25, Maven, JDBC, dan MySQL untuk
25210098 - Sulmawati Katili.

## Menyiapkan database

1. Jalankan `db_kasir_098.sql` menggunakan akun administrator MySQL. Skrip
   membuat database, tabel, akun contoh, 15 barang, dan 10 transaksi contoh.
2. Jalankan `db_user_kasir_098.sql` untuk membuat akun aplikasi terbatas
   `app_kasir`.
3. Jalankan aplikasi dengan `mvn clean compile exec:java`.

Koneksi aplikasi menggunakan `app_kasir` / `Kasir098!` secara default.
Untuk mengganti akun, atur environment variable `KASIR_DB_USER` dan
`KASIR_DB_PASSWORD`. Koneksi lokal default: `localhost:3306`.

## Akun demo

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Kasir | `kasir` | `kasir123` |
