package com.benzin.app;

import com.benzin.service.IstasyonMerkezi;
import com.benzin.ui.KonsolArayuzu;

/** Programin giris sinifidir ve konsol arayuzunu baslatir. */
public final class Main {
    /** Giris sinifinin nesne olarak kurulmasini engeller. */
    private Main() { }
    /** Istasyon uygulamasini calistirir. */
    public static void main(String[] args) {
        IstasyonMerkezi merkez = IstasyonMerkezi.getInstance();
        new KonsolArayuzu(merkez).baslat();
    }
}
