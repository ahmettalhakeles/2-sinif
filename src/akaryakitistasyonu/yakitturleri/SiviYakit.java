package akaryakitistasyonu.yakitturleri;
/** Benzin ve dizel icin ortak sivi yakit sinifi. */
public abstract class SiviYakit extends Yakit implements Comparable<Yakit> {
    /** Varsayılan depo kapasitesiyle sıvı yakıt oluşturur. */
    protected SiviYakit(char kod, double fiyat, double stok){super(kod,fiyat,stok);}
    /** Belirtilen depo kapasitesiyle sıvı yakıt oluşturur. */
    protected SiviYakit(char kod, double fiyat, double stok,double kapasite){super(kod,fiyat,stok,kapasite);}

    /** Sıvı yakıt gösterimini ortak yakıt bilgileriyle verir. */
    @Override
    public String toString() {
        return super.toString() + " [sıvı yakıt]";
    }
}
