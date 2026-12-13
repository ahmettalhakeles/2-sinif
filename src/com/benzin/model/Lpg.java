package com.benzin.model;

/** LPG yakiti icin somut urun sinifi. */
public class Lpg extends Yakit {
    /** LPG urununu varsayilan degerlerle olusturur. */
    public Lpg(double fiyat, double stok) { super(fiyat, stok); }
    /** Urun adini verir. */ @Override public String urunAdi() { return "LPG"; }
}
