package com.benzin.exception;

/** Depodaki yakit yetersiz oldugunda firlatilan checked exception. */
public class StokYetersizException extends Exception {
    /** Hata mesajiyla yeni stok hatasi olusturur. */
    public StokYetersizException(String mesaj) {
        super(mesaj);
    }
}
