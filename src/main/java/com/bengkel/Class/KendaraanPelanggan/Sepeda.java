package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.MasterData.DataInventaris;

public class Sepeda extends Kendaraan {
    private final double DISKON_MEMBER = 0.1;
    private final double BIAYA_JASA = 15000;

    public Sepeda(String id, String pemilikId, String mekanikId, String tahun, String model, String merk, StatusKendaraan status) {
        super(id, pemilikId, mekanikId, tahun, model, merk, status);
    }
    @Override 
    public String jenis() {
        return JenisKendaraan.Sepeda;
    }

    @Override
    public double biayaServis(Sparepart[] spareParts, Boolean member) {
        double multDiskon = 1.0 - (member ? DISKON_MEMBER : 0);
        double biayaSparepart = 0;
        for (Sparepart sp : spareParts) {
            biayaSparepart += sp.getHargaJual();
        }
        double biayaJasa = BIAYA_JASA * spareParts.length;
        return (biayaSparepart + biayaJasa) * multDiskon;
    }

}