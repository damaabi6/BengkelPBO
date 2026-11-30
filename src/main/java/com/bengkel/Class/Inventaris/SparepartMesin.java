package com.bengkel.Class.Inventaris;

import com.bengkel.Enums.TipeSparepartMesin;
public class SparepartMesin extends Sparepart {

    public SparepartMesin(TipeSparepartMesin tipe,double hargaBeli, double hargaJual, int stok) {
        super(tipe.toString(), hargaBeli, hargaJual, stok);
    }
}
