package com.benzin.service;

/** Gunluk rapor ozetini ana akistan ayri Thread uzerinde yazar. */
public class RaporThread extends Thread {
    private final IstasyonMerkezi merkez;
    /** Rapor isini merkez servise baglar. */
    public RaporThread(IstasyonMerkezi merkez) { this.merkez = merkez; }
    /** Rapor uretilirken satis listesini tutarli kopya olarak okur. */
    @Override public void run() {
        System.out.println("Arka plan raporu: " + merkez.getToplamSatisSayisi() + " satis kaydi incelendi.");
    }
}
