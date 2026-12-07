package com.minimarket.kasir.model;

public class Kategori {
    private final int id;
    private final String nama;

    public Kategori(int id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }

    @Override
    public String toString() { return nama; }
}
