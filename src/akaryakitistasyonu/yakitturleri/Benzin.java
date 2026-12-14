package akaryakitistasyonu.yakitturleri;

/** Benzin yakiti icin somut urun sinifi. */
public class Benzin extends SiviYakit {
    /** Benzin urununu varsayilan degerlerle olusturur. */
    public Benzin(double fiyat, double stok) { super(fiyat, stok); }
    public Benzin(double fiyat,double stok,double kapasite) { super(fiyat,stok,kapasite); }
    @Override public String urunAdi() { return "Benzin"; }
    @Override public String kayitTuru() { return "BENZIN"; }
}
