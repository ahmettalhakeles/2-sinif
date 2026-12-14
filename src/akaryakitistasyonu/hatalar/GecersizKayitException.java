package akaryakitistasyonu.hatalar;

/** Gecersiz alan veya istek geldiginde kullanilan unchecked exception. */
public class GecersizKayitException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Hata mesajiyla yeni dogrulama hatasi olusturur. */
    public GecersizKayitException(String mesaj) {
        super(mesaj);
    }
}
