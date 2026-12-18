package istasyon0.uyeislemleri;

public interface Odenebilir {
    // bakiye ile ödeme yapar
    boolean odemeYap(double tutar);
    // kullanılabilir bakiyeyi verir
    double bakiyeGetir();
    // bakiyeye para ekler
    void bakiyeYukle(double tutar);
}
