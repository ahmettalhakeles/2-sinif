package com.benzin.model;

/** Benzin yakiti icin somut urun sinifi. */
public class Benzin extends SiviYakit {
    /** Benzin urununu varsayilan degerlerle olusturur. */
    public Benzin(double fiyat, double stok) { super(fiyat, stok); }
    public Benzin(double fiyat,double stok,double kapasite) { super(fiyat,stok,kapasite); }
    /** Urun adini verir. */ @Override public String urunAdi() { return "Benzin"; }
}
