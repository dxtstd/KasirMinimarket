package com.minimarket.kasir.model;

public class User {
    private final int id;
    private final String nama;
    private final String username;
    private final String role;
    private final boolean aktif;

    public User(int id, String nama, String username, String role, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }
}
