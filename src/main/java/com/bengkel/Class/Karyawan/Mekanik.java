package com.bengkel.Class.Karyawan;

import com.bengkel.Enums.StatusMekanik;

public class Mekanik {
    private String id;
    private String nama;
    private StatusMekanik status;

    public Mekanik(String id, String nama, StatusMekanik status) {
        this.id = id;
        this.nama = nama;
        this.status = status;
    }

    public String getId() {return id;}

    public String getNama() {return nama;}


    public StatusMekanik getStatus() {return status;}
}
