package istasyon0.hatalar;

public class YetersizBakiye extends RuntimeException {
    private static final long serialVersionUID = 1L;

    // bakiye hatası oluşturur
    public YetersizBakiye(String mesaj) {
        super(mesaj);
    }
}
