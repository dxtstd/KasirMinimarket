# Kasir Minimarket

Aplikasi POS desktop berbasis Java Swing, Java 25, Maven, JDBC, dan MySQL.

## Ringkasan

Kasir Minimarket membantu mengelola barang, kategori, dan pengguna, memproses
transaksi penjualan, serta melihat riwayat dan laporan. Aplikasi menyediakan
akses berdasarkan peran admin dan kasir, pengelolaan stok, perhitungan diskon
dan pembayaran, serta pencetakan struk. Antarmukanya dibuat sederhana dengan
tata letak rapi, panel netral, tabel yang mudah dibaca, dan form yang
dikelompokkan per bagian.

## Menyiapkan database

1. Jalankan `db_kasir_098.sql` menggunakan akun administrator MySQL. Skrip
   membuat database, tabel, akun contoh, 15 barang, dan 10 transaksi contoh.
2. Opsional: jalankan `db_user_kasir_098.sql` untuk membuat akun aplikasi
   terbatas `app_kasir`.
3. Pastikan MySQL lokal aktif pada `localhost:3306`. URL aplikasi di
   `DatabaseConnection.java` mengarah ke host dan port tersebut.
4. Buka folder proyek melalui Apache NetBeans, lalu jalankan `com.minimarket.kasir.Main`.

Dependency JDBC MySQL dikelola Maven. Build dapat diperiksa dengan:

```text
mvn clean package
```

Kredensial akun database lokal dapat diatur melalui environment variable
`KASIR_DB_USER` dan `KASIR_DB_PASSWORD`; default akun aplikasi adalah
`app_kasir` / `Kasir098!`.

## Akun demo

| Peran | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Kasir | `kasir` | `kasir123` |

