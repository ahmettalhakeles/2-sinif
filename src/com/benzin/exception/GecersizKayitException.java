package com.benzin.exception;

/** Gecersiz alan veya istek geldiginde kullanilan unchecked exception. */
public class GecersizKayitException extends RuntimeException {
    /** Hata mesajiyla yeni dogrulama hatasi olusturur. */
    public GecersizKayitException(String mesaj) {
        super(mesaj);
    }
}
