package com.benzin.model;

/** Istasyonda satilan yakit turlerini tanimlar. */
public enum YakitTuru {
    BENZIN("Benzin"), DIZEL("Dizel"), LPG("LPG");

    private final String gorunenAd;

    /** Yakit turunun ekranda gorunecek adini saklar. */
    YakitTuru(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    /** Yakit turunun Turkce gorunen adini verir. */
    public String getGorunenAd() {
        return gorunenAd;
    }

    /** Metni yakit turune cevirir; harf buyuklugunu onemsemez. */
    public static YakitTuru metindenBul(String metin) {
        String aranan = metin.trim().toUpperCase().replace("İ", "I");
        for (YakitTuru tur : values()) {
            if (tur.name().equals(aranan) || tur.gorunenAd.equalsIgnoreCase(metin.trim())) {
                return tur;
            }
        }
        throw new IllegalArgumentException("Bilinmeyen yakit turu: " + metin);
    }
}
