package akaryakitistasyonu.uyeislemleri;

import akaryakitistasyonu.hatalar.GecersizKayitException;
import akaryakitistasyonu.hatalar.YetersizBakiyeException;

/** Üyenin bakiye yükleyip yakıt alırken kullandığı karttır. */
public class YakitKarti implements Odenebilir {
    private String kartNo;
    private double bakiye;
    private final String uyeNo;
    private boolean aktif;

    public YakitKarti(String kartNo, double bakiye) {
        this(kartNo, kartNo, bakiye);
    }

    /** Kartı sahibiyle eşleştirip açılış bakiyesiyle oluşturur. */
    public YakitKarti(String kartNo, String uyeNo, double bakiye) {
        setKartNo(kartNo);
        if (uyeNo == null || uyeNo.isBlank()) {
            throw new GecersizKayitException("Kart sahibi numarası boş olamaz.");
        }
        this.uyeNo = uyeNo;
        this.aktif = true;
        setBakiye(bakiye);
    }

    /** Kart numarasını geçerli ve boş olmayan değerle değiştirir. */
    public final void setKartNo(String kartNo) {
        if (kartNo == null || kartNo.trim().isEmpty()) {
            throw new GecersizKayitException("Kart numarası boş olamaz.");
        }
        this.kartNo = kartNo.trim();
    }

    /** Kart numarasını verir. */
    public String getKartNo() {
        return kartNo;
    }

    /** Kart sahibinin kullanıcı numarasını verir; ilişki değişmezdir. */
    public String getUyeNo() {
        return uyeNo;
    }

    /** Kartın kullanıma açık olup olmadığını verir. */
    public boolean isAktif() {
        return aktif;
    }

    /** Kartın kullanım durumunu değiştirir. */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    /** Kartın güncel bakiyesini doğrulayarak ayarlar. */
    public final void setBakiye(double bakiye) {
        if (!Double.isFinite(bakiye) || bakiye < 0) {
            throw new GecersizKayitException("Bakiye negatif veya geçersiz olamaz.");
        }
        this.bakiye = bakiye;
    }

    /** Kullanılabilir kart bakiyesini verir. */
    public double getBakiye() {
        return bakiye;
    }

    /** Bakiye yeterliyse ve kart aktifse ödemeyi bakiyeden düşer. */
    @Override
    public boolean odemeYap(double tutar) {
        if (!aktif) {
            throw new GecersizKayitException("Pasif kartla ödeme yapılamaz.");
        }
        if (!Double.isFinite(tutar) || tutar <= 0 || bakiye < tutar) {
            throw new YetersizBakiyeException("Kart bakiyesi yetersiz.");
        }
        bakiye -= tutar;
        return true;
    }

    /** Ödenebilir arayüzü üzerinden bakiyeyi bildirir. */
    @Override
    public double bakiyeGetir() {
        return bakiye;
    }

    /** Ödenebilir arayüzü üzerinden karta bakiye yükler. */
    @Override
    public void bakiyeYukle(double tutar) {
        if (!aktif) {
            throw new GecersizKayitException("Pasif karta bakiye yüklenemez.");
        }
        if (!Double.isFinite(tutar) || tutar <= 0) {
            throw new GecersizKayitException("Yükleme tutarı pozitif olmalı.");
        }
        bakiye += tutar;
    }

    /** Kartları değişmez kart numarasına göre eşit sayar. */
    @Override
    public boolean equals(Object nesne) {
        if (this == nesne) {
            return true;
        }
        if (!(nesne instanceof YakitKarti kart)) {
            return false;
        }
        return kartNo.equals(kart.kartNo);
    }

    /** equals ile uyumlu kart numarası tabanlı karma değer verir. */
    @Override
    public int hashCode() {
        return kartNo.hashCode();
    }

    /** Kartı, bakiye dışında hassas bilgi göstermeden özetler. */
    @Override
    public String toString() {
        return "Kart " + kartNo + " (üye " + uyeNo + ") - "
                + (aktif ? "aktif" : "pasif") + ", bakiye " + bakiye + " TL";
    }
}
