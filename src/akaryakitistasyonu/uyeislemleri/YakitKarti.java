package akaryakitistasyonu.uyeislemleri;

import akaryakitistasyonu.hatalar.GecersizKayitException;
import akaryakitistasyonu.hatalar.YetersizBakiyeException;

/** Üyenin bakiye yükleyip yakıt alırken kullandığı karttır. */
public class YakitKarti implements Odenebilir {
    private String kartNo;
    private double bakiye;

    public YakitKarti(String kartNo, double bakiye) {
        setKartNo(kartNo);
        setBakiye(bakiye);
    }

    public final void setKartNo(String kartNo) {
        if (kartNo == null || kartNo.trim().isEmpty()) {
            throw new GecersizKayitException("Kart numarası boş olamaz.");
        }
        this.kartNo = kartNo.trim();
    }

    public String getKartNo() {
        return kartNo;
    }

    public final void setBakiye(double bakiye) {
        if (!Double.isFinite(bakiye) || bakiye < 0) {
            throw new GecersizKayitException("Bakiye negatif veya geçersiz olamaz.");
        }
        this.bakiye = bakiye;
    }

    public double getBakiye() {
        return bakiye;
    }

    @Override
    public boolean odemeYap(double tutar) {
        if (!Double.isFinite(tutar) || tutar <= 0 || bakiye < tutar) {
            throw new YetersizBakiyeException("Kart bakiyesi yetersiz.");
        }
        bakiye -= tutar;
        return true;
    }

    @Override
    public double bakiyeGetir() {
        return bakiye;
    }

    @Override
    public void bakiyeYukle(double tutar) {
        if (!Double.isFinite(tutar) || tutar <= 0) {
            throw new GecersizKayitException("Yükleme tutarı pozitif olmalı.");
        }
        bakiye += tutar;
    }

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

    @Override
    public int hashCode() {
        return kartNo.hashCode();
    }
}
