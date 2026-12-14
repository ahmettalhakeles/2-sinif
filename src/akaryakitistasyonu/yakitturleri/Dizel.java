package akaryakitistasyonu.yakitturleri;

/** Dizel yakiti icin somut urun sinifi. */
public class Dizel extends SiviYakit {
    /** Dizel urununu varsayilan degerlerle olusturur. */
    public Dizel(double fiyat, double stok) { super(fiyat, stok); }
    public Dizel(double fiyat,double stok,double kapasite) { super(fiyat,stok,kapasite); }
    @Override public String urunAdi() { return "Dizel"; }
    @Override public String kayitTuru() { return "DIZEL"; }
}
