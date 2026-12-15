package akaryakitistasyonu.dosya;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Tarih ve tutarlari konsolda okunabilir bicimde gosterir. */
public final class Formatlayici {
    public static final String PARA_BIRIMI = "TL";
    private static final String TARIH_FORMATI = "EEE MMM dd HH:mm:ss yyyy";
    /** Yardimci sinifin nesne olarak kurulmasini engeller. */
    private Formatlayici() { }
    /** Tutarı iki ondalık ve Türkçe ondalık ayıracıyla verir. */
    public static String para(double tutar) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%.2f %s", tutar, PARA_BIRIMI);
    }

    /** Tarihi Türkçe gün ve ay adlarıyla, saat dilimi metni olmadan verir. */
    public static String tarih(Date tarih) {
        return new SimpleDateFormat(TARIH_FORMATI, Locale.forLanguageTag("tr-TR")).format(tarih);
    }

    /** Litre miktarını iki ondalıkla verir. */
    public static String litre(double miktar) {
        return String.format(Locale.forLanguageTag("tr-TR"), "%.2f L", miktar);
    }
}
