package com.benzin.model;

import com.benzin.exception.GecersizKayitException;

/** Istasyon sistemindeki rollerin ortak bilgilerini tutan soyut sinif. */
public abstract class Kullanici {
    private String kullaniciNo;
    private String adSoyad;
    private String telefon;

    /** Temel kullanici alanlarini olusturur. */
    public Kullanici(String kullaniciNo, String adSoyad, String telefon) {
        setKullaniciNo(kullaniciNo);
        setAdSoyad(adSoyad);
        setTelefon(telefon);
    }

    /** Kullanici bilgilerini kisa metin olarak verir. */
    public String temelBilgi() {
        return kullaniciNo + " - " + adSoyad;
    }

    /** Kayit numarasini dogrulayip gunceller. */
    public void setKullaniciNo(String kullaniciNo) {
        if (kullaniciNo == null || kullaniciNo.trim().isEmpty()) throw new GecersizKayitException("Kullanici numarasi bos olamaz.");
        this.kullaniciNo = kullaniciNo.trim();
    }
    /** Kayit numarasini verir. */
    public String getKullaniciNo() { return kullaniciNo; }
    /** Adi dogrulayip gunceller. */
    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().length() < 2) throw new GecersizKayitException("Ad soyad en az iki karakter olmali.");
        this.adSoyad = adSoyad.trim();
    }
    /** Ad soyadi verir. */
    public String getAdSoyad() { return adSoyad; }
    /** Telefonu dogrulayip gunceller. */
    public void setTelefon(String telefon) {
        if (telefon == null || telefon.trim().isEmpty()) throw new GecersizKayitException("Telefon bos olamaz.");
        this.telefon = telefon.trim();
    }
    /** Telefonu verir. */
    public String getTelefon() { return telefon; }
    /** Kullanici numarasi, adi ve telefonunu verir. */
    @Override
    public String toString() { return temelBilgi() + ", Telefon: " + telefon; }
}
