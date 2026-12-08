package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Enums.StatusKendaraan;

public abstract class Kendaraan {
    private String id;
    private String pemilikId;
    private String mekanikId;
    private String tahun;
    private String model;
    private String merk;
    private StatusKendaraan status;

    protected Kendaraan(String id, String pemilikId, String mekanikId, String tahun, String model, String merk, StatusKendaraan status) {
        this.id = id;
        this.pemilikId = pemilikId;
        this.mekanikId = mekanikId;
        this.tahun = tahun;
        this.model = model;
        this.merk = merk;
        this.status = status;
    }

    public String getId() {return id;}

    public String getPemilikId() { return pemilikId; }

    public String getMekanikId() {return mekanikId;}

    public String getTahun() {return tahun;}

    public String getModel() {return model;}

    public String getMerk() {return merk;}

    public StatusKendaraan getStatus() {return status;}

    public abstract String jenis();

    public abstract double biayaServis(Sparepart[] spareParts, Boolean member);
}
