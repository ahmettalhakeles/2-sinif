package akaryakitistasyonu.yakitturleri;

/** Stok bilgisini yonetmek icin gereken davranislari tanimlar. */
public interface StokTakipEdilebilir {
    /** Mevcut stok miktarini verir. */
    double getStokLitresi();
    /** Stoktan miktar dusurur. */
    void stokDus(double litre);
    /** Depoya miktar ekler. */
    void stokEkle(double litre);
}
