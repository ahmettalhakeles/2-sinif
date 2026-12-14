package akaryakitistasyonu.satisislemleri;

import akaryakitistasyonu.dosya.Formatlayici;
import java.util.Date;

/** Istasyon finans hareketlerinin ortak alanlarini tutan soyut sinif. */
public abstract class Islem implements Comparable<Islem> {
    private final String islemNo;
    private final Date tarih;
    private final double tutar;
    /** Islem numarasi, tarih ve tutari olusturur. */
    protected Islem(String no, Date tarih, double tutar) {
        this.islemNo=no; this.tarih=tarih; this.tutar=tutar;
    }
    public abstract String islemTuru();
    public abstract String ekBilgi();

    public String getIslemNo() { return islemNo; }
    public Date getTarih() { return tarih; }
    public double getTutar() { return tutar; }
    @Override public int compareTo(Islem diger) { return tarih.compareTo(diger.tarih); }
    @Override
    public String toString() {
        return islemNo + " " + Formatlayici.tarih(tarih) + " " + islemTuru()
                + " " + tutar + " TL " + ekBilgi();
    }
}
