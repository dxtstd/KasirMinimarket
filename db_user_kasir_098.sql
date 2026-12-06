-- Jalankan setelah db_kasir_098.sql menggunakan akun administrator MySQL.
CREATE USER IF NOT EXISTS 'app_kasir' IDENTIFIED BY 'Kasir098!';
GRANT SELECT, INSERT, UPDATE, DELETE ON db_kasir_098.* TO 'app_kasir';
FLUSH PRIVILEGES;
