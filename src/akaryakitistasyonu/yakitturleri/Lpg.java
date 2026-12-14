package akaryakitistasyonu.yakitturleri;

/** LPG yakiti icin somut urun sinifi. */
public class Lpg extends Yakit {
    /** LPG urununu varsayilan degerlerle olusturur. */
    public Lpg(double fiyat, double stok) { super(fiyat, stok); }
    public Lpg(double fiyat,double stok,double kapasite) { super(fiyat,stok,kapasite); }
    @Override public String urunAdi() { return "LPG"; }
    @Override public String kayitTuru() { return "LPG"; }
}
