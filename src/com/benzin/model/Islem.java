package com.benzin.model;

import com.benzin.util.Formatlayici;
import java.util.Date;

/** Istasyon finans hareketlerinin ortak alanlarini tutan soyut sinif. */
public abstract class Islem implements Comparable<Islem> {
    private final String islemNo;
    private final Date tarih;
    private final double tutar;
    /** Islem numarasi, tarih ve tutari olusturur. */
    protected Islem(String no, Date tarih, double tutar) {
        this.islemNo=no; this.tarih=tarih; this.tutar=tutar;
    }
    /** Islem turu aciklamasini verir. */ public abstract String islemTuru();
    /** Islem numarasini verir. */ public String getIslemNo() { return islemNo; }
    /** Tarihi verir. */ public Date getTarih() { return tarih; }
    /** Tutar verir. */ public double getTutar() { return tutar; }
    /** Islemleri tarihe gore dogal siralar. */ @Override public int compareTo(Islem diger) { return tarih.compareTo(diger.tarih); }
    /** Islem bilgilerini Türkçe tarih biçimiyle verir. */ @Override public String toString() { return islemNo + " " + Formatlayici.tarih(tarih) + " " + islemTuru() + " " + tutar + " TL"; }
}
