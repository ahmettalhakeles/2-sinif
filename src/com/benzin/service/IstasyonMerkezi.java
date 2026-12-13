package com.benzin.service;

import com.benzin.exception.StokYetersizException;
import com.benzin.exception.YetersizBakiyeException;
import com.benzin.model.*;
import com.benzin.util.VeritabaniBaglantisi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Date;
import java.util.*;

/** Istasyonun kart, stok, fiyat ve satis verilerini yoneten Singleton merkezidir. */
public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakit Istasyonu";
    public static final double DEMO_DEPO_KAPASITESI = 50.0;
    public static final double ISTASYONA_GELIS_YAKITI = 5.0;
    public static final double MAKSIMUM_BAKIYE_YUKLEME = 10_000.0;
    private static IstasyonMerkezi instance;

    private final Map<String, YakitKarti> kartlar = new HashMap<>();
    private final Map<String, UyeHesabi> uyeler = new HashMap<>();
    private final Map<String, Yakit> yakitlar = new HashMap<>();
    private final List<Satis> satislar = new ArrayList<>();
    private boolean verilerYuklendi;

    private IstasyonMerkezi() {
        verileriYukle();
    }

    /** Tek merkez nesnesini verir. */
    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) instance = new IstasyonMerkezi();
        return instance;
    }

    /** Yakıt, kullanıcı ve satış verilerini SQL Server'dan yükler. */
    public synchronized void verileriYukle() {
        if (verilerYuklendi) return;
        try (Connection baglanti = VeritabaniBaglantisi.baglan()) {
            try (Statement ifade = baglanti.createStatement();
                 ResultSet sonuc = ifade.executeQuery("SELECT YakitTuru, LitreFiyati, StokLitresi FROM dbo.Yakitlar ORDER BY YakitID")) {
                while (sonuc.next()) {
                    String tur = yakitAdiBul(sonuc.getString("YakitTuru"));
                    Yakit yakit = yakitOlustur(tur, sonuc.getDouble("LitreFiyati"), sonuc.getDouble("StokLitresi"));
                    yakitlar.put(tur, yakit);
                }
            }
            if (yakitlar.isEmpty()) {
                throw new SQLException("dbo.Yakitlar tablosunda yakıt kaydı bulunamadı. Önce SQL başlangıç verilerini ekle.");
            }

            try (Statement ifade = baglanti.createStatement();
                 ResultSet sonuc = ifade.executeQuery("SELECT KartNo, Ad, Soyad, Telefon, Bakiye, Parola FROM dbo.Kullanicilar ORDER BY KullaniciID")) {
                while (sonuc.next()) {
                    String kartNo = sonuc.getString("KartNo");
                    String adSoyad = sonuc.getString("Ad") + " " + sonuc.getString("Soyad");
                    String telefon = sonuc.getString("Telefon");
                    String parola = sonuc.getString("Parola");
                    YakitKarti kart = new YakitKarti(kartNo, adSoyad, sonuc.getDouble("Bakiye"));
                    kartlar.put(kartNo, kart);
                    uyeler.put(kartNo, new UyeHesabi(kartNo, adSoyad, telefon, parola));
                }
            }

            satislariYukle(baglanti);
            verilerYuklendi = true;
        } catch (SQLException hata) {
            throw new IllegalStateException("SQL Server'a bağlanılamadı: " + hata.getMessage(), hata);
        }
    }

    private Yakit yakitOlustur(String tur, double fiyat, double stok) {
        return switch (tur) {
            case "BENZIN" -> new Benzin(fiyat, stok);
            case "DIZEL" -> new Dizel(fiyat, stok);
            case "LPG" -> new Lpg(fiyat, stok);
            default -> throw new IllegalArgumentException("Yakit turu bulunamadi: " + tur);
        };
    }

    /** Satış geçmişini veritabanından okuyup rapor indekslerini kurar. */
    private void satislariYukle(Connection baglanti) throws SQLException {
        String sql = "SELECT s.SatisID, s.SatisTarihi, s.Plaka, y.YakitTuru, s.Litre, s.LitreFiyati, k.KartNo "
                + "FROM dbo.Satislar s JOIN dbo.Yakitlar y ON y.YakitID = s.YakitID "
                + "JOIN dbo.Kullanicilar k ON k.KullaniciID = s.KullaniciID ORDER BY s.SatisID";
        try (Statement ifade = baglanti.createStatement(); ResultSet sonuc = ifade.executeQuery(sql)) {
            while (sonuc.next()) {
                long satisID = sonuc.getLong("SatisID");
                Date tarih = new Date(sonuc.getTimestamp("SatisTarihi").getTime());
                Satis satis = new Satis("S" + satisID, tarih, sonuc.getString("Plaka"),
                        yakitAdiBul(sonuc.getString("YakitTuru")), sonuc.getDouble("Litre"),
                        sonuc.getDouble("LitreFiyati"), sonuc.getString("KartNo"));
                satislar.add(satis);
            }
        }
    }

    private String veritabaniYakitAdi(String tur) {
        return switch (yakitAdiBul(tur)) {
            case "BENZIN" -> "Benzin";
            case "DIZEL" -> "Dizel";
            case "LPG" -> "LPG";
            default -> throw new IllegalArgumentException("Yakit turu bulunamadi: " + tur);
        };
    }

    private String yakitAdiBul(String ad) {
        if (ad == null) return "";
        String sonuc = ad.trim().toUpperCase(Locale.ROOT);
        if (sonuc.equals("BENZIN") || sonuc.equals("BENZİN")) return "BENZIN";
        if (sonuc.equals("DIZEL") || sonuc.equals("DİZEL")) return "DIZEL";
        if (sonuc.equals("LPG")) return "LPG";
        throw new IllegalArgumentException("Yakit turu bulunamadi: " + ad);
    }

    /** Kart numarasina gore karti bulur. */
    public synchronized YakitKarti kartBul(String kartNo) { return kartlar.get(kartNo); }
    /** Yeni kullanıcıyı SQL Server'a ekler ve sıfır bakiyeli yakıt kartı oluşturur. */
    public synchronized UyeHesabi yeniUyeOlustur(String ad, String soyad, String telefon, String parola) {
        String temizAd = zorunluUyeAlani(ad, "Ad");
        String temizSoyad = zorunluUyeAlani(soyad, "Soyad");
        String adSoyad = temizAd + " " + temizSoyad;
        String temizTelefon = zorunluUyeAlani(telefon, "Telefon numarası");
        if (zorunluUyeAlani(parola, "Şifre").length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalı.");
        }
        String uyeNo = yeniKartNumarasi();
        String sql = "INSERT INTO dbo.Kullanicilar (Ad, Soyad, Telefon, KartNo, Bakiye, Parola) VALUES (?, ?, ?, ?, 0, ?)";
        try (Connection baglanti = VeritabaniBaglantisi.baglan(); PreparedStatement ifade = baglanti.prepareStatement(sql)) {
            ifade.setString(1, temizAd);
            ifade.setString(2, temizSoyad);
            ifade.setString(3, temizTelefon);
            ifade.setString(4, uyeNo);
            ifade.setString(5, parola);
            ifade.executeUpdate();
        } catch (SQLException hata) {
            throw new IllegalStateException("Kullanıcı veritabanına kaydedilemedi: " + hata.getMessage(), hata);
        }
        UyeHesabi uye = new UyeHesabi(uyeNo, adSoyad, temizTelefon, parola);
        YakitKarti kart = new YakitKarti(uyeNo, adSoyad, 0.0);
        uyeler.put(uyeNo, uye);
        kartlar.put(uyeNo, kart);
        return uye;
    }

    /** Üye numarası ve parolasını doğrular. */
    public synchronized UyeHesabi uyeDogrula(String kullaniciNo, String parola) {
        if (kullaniciNo == null) return null;
        UyeHesabi uye = uyeler.get(kullaniciNo.trim());
        return uye != null && uye.parolaDogruMu(parola) ? uye : null;
    }

    /** Üyenin yakıt kartını verir. */
    public synchronized YakitKarti uyeKartiGetir(UyeHesabi uye) {
        if (uye == null) return null;
        return kartBul(uye.getKullaniciNo());
    }

    /** Üye kartına tek işlemde en fazla 10.000 TL bakiye yükler. */
    public synchronized void bakiyeYukle(String kartNo, double tutar) {
        if (!Double.isFinite(tutar) || tutar <= 0 || tutar > MAKSIMUM_BAKIYE_YUKLEME) {
            throw new IllegalArgumentException("Yükleme tutarı 0 TL'den büyük ve en fazla 10.000 TL olmalı.");
        }
        YakitKarti kart = kartBul(kartNo);
        if (kart == null) throw new IllegalArgumentException("Üye kartı bulunamadı.");
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ifade = baglanti.prepareStatement(
                     "UPDATE dbo.Kullanicilar SET Bakiye = Bakiye + ? WHERE KartNo = ?")) {
            ifade.setDouble(1, tutar);
            ifade.setString(2, kartNo);
            if (ifade.executeUpdate() != 1) throw new IllegalArgumentException("Üye kartı veritabanında bulunamadı.");
        } catch (SQLException hata) {
            throw new IllegalStateException("Bakiye SQL Server'a yüklenemedi: " + hata.getMessage(), hata);
        }
        kart.bakiyeYukle(tutar);
    }

    private String yeniKartNumarasi() {
        long enBuyuk = 1000;
        for (String kartNo : kartlar.keySet()) {
            try { enBuyuk = Math.max(enBuyuk, Long.parseLong(kartNo)); }
            catch (NumberFormatException hata) { /* Sayısal olmayan eski kart numaraları sıra hesabına katılmaz. */ }
        }
        String yeniNo = Long.toString(enBuyuk + 1);
        while (kartlar.containsKey(yeniNo)) yeniNo = Long.toString(Long.parseLong(yeniNo) + 1);
        return yeniNo;
    }

    private static String zorunluUyeAlani(String deger, String alan) {
        if (deger == null || deger.trim().isEmpty() || deger.contains(";")) {
            throw new IllegalArgumentException(alan + " boş olamaz veya noktalı virgül içeremez.");
        }
        return deger.trim();
    }
    /** Yakit turune gore urun bulur. */
    public synchronized Yakit yakitBul(String tur) { return yakitlar.get(yakitAdiBul(tur)); }
    /** Yakitlari arayuzden degistirilemeyen bir kopya liste olarak verir. */
    public synchronized List<Yakit> yakitlariGetir() { return new ArrayList<>(yakitlar.values()); }
    /** Satis kayitlarini kopya liste olarak verir. */
    public synchronized List<Satis> satislariGetir() { return new ArrayList<>(satislar); }
    /** Kayıtlı üye hesaplarını kopya liste olarak verir. */
    public synchronized List<UyeHesabi> uyeHesaplariniGetir() { return new ArrayList<>(uyeler.values()); }
    /** Aracin 5 litre yakitla geldigi varsayimiyla alabilecegi miktari verir. */
    public synchronized double aracDeposuKalanKapasitesi(String plaka) {
        plakaKontrolEt(plaka);
        return DEMO_DEPO_KAPASITESI - ISTASYONA_GELIS_YAKITI;
    }
    /** Plaka, tur ve litre istegiyle satis yapar. */
    public synchronized Satis satisBaslat(String kartNo, String plaka, String tur, double litre)
            throws StokYetersizException {
        YakitKarti kart = kartBul(kartNo);
        Yakit yakit = yakitBul(tur);
        if (kart == null) throw new IllegalArgumentException("Bu kart numarasi kayitli degil.");
        if (yakit == null) throw new IllegalArgumentException("Yakit turu bulunamadi.");
        String temizPlaka = plakaKontrolEt(plaka);
        if (!Double.isFinite(litre) || litre <= 0) throw new IllegalArgumentException("Litre miktari pozitif olmali.");
        double kalanDepo = aracDeposuKalanKapasitesi(temizPlaka);
        if (litre > kalanDepo) throw new IllegalArgumentException("Araç deposunda yalnızca " + kalanDepo + " litre yer kaldı.");
        if (yakit.getStokLitresi() < litre) throw new StokYetersizException("Depoda yeterli " + tur + " yok.");
        double fiyat = yakit.getLitreFiyati();
        double toplam = paraYuvarla(litre * fiyat);
        if (kart.bakiyeGetir() < toplam) throw new YetersizBakiyeException("Yetersiz bakiye. Gerekli: " + toplam + " TL, mevcut: " + kart.getBakiye() + " TL.");

        long satisID;
        String sql = "INSERT INTO dbo.Satislar (KullaniciID, IsletmeciID, YakitID, Plaka, Litre, LitreFiyati) "
                + "SELECT k.KullaniciID, NULL, y.YakitID, ?, ?, ? "
                + "FROM dbo.Kullanicilar k CROSS JOIN dbo.Yakitlar y "
                + "WHERE k.KartNo = ? AND y.YakitTuru = ?";
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ifade = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ifade.setString(1, temizPlaka);
            ifade.setDouble(2, litre);
            ifade.setDouble(3, fiyat);
            ifade.setString(4, kartNo);
            ifade.setString(5, veritabaniYakitAdi(tur));
            if (ifade.executeUpdate() != 1) {
                throw new IllegalStateException("Satış için kullanıcı veya yakıt kaydı bulunamadı.");
            }
            try (ResultSet anahtar = ifade.getGeneratedKeys()) {
                if (!anahtar.next()) throw new SQLException("Satış numarası alınamadı.");
                satisID = anahtar.getLong(1);
            }
        } catch (SQLException hata) {
            throw new IllegalStateException("Satış SQL Server'a kaydedilemedi: " + hata.getMessage(), hata);
        }

        // SQL tetikleyicisi stok ve bakiyeyi veritabanında düşürdü; belleği eşit tut.
        Odenebilir odemeAraci = kart;
        StokTakipEdilebilir stokAraci = yakit;
        odemeAraci.odemeYap(toplam);
        kartlar.replace(kartNo, kart);
        stokAraci.stokDus(litre);
        Satis satis = new Satis("S" + satisID, new Date(), temizPlaka, tur, litre, fiyat, kartNo);
        satislar.add(satis);
        return satis;
    }

    /** Plakayi bosluksuz buyuk harfe cevirir ve il kodunu kontrol eder. */
    public String plakaKontrolEt(String plaka) {
        if (plaka == null) throw new IllegalArgumentException("Plaka bos olamaz.");
        String sonuc = plaka.trim().replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        if (!sonuc.matches("(0[1-9]|[1-7][0-9]|8[01])[A-Z]{1,3}[0-9]{2,5}")) {
            throw new IllegalArgumentException("Plaka 05abh3000 veya 35RT40 biciminde girilmeli.");
        }
        return sonuc;
    }

    /** Isletmecinin yakıt fiyatını SQL Server'da günceller. */
    public synchronized void fiyatGuncelle(String tur, double yeniFiyat) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) throw new IllegalArgumentException("Yakit turu bulunamadi.");
        if (!Double.isFinite(yeniFiyat) || yeniFiyat <= 0 || yeniFiyat > 10000) {
            throw new IllegalArgumentException("Fiyat 0 ile 10000 TL arasinda olmali.");
        }
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ifade = baglanti.prepareStatement(
                     "UPDATE dbo.Yakitlar SET LitreFiyati = ? WHERE YakitTuru = ?")) {
            ifade.setDouble(1, yeniFiyat);
            ifade.setString(2, veritabaniYakitAdi(tur));
            if (ifade.executeUpdate() != 1) throw new IllegalArgumentException("Yakıt veritabanında bulunamadı.");
        } catch (SQLException hata) {
            throw new IllegalStateException("Yakıt fiyatı SQL Server'da güncellenemedi: " + hata.getMessage(), hata);
        }
        yakit.setLitreFiyati(yeniFiyat);
    }

    /** Yeni yakıt teslimatını SQL Server stoğuna ekler. */
    public synchronized void stokEkle(String tur, double litre) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) throw new IllegalArgumentException("Yakit turu bulunamadi.");
        if (!Double.isFinite(litre) || litre <= 0) throw new IllegalArgumentException("Eklenecek miktar pozitif olmali.");
        try (Connection baglanti = VeritabaniBaglantisi.baglan();
             PreparedStatement ifade = baglanti.prepareStatement(
                     "UPDATE dbo.Yakitlar SET StokLitresi = StokLitresi + ? WHERE YakitTuru = ?")) {
            ifade.setDouble(1, litre);
            ifade.setString(2, veritabaniYakitAdi(tur));
            if (ifade.executeUpdate() != 1) throw new IllegalArgumentException("Yakıt veritabanında bulunamadı.");
        } catch (SQLException hata) {
            throw new IllegalStateException("Yakıt stoğu SQL Server'da güncellenemedi: " + hata.getMessage(), hata);
        }
        yakit.stokEkle(litre);
    }

    /** Satislari tarih sirasi uzerinde iki Comparator ile listeler. */
    public synchronized List<Satis> satislariSirala(int olcut) {
        List<Satis> sirali = new ArrayList<>(satislar);
        Comparator<Satis> fiyataGore = new Comparator<>() {
            /** Iki satisi toplam tutarlarina gore karsilastirir. */
            @Override public int compare(Satis a, Satis b) { return Double.compare(b.getTutar(), a.getTutar()); }
        };
        Comparator<Satis> tariheGore = new Comparator<Satis>() {
            /** Iki satisi yeni tarihten eski tarihe karsilastirir. */
            @Override
            public int compare(Satis a, Satis b) {
                return b.getTarih().compareTo(a.getTarih());
            }
        };
        if (olcut == 1) sirali.sort(fiyataGore);
        else if (olcut == 2) sirali.sort(tariheGore);
        else Collections.sort(sirali);
        return sirali;
    }

    /** Para miktarini iki ondaliga yuvarlar. */ public static double paraYuvarla(double miktar) { return Math.round(miktar * 100.0) / 100.0; }
    /** Sabit istasyon adini verir. */ public String istasyonAdi() { return ISTASYON_ADI; }
}
