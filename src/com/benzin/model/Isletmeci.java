package com.benzin.model;

/** Istasyon ayarlarini ve raporlarini yoneten kullanici roludur. */
public class Isletmeci extends Kullanici {
    private String istasyonKodu;
    private String vardiya;
    private int yetkiSeviyesi;
    private boolean fiyatDegistirebilir;

    /** Isletmeci alanlarini olusturur. */
    public Isletmeci(String no, String ad, String tel, String istasyonKodu) {
        super(no, ad, tel, true);
        this.istasyonKodu = istasyonKodu;
        this.vardiya = "Gunduz";
        setYetkiSeviyesi(1);
        this.fiyatDegistirebilir = true;
    }
    /** Isletmeci rol adini verir. */ @Override public String rolAdi() { return rolEtiketi("Isletmeci"); }
    /** Isletmeci menu basligini verir. */ @Override public String menuBasligi() { return "Stok, fiyat ve satis raporu"; }
    /** Aktif ve fiyat yetkili isletmeci ayarlari degistirebilir. */ @Override public boolean islemYetkisiVar() { return isAktif() && fiyatDegistirebilir; }
    /** Istasyon kodunu verir. */ public String getIstasyonKodu() { return istasyonKodu; }
    /** Istasyon kodunu gunceller. */ public void setIstasyonKodu(String kod) { this.istasyonKodu = kod; }
    /** Vardiyayi verir. */ public String getVardiya() { return vardiya; }
    /** Vardiyayi gunceller. */ public void setVardiya(String vardiya) { this.vardiya = vardiya; }
    /** Yetki seviyesini verir. */ public int getYetkiSeviyesi() { return yetkiSeviyesi; }
    /** Yetki seviyesini 1-5 araliginda gunceller. */ public void setYetkiSeviyesi(int seviye) {
        if (seviye < 1 || seviye > 5) throw new IllegalArgumentException("Yetki seviyesi 1 ile 5 arasinda olmali.");
        this.yetkiSeviyesi = seviye;
    }
    /** Fiyat degistirme yetkisini verir. */ public boolean isFiyatDegistirebilir() { return fiyatDegistirebilir; }
    /** Fiyat degistirme yetkisini ayarlar. */ public void setFiyatDegistirebilir(boolean izin) { this.fiyatDegistirebilir = izin; }
    /** Istasyon kodunu kullanici ozetine ekler. */ @Override public String toString() { return super.toString() + ", Istasyon: " + istasyonKodu; }
}
