package com.benzin.model;

import java.util.Date;

/** Tamamlanmis bir yakit alim kaydidir. */
public class Satis extends Islem {
    private final String plaka;
    private final String yakitTuru;
    private final double litre;
    private final double litreFiyati;
    private final String kartNo;
    /** Satisin tutarini litre ve birim fiyatindan hesaplayarak kurar. */
    public Satis(String no, Date tarih, String plaka, String tur, double litre, double fiyat, String kartNo) {
        super(no, tarih, litre*fiyat); this.plaka=plaka; this.yakitTuru=tur; this.litre=litre; this.litreFiyati=fiyat; this.kartNo=kartNo;
    }
    /** Islem turunu verir. */ @Override public String islemTuru() { return "Yakit satisi"; }
    /** Plakayi verir. */ public String getPlaka() { return plaka; }
    /** Yakit turunu verir. */ public String getYakitTuru() { return yakitTuru; }
    /** Alinan litreyi verir. */ public double getLitre() { return litre; }
    /** Birim fiyatini verir. */ public double getLitreFiyati() { return litreFiyati; }
    /** Kart numarasini verir. */ public String getKartNo() { return kartNo; }
    /** Satis kaydini ayrintili verir. */ @Override public String toString() { return super.toString() + " / " + plaka + " / " + yakitTuru + " / " + litre + " L"; }
}
