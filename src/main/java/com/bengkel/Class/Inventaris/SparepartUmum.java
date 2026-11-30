package com.bengkel.Class.Inventaris;

import com.bengkel.Enums.TipeSparepartUmum;

public class SparepartUmum extends Sparepart {

    public SparepartUmum(TipeSparepartUmum tipe, double hargaBeli, double hargaJual, int stok) {
        super(tipe.toString(), hargaBeli, hargaJual, stok);
    }
}
