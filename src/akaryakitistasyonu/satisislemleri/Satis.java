package akaryakitistasyonu.satisislemleri;

import java.util.Date;

/** Tamamlanmis bir yakit alim kaydidir. */
public class Satis extends Islem {
    private final String plaka;
    private final String yakitTuru;
    private final double litre;
    private final double litreFiyati;
    private final String kartNo;
    /** Satisin tutarini litre ve birim fiyatindan hesaplayarak kurar. */
    public Satis(String no, Date tarih, String plaka, String tur, double litre, double fiyat, String kartNo) {
        super(no, tarih, litre*fiyat); this.plaka=plaka; this.yakitTuru=tur; this.litre=litre; this.litreFiyati=fiyat; this.kartNo=kartNo;
    }
    @Override public String islemTuru() { return "Yakıt satışı"; }
    @Override public String ekBilgi() { return plaka + " / " + yakitTuru + " / " + litre + " L"; }

    public String getPlaka() { return plaka; }
    public String getYakitTuru() { return yakitTuru; }
    public double getLitre() { return litre; }
    public double getLitreFiyati() { return litreFiyati; }
    public String getKartNo() { return kartNo; }
}
