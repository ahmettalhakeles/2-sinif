package istasyon0.app;

import istasyon0.dosyaokuyaz.IstasyonMerkezi;
import istasyon0.arayuz.KonsolArayuzu;

/** Programin giris sinifidir ve konsol arayuzunu baslatir. */
public final class Main {
    /** Giris sinifinin nesne olarak kurulmasini engeller. */
    private Main() { }
    /** Istasyon uygulamasini calistirir. */
    public static void main(String[] args) {
        try {
            IstasyonMerkezi merkez = IstasyonMerkezi.getInstance();
            new KonsolArayuzu(merkez).baslat();
        } catch (IllegalStateException hata) {
            System.out.println("Uygulama başlatılamadı: " + hata.getMessage());
        }
    }
}
