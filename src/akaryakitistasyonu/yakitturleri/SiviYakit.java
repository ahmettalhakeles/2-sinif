package akaryakitistasyonu.yakitturleri;
/** Benzin ve dizel icin ortak sivi yakit sinifi. */
public abstract class SiviYakit extends Yakit {
    protected SiviYakit(double fiyat,double stok){super(fiyat,stok);}
    protected SiviYakit(double fiyat,double stok,double kapasite){super(fiyat,stok,kapasite);}
}
