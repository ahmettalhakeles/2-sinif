package com.benzin.model;

import com.benzin.util.Formatlayici;
import java.util.Date;

/** Istasyon finans hareketlerinin ortak alanlarini tutan soyut sinif. */
public abstract class Islem implements Comparable<Islem> {
    private String islemNo;
    private Date tarih;
    private double tutar;
    private String aciklama;
    /** Islem numarasi, tarih, tutar ve aciklamayi olusturur. */
    protected Islem(String no, Date tarih, double tutar, String aciklama) {
        this.islemNo=no; this.tarih=tarih; this.tutar=tutar; this.aciklama=aciklama;
    }
    /** Islem turu aciklamasini verir. */ public abstract String islemTuru();
    /** Alt sinifin islem aciklamasini verir. */ public abstract String islemAciklamasi();
    /** Islem numarasini verir. */ public String getIslemNo() { return islemNo; }
    /** Islem numarasini gunceller. */ public void setIslemNo(String no) { this.islemNo=no; }
    /** Tarihi verir. */ public Date getTarih() { return tarih; }
    /** Tarihi gunceller. */ public void setTarih(Date t) { this.tarih=t; }
    /** Tutar verir. */ public double getTutar() { return tutar; }
    /** Pozitif tutari gunceller. */ public void setTutar(double tutar) { if(tutar<=0) throw new IllegalArgumentException("Tutar pozitif olmali."); this.tutar=tutar; }
    /** Aciklamayi verir. */ public String getAciklama() { return aciklama; }
    /** Aciklamayi gunceller. */ public void setAciklama(String aciklama) { this.aciklama=aciklama; }
    /** Islemleri tarihe gore dogal siralar. */ @Override public int compareTo(Islem diger) { return tarih.compareTo(diger.tarih); }
    /** Islem bilgilerini Türkçe tarih biçimiyle verir. */ @Override public String toString() { return islemNo + " " + Formatlayici.tarih(tarih) + " " + islemTuru() + " " + tutar + " TL"; }
}
