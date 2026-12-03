package com.benzin.exception;

/** Kart bakiyesi yakit bedelini karsilamadiginda firlatilir. */
public class YetersizBakiyeException extends RuntimeException {
    /** Hata mesajiyla yeni bakiye hatasi olusturur. */
    public YetersizBakiyeException(String mesaj) {
        super(mesaj);
    }
}
