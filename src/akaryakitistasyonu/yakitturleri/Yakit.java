package akaryakitistasyonu.yakitturleri;

import akaryakitistasyonu.hatalar.GecersizKayitException;

/** Yakıt türlerinin fiyat ve stok bilgilerini ortak yerde tutar. */
public abstract class Yakit implements StokTakipEdilebilir {
    private double litreFiyati;
    private double stokLitresi;
    private double depoKapasitesi;

    protected Yakit(double fiyat, double stok) {
        this(fiyat, stok, Math.max(stok, 5000));
    }

    protected Yakit(double fiyat, double stok, double kapasite) {
        setLitreFiyati(fiyat);
        setStokLitresi(stok);
        setDepoKapasitesi(kapasite);
    }

    public abstract String urunAdi();

    public abstract String kayitTuru();

    public double getDepoKapasitesi() {
        return depoKapasitesi;
    }

    public final void setDepoKapasitesi(double kapasite) {
        if (!Double.isFinite(kapasite) || kapasite <= 0 || kapasite < stokLitresi) {
            throw new GecersizKayitException("Depo kapasitesi pozitif olmalı ve stoktan az olamaz.");
        }
        depoKapasitesi = kapasite;
    }

    public double getLitreFiyati() {
        return litreFiyati;
    }

    public final void setLitreFiyati(double fiyat) {
        if (!Double.isFinite(fiyat) || fiyat <= 0 || fiyat > 10000) {
            throw new GecersizKayitException("Fiyat 0 ile 10000 TL arasında olmalı.");
        }
        litreFiyati = fiyat;
    }

    @Override
    public double getStokLitresi() {
        return stokLitresi;
    }

    public final void setStokLitresi(double stok) {
        if (!Double.isFinite(stok) || stok < 0) {
            throw new GecersizKayitException("Stok negatif veya geçersiz olamaz.");
        }
        if (stok > depoKapasitesi && depoKapasitesi > 0) {
            throw new GecersizKayitException("Stok depo kapasitesini aşamaz.");
        }
        stokLitresi = stok;
    }

    @Override
    public void stokDus(double litre) {
        if (!Double.isFinite(litre) || litre <= 0 || litre > stokLitresi) {
            throw new GecersizKayitException("Stoktan düşülecek miktar geçersiz.");
        }
        stokLitresi -= litre;
    }

    @Override
    public void stokEkle(double litre) {
        if (!Double.isFinite(litre) || litre <= 0) {
            throw new GecersizKayitException("Eklenecek miktar pozitif olmalı.");
        }
        if (stokLitresi + litre > depoKapasitesi) {
            throw new GecersizKayitException("Depo kapasitesi aşılıyor.");
        }
        stokLitresi += litre;
    }

    @Override
    public String toString() {
        return urunAdi() + " - " + litreFiyati + " TL/L, stok " + stokLitresi + " L";
    }
}
