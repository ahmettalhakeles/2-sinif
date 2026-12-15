package akaryakitistasyonu.yakitturleri;

/** Benzin yakiti icin somut urun sinifi. */
public class Benzin extends SiviYakit {
    /** Benzin urununu varsayilan degerlerle olusturur. */
    public Benzin(double fiyat, double stok) { super('B', fiyat, stok); }
    /** Benzin ürününü belirtilen depo kapasitesiyle oluşturur. */
    public Benzin(double fiyat,double stok,double kapasite) { super('B',fiyat,stok,kapasite); }
    /** Kullanıcıya gösterilecek yakıt adını verir. */
    @Override public String urunAdi() { return "Benzin"; }
    /** Veri dosyasındaki yakıt türünü verir. */
    @Override public String kayitTuru() { return "BENZIN"; }
    /** Benzin nesnesini kendi tür adıyla gösterir. */
    @Override public String toString() { return super.toString() + " [kurşunsuz]"; }
}
