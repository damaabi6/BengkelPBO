package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Bermesin;
import com.bengkel.Class.Inventaris.Sparepart;

public class Mobil extends Kendaraan implements Bermesin {

    public Mobil(String id, String pemilikId, String mekanikId, String tahun, String model, String merk) {
        super(id, pemilikId, mekanikId, tahun, model, merk);
    }

    @Override
    public String jenis() {return JenisKendaraan.Mobil;}

    @Override
    public double nextServiceDate() { return 0; }
}