package istasyon0.yakitlar;

public abstract class SiviYakit extends Yakit implements Comparable<Yakit> {
    // varsayılan kapasiteyle sıvı yakıt oluşturur
    protected SiviYakit(char kod, double fiyat, double stok) { super(kod, fiyat, stok); }

    // kapasite bilgisiyle sıvı yakıt oluşturur
    protected SiviYakit(char kod, double fiyat, double stok, double kapasite) { super(kod, fiyat, stok, kapasite); }

    // sıvı yakıt bilgisini gösterir
    @Override public String toString() { return super.toString() + " [sıvı yakıt]"; }
}
