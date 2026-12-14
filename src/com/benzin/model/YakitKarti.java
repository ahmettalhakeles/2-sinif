package com.benzin.model;

import com.benzin.exception.GecersizKayitException;
import com.benzin.exception.YetersizBakiyeException;

/** Musterinin yakit aliminda kullandigi bakiye kartidir. */
public class YakitKarti implements Odenebilir {
    private String kartNo;
    private double bakiye;

    /** Kart numarasi ve bakiyesini olusturur. */
    public YakitKarti(String kartNo, double bakiye) {
        setKartNo(kartNo);
        setBakiye(bakiye);
    }
    /** Kart numarasini dogrular. */ public void setKartNo(String no) { if(no==null || no.trim().isEmpty()) throw new GecersizKayitException("Kart numarasi bos olamaz."); this.kartNo=no.trim(); }
    /** Kart numarasini verir. */ public String getKartNo() { return kartNo; }
    /** Bakiyeyi sifir veya ustu olarak gunceller. */ public void setBakiye(double bakiye) { if(!Double.isFinite(bakiye)||bakiye<0) throw new GecersizKayitException("Bakiye negatif olamaz."); this.bakiye=bakiye; }
    /** Bakiye miktarini verir. */ public double getBakiye() { return bakiye; }
    /** Odeme oncesi bakiyeyi yeterlilik acisindan kontrol eder. */ @Override public boolean odemeYap(double tutar) {
        if (tutar <= 0 || bakiye < tutar) throw new YetersizBakiyeException("Kart bakiyesi yetersiz.");
        bakiye -= tutar;
        return true;
    }
    /** Mevcut bakiyeyi verir. */ @Override public double bakiyeGetir() { return bakiye; }
    /** Karta pozitif tutarda bakiye ekler. */ @Override public void bakiyeYukle(double tutar) { if(tutar<=0) throw new GecersizKayitException("Yukleme tutari pozitif olmali."); bakiye+=tutar; }
    @Override public boolean equals(Object o) { return o instanceof YakitKarti k && kartNo.equals(k.kartNo); }
    @Override public int hashCode() { return kartNo.hashCode(); }
}
