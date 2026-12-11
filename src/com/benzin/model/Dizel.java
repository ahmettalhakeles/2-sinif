package com.benzin.model;

/** Dizel yakiti icin somut urun sinifi. */
public class Dizel extends Yakit {
    /** Dizel urununu varsayilan degerlerle olusturur. */
    public Dizel(double fiyat, double stok) { super("DIZEL", fiyat, stok, 30000); }
    /** Urun adini verir. */@Override public String urunAdi() { return "Dizel"; }
}
