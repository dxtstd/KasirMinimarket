package com.minimarket.kasir.model;

import java.time.LocalDateTime;
import java.util.List;

public class Penjualan {
    private final int id;
    private final String noFaktur;
    private final LocalDateTime tanggal;
    private final String namaKasir;
    private final int total;
    private final int diskon;
    private final int bayar;
    private final int kembalian;
    private final List<DetailPenjualan> detail;

    public Penjualan(int id, String noFaktur, LocalDateTime tanggal, String namaKasir,
            int total, int diskon, int bayar, int kembalian, List<DetailPenjualan> detail) {
        this.id = id;
        this.noFaktur = noFaktur;
        this.tanggal = tanggal;
        this.namaKasir = namaKasir;
        this.total = total;
        this.diskon = diskon;
        this.bayar = bayar;
        this.kembalian = kembalian;
        this.detail = detail;
    }

    public int getId() { return id; }
    public String getNoFaktur() { return noFaktur; }
    public LocalDateTime getTanggal() { return tanggal; }
    public String getNamaKasir() { return namaKasir; }
    public int getTotal() { return total; }
    public int getDiskon() { return diskon; }
    public int getBayar() { return bayar; }
    public int getKembalian() { return kembalian; }
    public List<DetailPenjualan> getDetail() { return detail; }
}
