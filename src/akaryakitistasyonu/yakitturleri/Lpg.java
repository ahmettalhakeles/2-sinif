package akaryakitistasyonu.yakitturleri;

/** LPG yakiti icin somut urun sinifi. */
public class Lpg extends Yakit {
    /** LPG urununu varsayilan degerlerle olusturur. */
    public Lpg(double fiyat, double stok) { super('L', fiyat, stok); }
    /** LPG ürününü belirtilen depo kapasitesiyle oluşturur. */
    public Lpg(double fiyat,double stok,double kapasite) { super('L',fiyat,stok,kapasite); }
    /** Kullanıcıya gösterilecek yakıt adını verir. */
    @Override public String urunAdi() { return "LPG"; }
    /** Veri dosyasındaki yakıt türünü verir. */
    @Override public String kayitTuru() { return "LPG"; }
    /** LPG nesnesini kendi tür adıyla gösterir. */
    @Override public String toString() { return super.toString() + " [otogaz]"; }
}
