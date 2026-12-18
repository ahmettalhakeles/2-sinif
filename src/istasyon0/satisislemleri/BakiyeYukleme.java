package istasyon0.satisislemleri;

import java.util.Date;

import istasyon0.hatalar.GecersizKayit;

/** Bir yakıt kartına yapılan bakiye yüklemesini işlem geçmişinde temsil eder. */
public class BakiyeYukleme extends Islem {
    private final String kartNo;

    /** Kart numarası, tarih ve yüklenen tutarla bakiye işlemi oluşturur. */
    public BakiyeYukleme(String no, Date tarih, double tutar, String kartNo) {
        super(no, tarih, tutar, "Bakiye yükleme");
        if (kartNo == null || kartNo.isBlank()) {
            throw new GecersizKayit("Kart numarası boş olamaz.");
        }
        this.kartNo = kartNo;
    }

    /** Yüklemenin yapıldığı kart numarasını verir. */
    public String getKartNo() {
        return kartNo;
    }

    /** İşlemin raporlarda kullanılacak tür adını verir. */
    @Override
    public String islemTuru() {
        return "Bakiye yükleme";
    }

    /** Yüklemenin bağlı olduğu kartı işlem ayrıntısı olarak verir. */
    @Override
    public String ekBilgi() {
        return "Kart " + kartNo;
    }

    /** Bakiye yüklemesini ortak işlem bilgileriyle gösterir. */
    @Override
    public String toString() {
        return super.toString();
    }
}
