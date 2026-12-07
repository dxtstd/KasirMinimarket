CREATE DATABASE IF NOT EXISTS db_kasir_098
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE db_kasir_098;

CREATE TABLE IF NOT EXISTS user (
    id_user INT PRIMARY KEY AUTO_INCREMENT,
    nama VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash CHAR(64) NOT NULL,
    role ENUM('admin','kasir') NOT NULL,
    aktif TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS kategori (
    id_kategori INT PRIMARY KEY AUTO_INCREMENT,
    nama_kategori VARCHAR(80) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS barang (
    id_barang INT PRIMARY KEY AUTO_INCREMENT,
    kode_barang VARCHAR(20) NOT NULL UNIQUE,
    nama_barang VARCHAR(120) NOT NULL,
    id_kategori INT NOT NULL,
    satuan VARCHAR(30) NOT NULL,
    harga_beli INT NOT NULL,
    harga_jual INT NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_barang_kategori FOREIGN KEY (id_kategori) REFERENCES kategori(id_kategori),
    CONSTRAINT chk_barang_harga CHECK (harga_beli >= 0 AND harga_jual >= harga_beli),
    CONSTRAINT chk_barang_stok CHECK (stok >= 0)
);

CREATE TABLE IF NOT EXISTS penjualan (
    id_penjualan INT PRIMARY KEY AUTO_INCREMENT,
    no_faktur VARCHAR(20) NOT NULL UNIQUE,
    tanggal DATETIME NOT NULL,
    id_user INT NOT NULL,
    total INT NOT NULL,
    diskon INT NOT NULL DEFAULT 0,
    bayar INT NOT NULL,
    kembalian INT NOT NULL,
    CONSTRAINT fk_penjualan_user FOREIGN KEY (id_user) REFERENCES user(id_user)
);

CREATE TABLE IF NOT EXISTS detail_penjualan (
    id_detail INT PRIMARY KEY AUTO_INCREMENT,
    id_penjualan INT NOT NULL,
    id_barang INT NOT NULL,
    harga_beli INT NOT NULL,
    harga INT NOT NULL,
    qty INT NOT NULL,
    subtotal INT NOT NULL,
    CONSTRAINT fk_detail_penjualan FOREIGN KEY (id_penjualan) REFERENCES penjualan(id_penjualan),
    CONSTRAINT fk_detail_barang FOREIGN KEY (id_barang) REFERENCES barang(id_barang),
    CONSTRAINT chk_detail_qty CHECK (qty > 0)
);

INSERT INTO user(nama,username,password_hash,role,aktif)
SELECT 'Sulmawati Katili','admin',SHA2('admin123',256),'admin',1
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username='admin');
INSERT INTO user(nama,username,password_hash,role,aktif)
SELECT 'Kasir Minimarket','kasir',SHA2('kasir123',256),'kasir',1
WHERE NOT EXISTS (SELECT 1 FROM user WHERE username='kasir');

INSERT INTO kategori(nama_kategori)
SELECT names.nama FROM (
    SELECT 'Makanan' AS nama UNION ALL SELECT 'Minuman'
    UNION ALL SELECT 'Sembako' UNION ALL SELECT 'ATK'
) names WHERE NOT EXISTS (
    SELECT 1 FROM kategori k WHERE k.nama_kategori=names.nama
);

INSERT INTO barang(kode_barang,nama_barang,id_kategori,satuan,harga_beli,harga_jual,stok)
SELECT seed.kode,seed.nama,k.id_kategori,seed.satuan,seed.beli,seed.jual,seed.stok
FROM (
    SELECT 'BRG001' kode,'Mie Instan Goreng' nama,'Makanan' kategori,'bungkus' satuan,2500 beli,3000 jual,40 stok
    UNION ALL SELECT 'BRG002','Roti Cokelat','Makanan','pcs',3500,5000,18
    UNION ALL SELECT 'BRG003','Biskuit Kaleng Mini','Makanan','kaleng',9000,12000,12
    UNION ALL SELECT 'BRG004','Keripik Singkong','Makanan','bungkus',5000,7000,4
    UNION ALL SELECT 'BRG005','Air Mineral 600 ml','Minuman','botol',2500,4000,36
    UNION ALL SELECT 'BRG006','Teh Botol','Minuman','botol',3500,5000,24
    UNION ALL SELECT 'BRG007','Kopi Sachet','Minuman','sachet',1500,2000,45
    UNION ALL SELECT 'BRG008','Susu UHT 1 L','Minuman','kotak',14000,17000,9
    UNION ALL SELECT 'BRG009','Beras Premium','Sembako','kg',13500,16000,20
    UNION ALL SELECT 'BRG010','Gula Pasir','Sembako','kg',14500,17000,16
    UNION ALL SELECT 'BRG011','Minyak Goreng 1 L','Sembako','pouch',15500,18000,3
    UNION ALL SELECT 'BRG012','Telur Ayam','Sembako','butir',1800,2300,60
    UNION ALL SELECT 'BRG013','Buku Tulis','ATK','pcs',3500,5000,14
    UNION ALL SELECT 'BRG014','Pulpen Hitam','ATK','pcs',2000,3000,30
    UNION ALL SELECT 'BRG015','Pensil 2B','ATK','pcs',1800,2500,22
) seed JOIN kategori k ON k.nama_kategori=seed.kategori
WHERE NOT EXISTS (SELECT 1 FROM barang b WHERE b.kode_barang=seed.kode);

INSERT INTO penjualan(no_faktur,tanggal,id_user,total,diskon,bayar,kembalian)
SELECT seed.invoice,TIMESTAMP(DATE_ADD(CURDATE(),INTERVAL seed.days_ago DAY),
       MAKETIME(seed.hour_of_day,0,0)),
       u.id_user,seed.total,seed.diskon,seed.bayar,seed.bayar-(seed.total-seed.diskon)
FROM (
    SELECT 'INV098-0001' invoice,-9 days_ago,9 hour_of_day,18000 total,0 diskon,20000 bayar
    UNION ALL SELECT 'INV098-0002',-8,11,20000,1000,25000
    UNION ALL SELECT 'INV098-0003',-7,13,33000,0,35000
    UNION ALL SELECT 'INV098-0004',-6,10,11000,500,15000
    UNION ALL SELECT 'INV098-0005',-5,15,29000,2000,30000
    UNION ALL SELECT 'INV098-0006',-4,9,12000,0,20000
    UNION ALL SELECT 'INV098-0007',-3,12,27200,1000,40000
    UNION ALL SELECT 'INV098-0008',-2,14,13000,0,15000
    UNION ALL SELECT 'INV098-0009',-1,16,14000,1000,25000
    UNION ALL SELECT 'INV098-0010',0,10,16000,0,20000
) seed JOIN user u ON u.username='kasir'
WHERE NOT EXISTS (SELECT 1 FROM penjualan p WHERE p.no_faktur=seed.invoice);

INSERT INTO detail_penjualan(id_penjualan,id_barang,harga_beli,harga,qty,subtotal)
SELECT p.id_penjualan,b.id_barang,b.harga_beli,b.harga_jual,seed.qty,b.harga_jual*seed.qty
FROM (
    SELECT 'INV098-0001' invoice,'BRG001' kode,2 qty UNION ALL SELECT 'INV098-0001','BRG005',3
    UNION ALL SELECT 'INV098-0002','BRG002',2 UNION ALL SELECT 'INV098-0002','BRG006',2
    UNION ALL SELECT 'INV098-0003','BRG009',1 UNION ALL SELECT 'INV098-0003','BRG010',1
    UNION ALL SELECT 'INV098-0004','BRG007',3 UNION ALL SELECT 'INV098-0004','BRG013',1
    UNION ALL SELECT 'INV098-0005','BRG003',1 UNION ALL SELECT 'INV098-0005','BRG008',1
    UNION ALL SELECT 'INV098-0006','BRG001',3 UNION ALL SELECT 'INV098-0006','BRG014',1
    UNION ALL SELECT 'INV098-0007','BRG011',1 UNION ALL SELECT 'INV098-0007','BRG012',4
    UNION ALL SELECT 'INV098-0008','BRG005',2 UNION ALL SELECT 'INV098-0008','BRG015',2
    UNION ALL SELECT 'INV098-0009','BRG002',2 UNION ALL SELECT 'INV098-0009','BRG007',2
    UNION ALL SELECT 'INV098-0010','BRG001',2 UNION ALL SELECT 'INV098-0010','BRG006',2
) seed JOIN penjualan p ON p.no_faktur=seed.invoice
JOIN barang b ON b.kode_barang=seed.kode
WHERE NOT EXISTS (
    SELECT 1 FROM detail_penjualan d
    WHERE d.id_penjualan=p.id_penjualan AND d.id_barang=b.id_barang
);
