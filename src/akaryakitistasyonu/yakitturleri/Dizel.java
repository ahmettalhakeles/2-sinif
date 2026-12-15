package akaryakitistasyonu.yakitturleri;

/** Dizel yakiti icin somut urun sinifi. */
public class Dizel extends SiviYakit {
    /** Dizel urununu varsayilan degerlerle olusturur. */
    public Dizel(double fiyat, double stok) { super('D', fiyat, stok); }
    /** Dizel ürününü belirtilen depo kapasitesiyle oluşturur. */
    public Dizel(double fiyat,double stok,double kapasite) { super('D',fiyat,stok,kapasite); }
    /** Kullanıcıya gösterilecek yakıt adını verir. */
    @Override public String urunAdi() { return "Dizel"; }
    /** Veri dosyasındaki yakıt türünü verir. */
    @Override public String kayitTuru() { return "DIZEL"; }
    /** Dizel nesnesini kendi tür adıyla gösterir. */
    @Override public String toString() { return super.toString() + " [motorin]"; }
}
