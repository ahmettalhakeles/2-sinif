package akaryakitistasyonu.hatalar;

/** Depodaki yakit yetersiz oldugunda firlatilan checked exception. */
public class StokYetersizException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Hata mesajiyla yeni stok hatasi olusturur. */
    public StokYetersizException(String mesaj) {
        super(mesaj);
    }
}
