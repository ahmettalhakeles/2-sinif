package com.benzin.model;

/** Musteri hiyerarsisinin ucuncu seviyesinde ornek rol. */
public class BireyselMusteri extends Musteri {
    private String kimlikSonDort;
    private String indirimGrubu;
    private int puan;
    private boolean izinliBildirim;

    /** Bireysel musteri alanlarini olusturur. */
    public BireyselMusteri(String no, String ad, String tel, String kart, String plaka) {
        super(no, ad, tel, true, kart, plaka, "demo@ornek.com", 0);
        this.kimlikSonDort = "0000";
        this.indirimGrubu = "Standart";
        this.puan = 0;
        this.izinliBildirim = false;
    }
    /** Musteri davranisini koruyup bireysel rol bilgisini ekler. */
    @Override public String rolAdi() { return super.rolAdi() + " / Bireysel"; }
    /** Kimlik bilgisinin son dort hanesini verir. */ public String getKimlikSonDort() { return kimlikSonDort; }
    /** Son dort haneyi dogrulayip saklar. */ public void setKimlikSonDort(String deger) {
        if (deger == null || deger.length() != 4) throw new IllegalArgumentException("Son dort hane girilmeli.");
        this.kimlikSonDort = deger;
    }
    /** Indirim grubunu verir. */ public String getIndirimGrubu() { return indirimGrubu; }
    /** Indirim grubunu gunceller. */ public void setIndirimGrubu(String deger) { this.indirimGrubu = deger; }
    /** Puan sayisini verir. */ public int getPuan() { return puan; }
    /** Puan sayisini gunceller. */ public void setPuan(int puan) { if (puan < 0) throw new IllegalArgumentException("Puan negatif olamaz."); this.puan = puan; }
    /** Bildirim iznini verir. */ public boolean isIzinliBildirim() { return izinliBildirim; }
    /** Bildirim iznini gunceller. */ public void setIzinliBildirim(boolean izin) { this.izinliBildirim = izin; }
    /** Bireysel rolu temel musteri bilgisine ekler. */ @Override public String toString() { return super.toString() + ", Puan: " + puan; }
}
