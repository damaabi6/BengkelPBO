package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Bermesin;
import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.MasterData.DataInventaris;

public class Mobil extends Kendaraan implements Bermesin {
    private final double HITUNGAN_CC = 150; // RP per CC
    private final int HARGA_SPAREPART_MOBIL = 2; // mobil 2 kali lipat lmao
    private final double DISKON_MEMBER = 0.2; // dalam persen (0.2 = 20%)
    private int cc;

    public Mobil(String id, String pemilikId, String mekanikId, String tahun, String model, String merk, StatusKendaraan status, int cc) {
        super(id, pemilikId, mekanikId, tahun, model, merk, status);
        this.cc = cc;
    }

    @Override
    public String jenis() {return JenisKendaraan.Mobil;}

    @Override
    public int CCMesin() { return cc; }

    @Override
    public double biayaServis(Sparepart[] spareParts, Boolean member) {
        double multDiskon = 1.0 - (member ? DISKON_MEMBER : 0);
        double biayaSparepart = 0;
        for (Sparepart sp : spareParts) {
            biayaSparepart += sp.getHargaJual();
        }
        biayaSparepart *= HARGA_SPAREPART_MOBIL;
        double biayaJasa = HITUNGAN_CC * cc;
        return (biayaSparepart + biayaJasa) * multDiskon;
    }
}