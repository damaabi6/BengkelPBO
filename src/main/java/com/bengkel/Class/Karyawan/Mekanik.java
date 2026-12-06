package com.bengkel.Class.Karyawan;

import com.bengkel.Enums.StatusMekanik;

public class Mekanik {
    private String id;
    private String nama;
    private String assignedKendaraanId;
    private StatusMekanik status;

    public Mekanik(String id, String nama, String kendaraanID, StatusMekanik status) {
        this.id = id;
        this.nama = nama;
        this.assignedKendaraanId = kendaraanID;
        this.status = status;
    }

    public String getId() {return id;}

    public String getNama() {return nama;}

    public String getAssignedKendaraanId() {return assignedKendaraanId;}

    public StatusMekanik getStatus() {return status;}
}
