package com.benzin.model;

import com.benzin.exception.GecersizKayitException;
import com.benzin.exception.YetersizBakiyeException;
import java.util.Date;
import java.util.Objects;

/** Musterinin yakit aliminda kullandigi bakiye kartidir. */
public class YakitKarti implements Odenebilir, Comparable<YakitKarti> {
    private String kartNo;
    private String kartSahibi;
    private double bakiye;
    private boolean aktif;
    private Date olusturmaTarihi;

    /** Kart alanlarini olusturur. */
    public YakitKarti(String kartNo, String kartSahibi, double bakiye, boolean aktif, Date tarih) {
        setKartNo(kartNo);
        setKartSahibi(kartSahibi);
        setBakiye(bakiye);
        this.aktif=aktif;
        this.olusturmaTarihi=tarih;
    }
    /** Kisa kurucu; aktif karti bugunun tarihiyle olusturur. */
    public YakitKarti(String kartNo, String kartSahibi, double bakiye) {
        this(kartNo, kartSahibi, bakiye, true, new Date());
    }
    /** Kart numarasini dogrular. */ public void setKartNo(String no) { if(no==null || no.trim().isEmpty()) throw new GecersizKayitException("Kart numarasi bos olamaz."); this.kartNo=no.trim(); }
    /** Kart numarasini verir. */ public String getKartNo() { return kartNo; }
    /** Kart sahibini dogrular. */ public void setKartSahibi(String ad) { if(ad==null || ad.trim().isEmpty()) throw new GecersizKayitException("Kart sahibi bos olamaz."); this.kartSahibi=ad.trim(); }
    /** Kart sahibini verir. */ public String getKartSahibi() { return kartSahibi; }
    /** Bakiyeyi sifir veya ustu olarak gunceller. */ public void setBakiye(double bakiye) { if(!Double.isFinite(bakiye)||bakiye<0) throw new GecersizKayitException("Bakiye negatif olamaz."); this.bakiye=bakiye; }
    /** Bakiye miktarini verir. */ public double getBakiye() { return bakiye; }
    /** Aktiflik durumunu verir. */ public boolean isAktif() { return aktif; }
    /** Aktiflik durumunu gunceller. */ public void setAktif(boolean aktif) { this.aktif=aktif; }
    /** Kartin acilis tarihini verir. */ public Date getOlusturmaTarihi() { return olusturmaTarihi; }
    /** Kartin acilis tarihini gunceller. */ public void setOlusturmaTarihi(Date tarih) { if(tarih==null) throw new GecersizKayitException("Tarih bos olamaz."); this.olusturmaTarihi=tarih; }
    /** Odeme oncesi bakiyeyi yeterlilik acisindan kontrol eder. */ @Override public boolean odemeYap(double tutar) {
        if (!aktif) throw new GecersizKayitException("Kart aktif degil.");
        if (tutar <= 0 || bakiye < tutar) throw new YetersizBakiyeException("Kart bakiyesi yetersiz.");
        bakiye -= tutar;
        return true;
    }
    /** Plakaya gore tahmini tutar hesaplayip odeme yapar. */
    public boolean odemeYap(double litre, double litreFiyati) { return odemeYap(litre * litreFiyati); }
    /** Mevcut bakiyeyi verir. */ @Override public double bakiyeGetir() { return bakiye; }
    /** Karta pozitif tutarda bakiye ekler. */ @Override public void bakiyeYukle(double tutar) { if(tutar<=0) throw new GecersizKayitException("Yukleme tutari pozitif olmali."); bakiye+=tutar; }
    /** Kartlari kart numarasina gore eslestirir. */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof YakitKarti)) return false;
        YakitKarti kart = (YakitKarti) o;
        return kartNo.equals(kart.kartNo);
    }
    /** HashSet ve Map anahtari icin kart numarasindan hash uretir. */ @Override public int hashCode() { return Objects.hash(kartNo); }
    /** Kartlari bakiye miktarina gore dogal siralar. */ @Override public int compareTo(YakitKarti diger) { return Double.compare(bakiye, diger.bakiye); }
    /** Kartin kisa ozetini verir. */ @Override public String toString() { return kartNo + " - " + kartSahibi + ", Bakiye: " + bakiye + " TL"; }
}
