package akaryakitistasyonu.uyeislemleri;

/** Bakiye ile odeme yapabilen kart davranisini tanimlar. */
public interface Odenebilir {
    /** Odeme tutarinin karsilanip karsilanmadigini bildirir. */
    boolean odemeYap(double tutar);
    /** Kullanilabilir bakiyeyi verir. */
    double bakiyeGetir();
    /** Bakiye yukleme davranisini tanimlar. */
    void bakiyeYukle(double tutar);
}
