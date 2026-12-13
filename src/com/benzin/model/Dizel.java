package com.benzin.model;

/** Dizel yakiti icin somut urun sinifi. */
public class Dizel extends Yakit {
    /** Dizel urununu varsayilan degerlerle olusturur. */
    public Dizel(double fiyat, double stok) { super(fiyat, stok); }
    /** Urun adini verir. */@Override public String urunAdi() { return "Dizel"; }
}
