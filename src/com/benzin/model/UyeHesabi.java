package com.benzin.model;

/** Sisteme kayitli bir kullanicinin temel bilgilerini tutar. */
public class UyeHesabi {
    private String kullaniciNo;
    private String adSoyad;
    private String telefon;
    private String parola;

    public UyeHesabi(String kullaniciNo, String adSoyad, String telefon, String parola) {
        this.kullaniciNo = kullaniciNo;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
        this.parola = parola;
    }

    public static UyeHesabi yeni(String kullaniciNo, String adSoyad, String telefon, String parola) {
        return new UyeHesabi(kullaniciNo, adSoyad, telefon, parola);
    }

    public static UyeHesabi kayittan(String kullaniciNo, String adSoyad, String telefon, String parola) {
        return new UyeHesabi(kullaniciNo, adSoyad, telefon, parola);
    }

    public boolean parolaDogruMu(String girilenParola) {
        if (girilenParola == null) {
            return false;
        } else {
            return parola.equals(girilenParola);
        }
    }

    public String getKullaniciNo() { return kullaniciNo; }
    public String getAdSoyad() { return adSoyad; }
    public String getTelefon() { return telefon; }
    public String getParola() { return parola; }
}
