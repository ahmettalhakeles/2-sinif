package akaryakitistasyonu.hatalar;

/** Kart bakiyesi yakit bedelini karsilamadiginda firlatilir. */
public class YetersizBakiyeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Hata mesajiyla yeni bakiye hatasi olusturur. */
    public YetersizBakiyeException(String mesaj) {
        super(mesaj);
    }
}
