package akaryakitistasyonu.dosyaokuyaz;

import akaryakitistasyonu.satisislemleri.BakiyeYukleme;
import akaryakitistasyonu.satisislemleri.Islem;
import akaryakitistasyonu.satisislemleri.Satis;
import akaryakitistasyonu.yakitturleri.Yakit;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Satış, bakiye yükleme ve stok bilgilerini arka plan iş parçacıklarıyla raporlar. */
public class RaporServisi {
    private final List<String> raporSatirlari = new ArrayList<>();
    private final List<Islem> islemler;
    private final List<Yakit> yakitlar;

    /** Rapor için işlem ve yakıt görüntülerini kopyalayarak alır. */
    public RaporServisi(List<Islem> islemler, List<Yakit> yakitlar) {
        this.islemler = new ArrayList<>(islemler);
        this.yakitlar = new ArrayList<>(yakitlar);
    }

    /** Tüm işlem geçmişi ile stok özetini verir. */
    public List<String> raporla() {
        return raporla(false, 1);
    }

    /** Son yedi takvim günündeki işlemleri seçilen ölçüte göre listeler. */
    public List<String> sonYediGunRaporu(int siralama) {
        if (siralama < 1 || siralama > 3) {
            throw new IllegalArgumentException("Sıralama 1, 2 veya 3 olmalıdır.");
        }
        return raporla(true, siralama);
    }

    /** Seçilen işlem kapsamı için iki rapor iş parçacığını başlatıp sonucunu birleştirir. */
    private List<String> raporla(boolean sonYediGun, int siralama) {
        synchronized (raporSatirlari) {
            raporSatirlari.clear();
        }
        Thread islemThread = new IslemRaporu(sonYediGun, siralama);
        Thread stokThread = new Thread(new StokRaporu());

        islemThread.start();
        stokThread.start();

        try {
            islemThread.join();
            stokThread.join();
        } catch (InterruptedException hata) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Rapor hazırlanırken işlem kesildi.", hata);
        }

