package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Bermesin;
import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.MasterData.DataInventaris;

public class Motor extends Kendaraan implements Bermesin {
    private final double HITUNGAN_CC = 50;
    private final double DISKON_MEMBER = 0.15;
    private int cc;

    public Motor(String id, String pemilikId, String mekanikId, String tahun, String model, String merk, StatusKendaraan status, int cc) {
        super(id, pemilikId, mekanikId, tahun, model, merk, status);
        this.cc = cc;
    }

    @Override 
    public String jenis() {
        return JenisKendaraan.Motor;
    }

    @Override
    public int CCMesin() { return cc; }

    @Override
    public double biayaServis(Sparepart[] spareParts, Boolean member) {
        double multDiskon = 1.0 - (member ? DISKON_MEMBER : 0);
        double biayaSparepart = 0;
        for (Sparepart sp : spareParts) {
            biayaSparepart += sp.getHargaJual();
        }
        double biayaJasa = HITUNGAN_CC * cc;
        return (biayaSparepart + biayaJasa) * multDiskon;
    }
}