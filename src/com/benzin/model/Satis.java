package com.benzin.model;

import java.util.Date;

/** Tamamlanmis bir yakit alim kaydidir. */
public class Satis extends Islem {
    private String plaka;
    private String yakitTuru;
    private double litre;
    private double litreFiyati;
    private String kartNo;
    /** Satisin tutarini litre ve birim fiyatindan hesaplayarak kurar. */
    public Satis(String no, Date tarih, String plaka, String tur, double litre, double fiyat, String kartNo) {
        super(no, tarih, litre*fiyat, "Yakit satisi"); this.plaka=plaka; this.yakitTuru=tur; this.litre=litre; this.litreFiyati=fiyat; this.kartNo=kartNo;
    }
    /** Kolay demo kurucusu otomatik numara ve simdiki zamani kullanir. */
    public Satis(String plaka, String tur, double litre, double fiyat, String kartNo) {
        this("DEMO-" + new Date().getTime(), new Date(), plaka, tur, litre, fiyat, kartNo);
    }
    /** Islem turunu verir. */ @Override public String islemTuru() { return "Yakit satisi"; }
    /** Islem aciklamasini verir. */ @Override public String islemAciklamasi() { return getAciklama(); }
    /** Plakayi verir. */ public String getPlaka() { return plaka; }
    /** Plakayi gunceller. */ public void setPlaka(String p) { if(p==null||p.trim().isEmpty()) throw new IllegalArgumentException("Plaka bos olamaz."); this.plaka=p; }
    /** Yakit turunu verir. */ public String getYakitTuru() { return yakitTuru; }
    /** Yakit turunu gunceller. */ public void setYakitTuru(String t) { if(t==null) throw new IllegalArgumentException("Yakit turu secilmeli."); this.yakitTuru=t; }
    /** Alinan litreyi verir. */ public double getLitre() { return litre; }
    /** Litre miktarini gunceller. */ public void setLitre(double l) { if(l<=0) throw new IllegalArgumentException("Litre pozitif olmali."); this.litre=l; }
    /** Birim fiyatini verir. */ public double getLitreFiyati() { return litreFiyati; }
    /** Birim fiyatini gunceller. */ public void setLitreFiyati(double f) { if(f<=0) throw new IllegalArgumentException("Fiyat pozitif olmali."); this.litreFiyati=f; }
    /** Kart numarasini verir. */ public String getKartNo() { return kartNo; }
    /** Kart numarasini gunceller. */ public void setKartNo(String k) { this.kartNo=k; }
    /** Satis kaydini ayrintili verir. */ @Override public String toString() { return super.toString() + " / " + plaka + " / " + yakitTuru + " / " + litre + " L"; }
}
