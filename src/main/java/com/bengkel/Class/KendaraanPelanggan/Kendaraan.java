package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Inventaris.Sparepart;

import java.util.ArrayList;
import java.util.List;

public abstract class Kendaraan {
    private String id;
    private String pemilikId;
    private String mekanikId;
    private String tahun;
    private String model;
    private String merk;

    protected Kendaraan(String id, String pemilikId, String mekanikId, String tahun, String model, String merk) {
        this.id = id;
        this.pemilikId = pemilikId;
        this.mekanikId = mekanikId;
        this.tahun = tahun;
        this.model = model;
        this.merk = merk;
    }

    public String getId() {return id;}

    public String getPemilikId() { return pemilikId; }

    public String getMekanikId() {return mekanikId;}

    public String getTahun() {return tahun;}

    public String getModel() {return model;}

    public String getMerk() {return merk;}


    public abstract String jenis();
}
