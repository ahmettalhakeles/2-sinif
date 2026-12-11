package com.benzin.model;

/** Benzin yakiti icin somut urun sinifi. */
public class Benzin extends Yakit implements Comparable<Benzin> {
    /** Benzin urununu varsayilan degerlerle olusturur. */
    public Benzin(double fiyat, double stok) { super("BENZIN", fiyat, stok, 30000); }
    /** Urun adini verir. */ @Override public String urunAdi() { return "Benzin"; }
    /** Benzin nesnelerini litre fiyatina gore karsilastirir. */ @Override public int compareTo(Benzin diger) { return Double.compare(getLitreFiyati(), diger.getLitreFiyati()); }
}
