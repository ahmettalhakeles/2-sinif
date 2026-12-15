package akaryakitistasyonu.satisislemleri;

import java.util.Date;
import akaryakitistasyonu.hatalar.GecersizKayitException;

/** Tamamlanmis bir yakit alim kaydidir. */
public class Satis extends Islem {
    private final String plaka;
    private final String yakitTuru;
    private final double litre;
    private final double litreFiyati;
    private final String kartNo;
    /** Satisin tutarini litre ve birim fiyatindan hesaplayarak kurar. */
    public Satis(String no, Date tarih, String plaka, String tur, double litre, double fiyat, String kartNo) {
        super(no, tarih, litre*fiyat, "Yakıt satışı");
        if (plaka == null || tur == null || kartNo == null) {
            throw new GecersizKayitException("Satışın plaka, yakıt türü ve kart numarası boş olamaz.");
        }
        if (!Double.isFinite(litre) || litre <= 0 || !Double.isFinite(fiyat) || fiyat <= 0) {
            throw new GecersizKayitException("Satış miktarı ve litre fiyatı pozitif olmalıdır.");
        }
        this.plaka=plaka; this.yakitTuru=tur; this.litre=litre; this.litreFiyati=fiyat; this.kartNo=kartNo;
    }
    @Override public String islemTuru() { return "Yakıt satışı"; }
    @Override public String ekBilgi() { return plaka + " / " + yakitTuru + " / " + litre + " L"; }

    /** Satıştaki plaka bilgisini verir. */
    public String getPlaka() { return plaka; }
    /** Satıştaki yakıt türünü verir. */
    public String getYakitTuru() { return yakitTuru; }
    /** Satılan litre miktarını verir. */
    public double getLitre() { return litre; }
    /** Satış anındaki litre fiyatını verir. */
    public double getLitreFiyati() { return litreFiyati; }
    /** Satışın bağlı olduğu kartı verir. */
    public String getKartNo() { return kartNo; }

    /** Satış fişini ortak işlem bilgileriyle ve kart numarasıyla genişletir. */
    @Override
    public String toString() {
        return super.toString() + " / Kart: " + kartNo;
    }
}
