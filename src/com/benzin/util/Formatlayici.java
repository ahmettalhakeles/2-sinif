package com.benzin.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Locale;

/** Tarih ve tutarlari konsolda okunabilir bicimde gosterir. */
public final class Formatlayici {
    public static final String PARA_BIRIMI = "TL";
    private static final String TARIH_FORMATI = "dd.MM.yyyy HH:mm";
    /** Yardimci sinifin nesne olarak kurulmasini engeller. */
    private Formatlayici() { }
    /** Tutari iki ondalik ve Turkce ondalik ayraciyla verir. */ public static String para(double tutar) { return String.format(Locale.forLanguageTag("tr-TR"), "%.2f %s", tutar, PARA_BIRIMI); }
    /** Tarihi gun.ay.yil saat:dakika biciminde verir. */ public static String tarih(Date tarih) { return new SimpleDateFormat(TARIH_FORMATI).format(tarih); }
    /** Litre miktarini iki ondalikla verir. */ public static String litre(double miktar) { return String.format(Locale.forLanguageTag("tr-TR"), "%.2f L", miktar); }
}
