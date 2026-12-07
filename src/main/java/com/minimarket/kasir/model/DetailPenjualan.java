package com.minimarket.kasir.model;

public class DetailPenjualan {
    private final String namaBarang;
    private final int hargaBeli;
    private final int harga;
    private final int qty;
    private final int subtotal;

    public DetailPenjualan(String namaBarang, int hargaBeli, int harga, int qty, int subtotal) {
        this.namaBarang = namaBarang;
        this.hargaBeli = hargaBeli;
        this.harga = harga;
        this.qty = qty;
        this.subtotal = subtotal;
    }

    public String getNamaBarang() { return namaBarang; }
    public int getHargaBeli() { return hargaBeli; }
    public int getHarga() { return harga; }
    public int getQty() { return qty; }
    public int getSubtotal() { return subtotal; }
}