        synchronized (raporSatirlari) {
            raporSatirlari.sort(Comparator.comparingInt(
                    satir -> satir.startsWith("[STOK] ") ? 1 : 0));
            for (int i = 0; i < raporSatirlari.size(); i++) {
                if (raporSatirlari.get(i).startsWith("[STOK] ")) {
                    raporSatirlari.set(i, raporSatirlari.get(i).substring(7));
                }
            }
            return new ArrayList<>(raporSatirlari);
        }
    }

    /** Ortak işlem listesini tarihe göre gruplar ve finans özetini üretir. */
    private class IslemRaporu extends Thread {
        private final boolean sonYediGun;
        private final int siralama;

        /** Rapor kapsamını ve işlem sırasını belirler. */
        private IslemRaporu(boolean sonYediGun, int siralama) {
            this.sonYediGun = sonYediGun;
            this.siralama = siralama;
        }

        /** İşlemleri ve finans toplamlarını ortak rapor listesine ekler. */
        @Override
        public void run() {
            short gunAraligi = 7;
            Date baslangic = sonYediGun ? yediGunlukBaslangic(gunAraligi) : null;
            Map<String, List<Islem>> gunlukIslemler = new TreeMap<>();
            Map<Character, Integer> yakitTuruSayilari = new HashMap<>();
            double[][] toplamlar = new double[1][3];
            double toplamLitre = 0;
            int satisSayisi = 0;
            int yuklemeSayisi = 0;

            for (Islem islem : islemler) {
                if (baslangic != null && islem.getTarih().before(baslangic)) {
                    continue;
                }
                String gun = String.format("%tF", islem.getTarih());
                gunlukIslemler.computeIfAbsent(gun, anahtar -> new ArrayList<>()).add(islem);

                if (islem instanceof Satis satis) {
                    char kod = IstasyonMerkezi.yakitKoduGetir(satis.getYakitTuru());
                    yakitTuruSayilari.put(kod, yakitTuruSayilari.getOrDefault(kod, 0) + 1);
                    toplamlar[0][0]++;
                    toplamlar[0][1] += satis.getTutar();
                    toplamLitre += satis.getLitre();
                    satisSayisi++;
                } else if (islem instanceof BakiyeYukleme yukleme) {
                    toplamlar[0][2] += yukleme.getTutar();
                    yuklemeSayisi++;
                }
            }

            byte yakitTuruAdedi = (byte) Math.min(yakitTuruSayilari.size(), Byte.MAX_VALUE);
            long toplamSatisAdedi = satisSayisi;
            float ortalamaLitre = satisSayisi == 0 ? 0.0f : (float) (toplamLitre / satisSayisi);

            synchronized (raporSatirlari) {
                raporSatirlari.add(sonYediGun ? "--- SON 7 GÜN İŞLEM RAPORU ---" : "--- İŞLEM RAPORU ---");
                raporSatirlari.add("Satış sayısı: " + toplamSatisAdedi
                        + ", ciro: " + IstasyonMerkezi.paraYuvarla(toplamlar[0][1]) + " TL");
                raporSatirlari.add("Bakiye yüklemesi: " + yuklemeSayisi
                        + ", toplam " + IstasyonMerkezi.paraYuvarla(toplamlar[0][2]) + " TL");
                raporSatirlari.add("Ortalama satış miktarı: " + ortalamaLitre + " L"
                        + ", yakıt türü sayısı: " + yakitTuruAdedi);

                for (Map.Entry<Character, Integer> kayit : yakitTuruSayilari.entrySet()) {
                    raporSatirlari.add(IstasyonMerkezi.yakitTuruGetir(kayit.getKey())
                            + " satış adedi: " + kayit.getValue());
                }

                int gunIndeksi = 0;
                for (Map.Entry<String, List<Islem>> gun : gunlukIslemler.entrySet()) {
                    if (gunIndeksi % gunAraligi == 0) {
                        raporSatirlari.add("--- Hafta " + (gunIndeksi / gunAraligi + 1) + " ---");
                    }
                    gun.getValue().sort(islemSiralamasi(siralama));
                    raporSatirlari.add(gun.getKey());
                    for (Islem islem : gun.getValue()) {
                        raporSatirlari.add(islem.toString());
                    }
                    gunIndeksi++;
                }

                String[] toplamEtiketleri = {"Satış adedi", "Satış cirosu", "Bakiye yüklemesi"};
                for (int satir = 0; satir < toplamlar.length; satir++) {
                    for (int sutun = 0; sutun < toplamlar[satir].length; sutun++) {
                        String deger = sutun == 0
                                ? String.valueOf((long) toplamlar[satir][sutun])
                                : akaryakitistasyonu.dosya.Formatlayici.para(toplamlar[satir][sutun]);
                        raporSatirlari.add(toplamEtiketleri[sutun] + " toplamı: " + deger);
                    }
                }
            }
        }
    }

    /** Yakıt stoklarını ortak rapor listesine ekler. */
    private class StokRaporu implements Runnable {
        /** Yakıt stoklarını ortak rapor listesine ekler. */
        @Override
        public void run() {
            synchronized (raporSatirlari) {
                raporSatirlari.add("[STOK] --- STOK DURUMU ---");
                for (Yakit yakit : yakitlar) {
                    raporSatirlari.add("[STOK] " + yakit.urunAdi() + " kalan stok: "
                            + yakit.getStokLitresi() + " L");
                }
            }
        }
    }

    /** Son yedi takvim gününün başlangıcını gece yarısı olarak hesaplar. */
    private Date yediGunlukBaslangic(short gunAraligi) {
        Calendar takvim = Calendar.getInstance();
        takvim.set(Calendar.HOUR_OF_DAY, 0);
        takvim.set(Calendar.MINUTE, 0);
        takvim.set(Calendar.SECOND, 0);
        takvim.set(Calendar.MILLISECOND, 0);
        takvim.add(Calendar.DAY_OF_MONTH, -(gunAraligi - 1));
        return takvim.getTime();
    }

    /** İşletmecinin seçtiği sıralama ölçütüne göre işlem Comparator'ı üretir. */
    private Comparator<Islem> islemSiralamasi(int siralama) {
        return switch (siralama) {
            case 2 -> Comparator.comparingDouble(Islem::getTutar);
            case 3 -> Comparator.comparing(Islem::islemTuru);
            default -> Comparator.comparing(Islem::getTarih);
        };
    }
}
