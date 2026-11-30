package com.bengkel.Class.Inventaris;

public class Sparepart {
    private String tipe;
    private double hargaBeli;
    private double hargaJual;
    private int stok;

    protected Sparepart(String tipe, double hargaBeli, double hargaJual, int stok) {
        this.tipe = tipe;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }
}
