package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Bermesin;
import com.bengkel.Class.Inventaris.Sparepart;

public class Mobil extends Kendaraan implements Bermesin {
    private final static String JENIS = "Mobil";

    public Mobil(String pemilikId, String mekanikId, String tahun, String model, String merk) {
        super(pemilikId, mekanikId, tahun, model, merk);
    }

    @Override
    public String jenis() {
        return JENIS;
    }

    @Override
    public double nextServiceDate() { return 0; }
}