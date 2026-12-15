package akaryakitistasyonu.satisislemleri;

import akaryakitistasyonu.dosya.Formatlayici;
import akaryakitistasyonu.hatalar.GecersizKayitException;
import java.util.Date;

/** Istasyon finans hareketlerinin ortak alanlarini tutan soyut sinif. */
public abstract class Islem implements Comparable<Islem> {
    private final String islemNo;
    private final Date tarih;
    private final double tutar;
    private final String aciklama;
    /** Islem numarasi, tarih ve tutari olusturur. */
    protected Islem(String no, Date tarih, double tutar, String aciklama) {
        if (no == null || no.isBlank() || tarih == null || aciklama == null || aciklama.isBlank()) {
            throw new GecersizKayitException("İşlem numarası, tarihi ve açıklaması boş olamaz.");
        }
        if (!Double.isFinite(tutar) || tutar < 0) {
            throw new GecersizKayitException("İşlem tutarı negatif veya geçersiz olamaz.");
        }
        this.islemNo=no; this.tarih=new Date(tarih.getTime()); this.tutar=tutar; this.aciklama=aciklama;
    }
    /** İşlem türünün gösterim adını verir. */
    public abstract String islemTuru();
    /** İşleme özgü ek bilgiyi verir. */
    public abstract String ekBilgi();

    /** Değişmez işlem numarasını verir. */
    public String getIslemNo() { return islemNo; }
    /** İşlem tarihinin değiştirilmemiş bir kopyasını verir. */
    public Date getTarih() { return new Date(tarih.getTime()); }
    /** İşlem tutarını verir. */
    public double getTutar() { return tutar; }
    /** İşlem açıklamasını verir; işlem açıklaması kayıt oluşturulduktan sonra değişmez. */
    public String getAciklama() { return aciklama; }
    /** Alt sınıfların ortak işlem bilgilerini yeniden kullanmasını sağlar. */
    protected final String temelIslemBilgisi() {
        return islemNo + " " + Formatlayici.tarih(tarih) + " " + aciklama + " " + tutar + " TL";
    }
    /** İşlemleri tarihe göre doğal olarak sıralar. */
    @Override public int compareTo(Islem diger) { return tarih.compareTo(diger.tarih); }
    @Override
    public String toString() {
        return temelIslemBilgisi() + " " + ekBilgi();
    }
}
