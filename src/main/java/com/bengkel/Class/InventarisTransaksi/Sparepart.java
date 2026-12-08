package com.bengkel.Class.InventarisTransaksi;

import com.bengkel.Enums.TipeSparepart;

public class Sparepart {
    private int id;
    private TipeSparepart tipe;
    private double hargaBeli;
    private double hargaJual;
    private int stok;

    public Sparepart(int id, TipeSparepart tipe, double hargaBeli, double hargaJual, int stok) {
        this.id = id;
        this.tipe = tipe;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
    }

    public int getId() {
        return id;
    }

    public double getHargaBeli() {
        return hargaBeli;
    }

    public double getHargaJual() {
        return hargaJual;
    }

    public TipeSparepart getTipe() {
        return tipe;
    }

    public int getStok() {
        return stok;
    }
}
