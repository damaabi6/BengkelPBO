package com.bengkel.Class.KendaraanPelanggan;

public class Pelanggan {
    private String id;
    private String nama;
    private boolean member;

    public Pelanggan(String id, String nama, boolean member) {
        this.id = id;
        this.nama = nama;
        this.member = member;
    }

    public String getId() {return id;}

    public String getNama() {return nama;}

    public boolean isMember() {return member;}
}
