package com.benzin.model;

import com.benzin.exception.GecersizKayitException;

/** Yakit turlerinin ortak fiyat ve stok bilgilerini tutan soyut sinif. */
public abstract class Yakit implements StokTakipEdilebilir {
    private String tur;
    private double litreFiyati;
    private double stokLitresi;
    private double depoKapasitesi;
    private boolean satista;

    /** Yakit turu, fiyat ve stok bilgilerini kurar. */
    protected Yakit(String tur, double fiyat, double stok, double depoKapasitesi) {
        this.tur = tur;
        setLitreFiyati(fiyat);
        setStokLitresi(stok);
        this.depoKapasitesi = depoKapasitesi;
        this.satista = true;
    }
    /** Turun ekranda gorunecek adini verir. */
    public abstract String urunAdi();
    /** Yakit urununun kalite bilgisini alt siniftan alir. */
    public abstract String kaliteBilgisi();
    /** Bir alimda izin verilen en kucuk litreyi verir. */
    public abstract double minimumSatisLitresi();
    /** Ayni paket icindeki urun siniflarina temel stok metnini verir. */
    String temelStokBilgisi() { return getLitreFiyati() + " TL/L, stok " + getStokLitresi() + " L"; }
    /** Yakit turunu verir. */ public String getTur() { return tur; }
    /** Yakit turunu gunceller. */ public void setTur(String tur) {
        if (tur == null || tur.trim().isEmpty()) throw new GecersizKayitException("Yakit turu bos olamaz.");
        this.tur = tur;
    }
    /** Litre fiyatini verir. */ public double getLitreFiyati() { return litreFiyati; }
    /** Litre fiyatini pozitif aralikta gunceller. */ public void setLitreFiyati(double fiyat) {
        if (!Double.isFinite(fiyat) || fiyat <= 0 || fiyat > 10000) throw new GecersizKayitException("Fiyat 0 ile 10000 TL arasinda olmali.");
        this.litreFiyati = fiyat;
    }
    /** Depodaki litre miktarini verir. */ @Override public double getStokLitresi() { return stokLitresi; }
    /** Depodaki litre miktarini dogrulayip gunceller. */ public void setStokLitresi(double stok) {
        if (!Double.isFinite(stok) || stok < 0) throw new GecersizKayitException("Stok negatif olamaz.");
        this.stokLitresi = stok;
    }
    /** Depo kapasitesini verir. */ public double getDepoKapasitesi() { return depoKapasitesi; }
    /** Depo kapasitesini pozitif olmasi kosuluyla gunceller. */ public void setDepoKapasitesi(double kapasite) {
        if (kapasite <= 0) throw new GecersizKayitException("Depo kapasitesi pozitif olmali.");
        this.depoKapasitesi = kapasite;
    }
    /** Satis durumunu verir. */ public boolean isSatista() { return satista; }
    /** Satis durumunu gunceller. */ public void setSatista(boolean satista) { this.satista = satista; }
    /** Stoktan guvenli bicimde litre dusurur. */ @Override public void stokDus(double litre) {
        if (litre <= 0 || litre > stokLitresi) throw new GecersizKayitException("Stok dusum miktari gecersiz.");
        stokLitresi -= litre;
    }
    /** Depoya pozitif miktarda yakit ekler. */ @Override public void stokEkle(double litre) {
        if (litre <= 0) throw new GecersizKayitException("Eklenecek miktar pozitif olmali.");
        stokLitresi += litre;
    }
    /** Yakit bilgilerini verir. */ @Override public String toString() { return urunAdi() + " - " + temelStokBilgisi(); }
}
