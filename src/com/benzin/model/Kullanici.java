package com.benzin.model;

import com.benzin.exception.GecersizKayitException;

/** Istasyon sistemindeki rollerin ortak bilgilerini tutan soyut sinif. */
public abstract class Kullanici {
    private String kullaniciNo;
    private String adSoyad;
    private String telefon;
    private boolean aktif;

    /** Temel kullanici alanlarini olusturur. */
    public Kullanici(String kullaniciNo, String adSoyad, String telefon, boolean aktif) {
        setKullaniciNo(kullaniciNo);
        setAdSoyad(adSoyad);
        setTelefon(telefon);
        this.aktif = aktif;
    }

    /** Rol adini alt siniflardan alir. */
    public abstract String rolAdi();
    /** Menu basligini alt siniftan alir. */
    public abstract String menuBasligi();
    /** Verilen islem icin rol yetkisini alt siniftan alir. */
    public abstract boolean islemYetkisiVar();

    /** Alt siniflarin rol ciktisina kullanici numarasini ekler. */
    protected String rolEtiketi(String rol) { return "[" + kullaniciNo + "] " + rol; }

    /** Kullanici bilgilerini kisa metin olarak verir. */
    public String temelBilgi() {
        return kullaniciNo + " - " + adSoyad + " (" + rolAdi() + ")";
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
    /** Aktiflik durumunu verir. */
    public boolean isAktif() { return aktif; }
    /** Aktiflik durumunu gunceller. */
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    /** Alt sinifin rolunu da iceren kullanici satiri verir. */
    @Override
    public String toString() { return temelBilgi() + ", Telefon: " + telefon + ", Aktif: " + aktif; }
}
