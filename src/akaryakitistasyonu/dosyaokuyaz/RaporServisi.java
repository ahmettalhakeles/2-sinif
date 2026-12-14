package akaryakitistasyonu.dosyaokuyaz;

import akaryakitistasyonu.satisislemleri.Satis;
import akaryakitistasyonu.yakitturleri.Yakit;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Satış ve stok bilgilerini iki ayrı iş parçacığıyla raporlar. */
public class RaporServisi {
    private final List<String> raporSatirlari = new ArrayList<>();
    private final List<Satis> satislar;
    private final List<Yakit> yakitlar;

    public RaporServisi(List<Satis> satislar, List<Yakit> yakitlar) {
        this.satislar = new ArrayList<>(satislar);
        this.yakitlar = new ArrayList<>(yakitlar);
    }

    public List<String> raporla() {
        Thread satisThread = new SatisRaporu();
        Thread stokThread = new Thread(new StokRaporu());

        satisThread.start();
        stokThread.start();

        try {
            satisThread.join();
            stokThread.join();
        } catch (InterruptedException hata) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Rapor hazırlanırken işlem kesildi.", hata);
        }

        synchronized (raporSatirlari) {
            return new ArrayList<>(raporSatirlari);
        }
    }

    private class SatisRaporu extends Thread {
        @Override
        public void run() {
            Map<String, Integer> yakitTuruSayilari = new HashMap<>();
            Map<String, Double> gunlukCiro = new TreeMap<>();
            SimpleDateFormat gunFormati = new SimpleDateFormat("yyyy-MM-dd");

            for (Satis satis : satislar) {
                String yakitTuru = satis.getYakitTuru();
                yakitTuruSayilari.put(yakitTuru,
                        yakitTuruSayilari.getOrDefault(yakitTuru, 0) + 1);

                String gun = gunFormati.format(satis.getTarih());
                double oncekiCiro = gunlukCiro.getOrDefault(gun, 0.0);
                gunlukCiro.put(gun, oncekiCiro + satis.getTutar());
            }

            // Iki is parcacigi ayni rapor listesine yazdigi icin ekleme sirasinda kilit kullanilir.
            synchronized (raporSatirlari) {
                for (Map.Entry<String, Integer> kayit : yakitTuruSayilari.entrySet()) {
                    raporSatirlari.add(kayit.getKey() + " satışı: " + kayit.getValue());
                }

                for (Map.Entry<String, Double> kayit : gunlukCiro.entrySet()) {
                    raporSatirlari.add(kayit.getKey() + " toplam: " + kayit.getValue() + " TL");
                }

                // Bir satırda satış adedi ve toplam ciro tutulur.
                double[][] toplamlar = new double[1][2];
                for (Satis satis : satislar) {
                    toplamlar[0][0]++;
                    toplamlar[0][1] += satis.getTutar();
                }
                raporSatirlari.add("Toplam satış: " + toplamlar[0][0]
                        + ", ciro: " + toplamlar[0][1] + " TL");
            }
        }
    }

    private class StokRaporu implements Runnable {
        @Override
        public void run() {
            synchronized (raporSatirlari) {
                for (Yakit yakit : yakitlar) {
                    raporSatirlari.add(yakit.urunAdi() + " kalan stok: "
                            + yakit.getStokLitresi() + " L");
                }
            }
        }
    }
}
