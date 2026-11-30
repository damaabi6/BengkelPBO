package com.bengkel.Class.Karyawan;

import com.bengkel.Enums.StatusMekanik;

public class Mekanik {
    private String mekanikID;
    private String nama;
    private String assignedKendaraanId;
    private StatusMekanik status;

    public Mekanik(String id, String nama, String kendaraanID, StatusMekanik status) {
        this.mekanikID = id;
        this.nama = nama;
        this.assignedKendaraanId = kendaraanID;
        this.status = status;
    }

    public String getMekanikID() {return mekanikID;}

    public String getNama() {return nama;}

    public String getAssignedKendaraanId() {return assignedKendaraanId;}

    public StatusMekanik getStatus() {return status;}
}
