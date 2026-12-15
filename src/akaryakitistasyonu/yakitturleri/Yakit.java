package akaryakitistasyonu.yakitturleri;

import akaryakitistasyonu.hatalar.GecersizKayitException;

/** Yakıt türlerinin fiyat ve stok bilgilerini ortak yerde tutar. */
public abstract class Yakit implements StokTakipEdilebilir, Comparable<Yakit> {
    private final char yakitKodu;
    private double litreFiyati;
    private double stokLitresi;
    private double depoKapasitesi;

    /** Yakıt kodu, fiyat ve stokla varsayılan kapasitede yakıt kurar. */
    protected Yakit(char yakitKodu, double fiyat, double stok) {
        this(yakitKodu, fiyat, stok, Math.max(stok, 5000));
    }

    /** Yakıt kodu, fiyat, stok ve kapasiteyle yakıt kurar. */
    protected Yakit(char yakitKodu, double fiyat, double stok, double kapasite) {
        if (yakitKodu < 'A' || yakitKodu > 'Z') {
            throw new GecersizKayitException("Yakıt kodu büyük harf olmalıdır.");
        }
        this.yakitKodu = yakitKodu;
        setLitreFiyati(fiyat);
        setStokLitresi(stok);
        setDepoKapasitesi(kapasite);
    }

    /** Yakıtın kullanıcıya gösterilen adını verir. */
    public abstract String urunAdi();

    /** Yakıtın veri dosyalarında kullanılan tür kodunu verir. */
    public abstract String kayitTuru();

    /** Yakıtın tek harfli sabit kodunu verir. */
    public char getYakitKodu() {
        return yakitKodu;
    }

    /** Deponun azami kapasitesini litre olarak verir. */
    public double getDepoKapasitesi() {
        return depoKapasitesi;
    }

    /** Depo kapasitesini stok miktarını aşmayacak biçimde ayarlar. */
    public final void setDepoKapasitesi(double kapasite) {
        if (!Double.isFinite(kapasite) || kapasite <= 0 || kapasite < stokLitresi) {
            throw new GecersizKayitException("Depo kapasitesi pozitif olmalı ve stoktan az olamaz.");
        }
        depoKapasitesi = kapasite;
    }

    /** Güncel litre fiyatını verir. */
    public double getLitreFiyati() {
        return litreFiyati;
    }

    /** Litre fiyatını geçerli aralıkta ayarlar. */
    public final void setLitreFiyati(double fiyat) {
        if (!Double.isFinite(fiyat) || fiyat <= 0 || fiyat > 10000) {
            throw new GecersizKayitException("Fiyat 0 ile 10000 TL arasında olmalı.");
        }
        litreFiyati = fiyat;
    }

    /** Mevcut stok miktarını litre olarak verir. */
    @Override
    public double getStokLitresi() {
        return stokLitresi;
    }

    /** Stok miktarını geçerli kapasite aralığında ayarlar. */
    public final void setStokLitresi(double stok) {
        if (!Double.isFinite(stok) || stok < 0) {
            throw new GecersizKayitException("Stok negatif veya geçersiz olamaz.");
        }
        if (stok > depoKapasitesi && depoKapasitesi > 0) {
            throw new GecersizKayitException("Stok depo kapasitesini aşamaz.");
        }
        stokLitresi = stok;
    }

    /** Satış sonrası depodaki yakıt miktarını azaltır. */
    @Override
    public void stokDus(double litre) {
        if (!Double.isFinite(litre) || litre <= 0 || litre > stokLitresi) {
            throw new GecersizKayitException("Stoktan düşülecek miktar geçersiz.");
        }
        stokLitresi -= litre;
    }

    /** Teslim edilen yakıt miktarını depoya ekler. */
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

    /** Yakıt türünü kod, fiyat ve stok bilgisiyle gösterir. */
    @Override
    public String toString() {
        return urunAdi() + " (" + yakitKodu + ") - " + litreFiyati + " TL/L, stok " + stokLitresi + " L";
    }

    /** Yakıt türlerini doğal olarak litre fiyatına göre sıralar. */
    @Override
    public int compareTo(Yakit diger) {
        int fiyatKarsilastirma = Double.compare(litreFiyati, diger.litreFiyati);
        return fiyatKarsilastirma != 0
                ? fiyatKarsilastirma
                : Character.compare(yakitKodu, diger.yakitKodu);
    }
}
