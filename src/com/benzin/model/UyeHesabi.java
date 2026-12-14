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

    public boolean parolaDogruMu(String girilenParola) {
        return girilenParola != null && parola.equals(girilenParola);
    }

    public String getKullaniciNo() { return kullaniciNo; }
    public String getAdSoyad() { return adSoyad; }
    public String getTelefon() { return telefon; }
    public String parolaGetir() { return parola; }
}
