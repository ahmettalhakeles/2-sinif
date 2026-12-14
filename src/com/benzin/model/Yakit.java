package com.benzin.model;

import com.benzin.exception.GecersizKayitException;

/** Yakit turlerinin ortak fiyat ve stok bilgilerini tutan soyut sinif. */
public abstract class Yakit implements StokTakipEdilebilir {
    private double litreFiyati;
    private double stokLitresi;
    private double depoKapasitesi;

    /** Yakit fiyat ve stok bilgilerini kurar. */
    protected Yakit(double fiyat, double stok) {
        this(fiyat, stok, Math.max(stok, 5000));
    }
    protected Yakit(double fiyat, double stok, double kapasite) {
        setLitreFiyati(fiyat);
        setStokLitresi(stok);
        setDepoKapasitesi(kapasite);
    }
    /** Turun ekranda gorunecek adini verir. */
    public abstract String urunAdi();
    public String kayitTuru() { return urunAdi().toUpperCase(java.util.Locale.ROOT); }
    public double getDepoKapasitesi() { return depoKapasitesi; }
    public void setDepoKapasitesi(double kapasite) { if(kapasite < stokLitresi || kapasite <= 0) throw new GecersizKayitException("Kapasite stoktan buyuk olmali."); depoKapasitesi=kapasite; }
    /** Ayni paket icindeki urun siniflarina temel stok metnini verir. */
    String temelStokBilgisi() { return getLitreFiyati() + " TL/L, stok " + getStokLitresi() + " L"; }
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
    /** Stoktan guvenli bicimde litre dusurur. */ @Override public void stokDus(double litre) {
        if (litre <= 0 || litre > stokLitresi) throw new GecersizKayitException("Stok dusum miktari gecersiz.");
        stokLitresi -= litre;
    }
    /** Depoya pozitif miktarda yakit ekler. */ @Override public void stokEkle(double litre) {
        if (litre <= 0) throw new GecersizKayitException("Eklenecek miktar pozitif olmali.");
        if (stokLitresi + litre > depoKapasitesi) throw new GecersizKayitException("Depo kapasitesi asiliyor.");
        stokLitresi += litre;
    }
    /** Yakit bilgilerini verir. */ @Override public String toString() { return urunAdi() + " - " + temelStokBilgisi(); }
}
