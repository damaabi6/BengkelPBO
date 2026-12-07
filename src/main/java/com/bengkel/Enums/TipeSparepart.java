package com.bengkel.Enums;

public enum TipeSparepart {
    KampasRem(1),
    Shockbreaker(2),
    Ban(3),
    Piston(4),
    Oli(5),
    Radiator(6),
    Aki(7);

    private int id;
    private TipeSparepart(int id) {
        this.id = id;
    }
    public int ID() {return id;}
}
