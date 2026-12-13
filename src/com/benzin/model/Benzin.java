package com.benzin.model;

/** Benzin yakiti icin somut urun sinifi. */
public class Benzin extends Yakit {
    /** Benzin urununu varsayilan degerlerle olusturur. */
    public Benzin(double fiyat, double stok) { super(fiyat, stok); }
    /** Urun adini verir. */ @Override public String urunAdi() { return "Benzin"; }
}
