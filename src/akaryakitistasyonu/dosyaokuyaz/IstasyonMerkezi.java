package akaryakitistasyonu.dosyaokuyaz;

import akaryakitistasyonu.hatalar.StokYetersizException;
import akaryakitistasyonu.hatalar.YetersizBakiyeException;
import akaryakitistasyonu.yakitturleri.Benzin;
import akaryakitistasyonu.satisislemleri.Depo;
import akaryakitistasyonu.yakitturleri.Dizel;
import akaryakitistasyonu.yakitturleri.Lpg;
import akaryakitistasyonu.satisislemleri.Satis;
import akaryakitistasyonu.uyeislemleri.UyeHesabi;
import akaryakitistasyonu.yakitturleri.Yakit;
import akaryakitistasyonu.uyeislemleri.YakitKarti;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

/** İstasyon verilerini ve satış işlemlerini yönetir. */
public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakıt İstasyonu";
    private static final String VERI_DOSYASI = "data" + File.separator + "istasyon.txt";
    private static final String ORNEK_DOSYA = "src" + File.separator
            + "akaryakitistasyonu" + File.separator + "dosya" + File.separator
            + "istasyon-ornek.txt";

    private static IstasyonMerkezi instance;

    private final Map<String, Yakit> yakitlar = new LinkedHashMap<>();
    private final Map<String, UyeHesabi> uyeler = new HashMap<>();
    private final Set<YakitKarti> kartlar = new HashSet<>();
    private final Depo<Satis> satisDeposu = new Depo<>();

    private IstasyonMerkezi() {
        dosyayiYukle();
    }

    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) {
            instance = new IstasyonMerkezi();
        }
        return instance;
    }

    private void dosyayiYukle() {
        File veriDosyasi = new File(VERI_DOSYASI);
        if (!veriDosyasi.exists()) {
            ornekDosyadanKopyala(veriDosyasi);
        }

        try (Scanner okuyucu = new Scanner(veriDosyasi)) {
            int satirNo = 0;
            while (okuyucu.hasNextLine()) {
                String satir = okuyucu.nextLine();
                satirNo++;
                if (satir.isBlank()) {
                    continue;
                }

                try {
                    kaydiOku(satir.split("\\|", -1));
                } catch (RuntimeException hata) {
                    throw new IllegalStateException(
                            "istasyon.txt dosyasının " + satirNo + ". satırı hatalı: "
                                    + hata.getMessage(), hata);
                }
            }
        } catch (FileNotFoundException hata) {
            throw new IllegalStateException("Veri dosyası okunamadı.", hata);
        }

        if (yakitlar.isEmpty()) {
            throw new IllegalStateException("Dosyada yakıt kaydı yok.");
        }
    }

    private void ornekDosyadanKopyala(File veriDosyasi) {
        File klasor = veriDosyasi.getParentFile();
        if (klasor != null && !klasor.exists() && !klasor.mkdirs()) {
            throw new IllegalStateException("Veri klasörü oluşturulamadı.");
        }

        try (Scanner okuyucu = new Scanner(new File(ORNEK_DOSYA));
             BufferedWriter yazici = new BufferedWriter(new FileWriter(veriDosyasi))) {
            while (okuyucu.hasNextLine()) {
                yazici.write(okuyucu.nextLine());
                yazici.newLine();
            }
        } catch (IOException hata) {
            throw new IllegalStateException("Örnek veri dosyası kopyalanamadı: "
                    + hata.getMessage(), hata);
        }
    }

    private void kaydiOku(String[] alanlar) {
        switch (alanlar[0]) {
            case "YAKIT" -> yakitKaydiniOku(alanlar);
            case "UYE" -> uyeKaydiniOku(alanlar);
            case "SATIS" -> satisKaydiniOku(alanlar);
            default -> throw new IllegalArgumentException(
                    "Bilinmeyen kayıt türü: " + alanlar[0]);
        }
    }

    private void yakitKaydiniOku(String[] alanlar) {
        if (alanlar.length != 5) {
            throw new IllegalArgumentException("YAKIT kaydında 5 alan olmalı.");
        }

        String tur = alanlar[1];
        double fiyat = Double.parseDouble(alanlar[2]);
        double stok = Double.parseDouble(alanlar[3]);
        double kapasite = Double.parseDouble(alanlar[4]);
        yakitlar.put(tur, yakitOlustur(tur, fiyat, stok, kapasite));
    }

    private void uyeKaydiniOku(String[] alanlar) {
        if (alanlar.length != 7) {
            throw new IllegalArgumentException("UYE kaydında 7 alan olmalı.");
        }

        String uyeNo = alanlar[1];
        String adSoyad = alanlar[2] + " " + alanlar[3];
        String telefon = alanlar[4];
        double bakiye = Double.parseDouble(alanlar[5]);
        String parola = alanlar[6];

        kartlar.add(new YakitKarti(uyeNo, bakiye));
        uyeler.put(uyeNo, new UyeHesabi(uyeNo, adSoyad, telefon, parola));
    }

    private void satisKaydiniOku(String[] alanlar) {
        if (alanlar.length != 8) {
            throw new IllegalArgumentException("SATIS kaydında 8 alan olmalı.");
        }

        String islemNo = alanlar[1];
        Date tarih = new Date(Long.parseLong(alanlar[2]));
        String plaka = alanlar[3];
        String yakitTuru = alanlar[4];
        double litre = Double.parseDouble(alanlar[5]);
        double litreFiyati = Double.parseDouble(alanlar[6]);
        String kartNo = alanlar[7];

        satisDeposu.ekle(new Satis(islemNo, tarih, plaka, yakitTuru,
                litre, litreFiyati, kartNo));
    }

    private Yakit yakitOlustur(String tur, double fiyat, double stok, double kapasite) {
        return switch (tur) {
            case "BENZIN" -> new Benzin(fiyat, stok, kapasite);
            case "DIZEL" -> new Dizel(fiyat, stok, kapasite);
            case "LPG" -> new Lpg(fiyat, stok, kapasite);
            default -> throw new IllegalArgumentException("Bilinmeyen yakıt: " + tur);
        };
    }

    private void kaydet() {
        File klasor = new File("data");
        if (!klasor.exists() && !klasor.mkdirs()) {
            throw new IllegalStateException("Veri klasörü oluşturulamadı.");
        }

        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(VERI_DOSYASI))) {
            for (Yakit yakit : yakitlar.values()) {
                yazici.write("YAKIT|" + yakit.kayitTuru() + "|" + yakit.getLitreFiyati()
                        + "|" + yakit.getStokLitresi() + "|" + yakit.getDepoKapasitesi());
                yazici.newLine();
            }

            for (UyeHesabi uye : uyeler.values()) {
                YakitKarti kart = kartBul(uye.getKullaniciNo());
                String[] adSoyad = uye.getAdSoyad().split(" ", 2);
                yazici.write("UYE|" + uye.getKullaniciNo() + "|" + alan(adSoyad[0])
                        + "|" + alan(adSoyad.length > 1 ? adSoyad[1] : "")
                        + "|" + alan(uye.getTelefon()) + "|" + kart.getBakiye()
                        + "|" + alan(uye.parolaGetir()));
                yazici.newLine();
            }

            for (Satis satis : satisDeposu.listele()) {
                yazici.write("SATIS|" + satis.getIslemNo() + "|" + satis.getTarih().getTime()
                        + "|" + alan(satis.getPlaka()) + "|" + satis.getYakitTuru()
                        + "|" + satis.getLitre() + "|" + satis.getLitreFiyati()
                        + "|" + satis.getKartNo());
                yazici.newLine();
            }
        } catch (IOException hata) {
            throw new IllegalStateException("Veriler dosyaya kaydedilemedi: "
                    + hata.getMessage(), hata);
        }
    }

    private String alan(String deger) {
        if (deger.contains("|") || deger.contains("\n") || deger.contains("\r")) {
            throw new IllegalArgumentException("Alanlarda | işareti veya satır sonu kullanılamaz.");
        }
        return deger;
    }

    public String istasyonAdi() {
        return ISTASYON_ADI;
    }

    public YakitKarti kartBul(String kartNo) {
        if (kartNo == null) {
            return null;
        }
        for (YakitKarti kart : kartlar) {
            if (kart.getKartNo().equals(kartNo)) {
                return kart;
            }
        }
        return null;
    }

    public UyeHesabi uyeDogrula(String telefon, String parola) {
        if (telefon == null) {
            return null;
        }
        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(telefon.trim()) && uye.parolaDogruMu(parola)) {
                return uye;
            }
        }
        return null;
    }

    public UyeHesabi yeniUyeOlustur(String ad, String soyad, String telefon, String parola) {
        String temizAd = alan(ad.trim());
        String temizSoyad = alan(soyad.trim());
        String temizTelefon = alan(telefon.trim());
        String temizParola = alan(parola);

        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(temizTelefon)) {
                throw new IllegalArgumentException("Bu telefon numarasıyla üyelik zaten var.");
            }
        }

        String uyeNo = yeniUyeNumarasi();
        UyeHesabi uye = new UyeHesabi(uyeNo, temizAd + " " + temizSoyad,
                temizTelefon, temizParola);
        uyeler.put(uyeNo, uye);
        kartlar.add(new YakitKarti(uyeNo, 0));
        kaydet();
        return uye;
    }

    private String yeniUyeNumarasi() {
        long enBuyukNo = 1000;
        for (String uyeNo : uyeler.keySet()) {
            try {
                enBuyukNo = Math.max(enBuyukNo, Long.parseLong(uyeNo));
            } catch (NumberFormatException hata) {
                // Sayısal olmayan eski numara varsa yeni numara üretiminde atlanır.
            }
        }
        return String.valueOf(enBuyukNo + 1);
    }

    public YakitKarti uyeKartiGetir(UyeHesabi uye) {
        if (uye == null) {
            return null;
        }
        return kartBul(uye.getKullaniciNo());
    }

    public void bakiyeYukle(String kartNo, double tutar) {
        YakitKarti kart = kartBul(kartNo);
        if (kart == null) {
            throw new IllegalArgumentException("Kart bulunamadı.");
        }
        kart.bakiyeYukle(tutar);
        kaydet();
    }

    public Yakit yakitBul(String tur) {
        if (tur == null) {
            return null;
        }
        return yakitlar.get(tur.toUpperCase(Locale.ROOT));
    }

    public List<Yakit> yakitlariGetir() {
        return new ArrayList<>(yakitlar.values());
    }

    public List<Satis> satislariGetir() {
        return satisDeposu.listele();
    }

    public List<UyeHesabi> uyeHesaplariniGetir() {
        return new ArrayList<>(uyeler.values());
    }

    public Satis satisBaslat(String kartNo, String plaka, String tur, double litre)
            throws StokYetersizException {
        YakitKarti kart = kartBul(kartNo);
        if (kart == null) {
            throw new IllegalArgumentException("Kart bulunamadı.");
        }

        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakıt türü bulunamadı.");
        }

        String gecerliPlaka = plakaKontrolEt(plaka);
        if (!Double.isFinite(litre) || litre <= 0 || litre > 45) {
            throw new IllegalArgumentException("Alınacak yakıt 0 ile 45 litre arasında olmalı.");
        }
        if (yakit.getStokLitresi() < litre) {
            throw new StokYetersizException("İstasyonda yeterli yakıt yok.");
        }

        double tutar = paraYuvarla(litre * yakit.getLitreFiyati());
        if (kart.getBakiye() < tutar) {
            throw new YetersizBakiyeException("Kart bakiyesi yetersiz.");
        }

        kart.odemeYap(tutar);
        yakit.stokDus(litre);
        String fisNo = String.valueOf(satisDeposu.listele().size() + 1);
        Satis satis = new Satis(fisNo, new Date(),
                gecerliPlaka, tur.toUpperCase(Locale.ROOT), litre,
                yakit.getLitreFiyati(), kartNo);
        satisDeposu.ekle(satis);
        kaydet();
        return satis;
    }

    public String plakaKontrolEt(String plaka) {
        if (plaka == null || plaka.isBlank()) {
            throw new IllegalArgumentException("Plaka boş olamaz.");
        }
        return plaka.trim().toUpperCase(Locale.forLanguageTag("tr-TR"));
    }

    public void fiyatGuncelle(String tur, double yeniFiyat) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakıt türü bulunamadı.");
        }
        yakit.setLitreFiyati(yeniFiyat);
        kaydet();
    }

    public void stokEkle(String tur, double litre) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) {
            throw new IllegalArgumentException("Yakıt türü bulunamadı.");
        }
        yakit.stokEkle(litre);
        kaydet();
    }

    public static double paraYuvarla(double tutar) {
        return Math.round(tutar * 100) / 100.0;
    }
}
