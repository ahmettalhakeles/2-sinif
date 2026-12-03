package com.benzin.service;

import com.benzin.model.Yakit;

/** Runnable arayuzuyle yakit stoklarini periyodik kontrol eder. */
public class StokIzleyici implements Runnable {
    private final IstasyonMerkezi merkez;
    private final int tekrarSayisi;
    /** Kontrol edilecek merkez ve tur sayisini alir. */
    public StokIzleyici(IstasyonMerkezi merkez, int tekrarSayisi) { this.merkez=merkez; this.tekrarSayisi=tekrarSayisi; }
    /** Stok kontrolunu kisitli sayida yapip kesintiyi duzgun yonetir. */
    @Override public void run() {
        for (int tur=0; tur<tekrarSayisi; tur++) {
            for (Yakit yakit : merkez.yakitlariGetir()) {
                if (yakit.getStokLitresi() < 500) System.out.println("Dusuk stok uyarisi: " + yakit.urunAdi());
            }
            try { Thread.sleep(40); }
            catch (InterruptedException hata) { Thread.currentThread().interrupt(); break; }
        }
    }
}
