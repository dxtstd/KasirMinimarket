package com.minimarket.kasir.model;

public class Barang {
    private final int id;
    private final String kode;
    private final String nama;
    private final String kategori;
    private final int idKategori;
    private final String satuan;
    private final int hargaBeli;
    private final int hargaJual;
    private final int stok;

    public Barang(int id, String kode, String nama, String kategori, int idKategori,
            String satuan, int hargaBeli, int hargaJual, int stok) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.idKategori = idKategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }

    public int getId() { return id; }
    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public int getIdKategori() { return idKategori; }
    public String getSatuan() { return satuan; }
    public int getHargaBeli() { return hargaBeli; }
    public int getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }

    @Override
    public String toString() { return kode + " - " + nama + " (stok " + stok + ")"; }
}
