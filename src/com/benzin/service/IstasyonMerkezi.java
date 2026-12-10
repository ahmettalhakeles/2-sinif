package com.benzin.service;

import com.benzin.exception.StokYetersizException;
import com.benzin.exception.YetersizBakiyeException;
import com.benzin.model.*;
import com.benzin.util.DosyaYardimcisi;
import com.benzin.util.GenericDepo;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.*;

/** Istasyonun kart, stok, fiyat ve satis verilerini yoneten Singleton merkezidir. */
public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakit Istasyonu";
    public static final double DEMO_DEPO_KAPASITESI = 50.0;
    public static final double ISTASYONA_GELIS_YAKITI = 5.0;
    public static final double MAKSIMUM_BAKIYE_YUKLEME = 10_000.0;
    private static long SIRADAKI_ISLEM = 1;
    private static final Map<String, String> DOSYA_ETIKETLERI = new HashMap<>();
    private static IstasyonMerkezi instance;

    static {
        DOSYA_ETIKETLERI.put("BENZIN", "BENZIN");
        DOSYA_ETIKETLERI.put("DIZEL", "DIZEL");
        DOSYA_ETIKETLERI.put("LPG", "LPG");
    }

    private final Map<String, YakitKarti> kartlar = new HashMap<>();
    private final Map<String, UyeHesabi> uyeler = new HashMap<>();
    private final Set<YakitKarti> benzersizKartlar = new HashSet<>();
    private final Map<String, Yakit> yakitlar = new HashMap<>();
    private final List<Satis> satislar = new ArrayList<>();
    private final LinkedList<String> sonHareketler = new LinkedList<>();
    private final Map<String, List<Satis>> plakaSatislari = new TreeMap<>();
    private final TreeMap<String, Integer> gunlukSatisAdedi = new TreeMap<>();
    private final GenericDepo<Islem> islemDeposu = new GenericDepo<>();
    private final String[] veriDosyalari = {"data" + File.separator + "kartlar.csv", "data" + File.separator + "yakitlar.csv", "data" + File.separator + "satislar.csv", "data" + File.separator + "uyeler.csv"};
    private final double[][] aylikOzet = new double[3][2];
    private long toplamSatisSayisi;
    private short varsayilanVardiyaSaati = 8;
    private byte veriSurumu = 1;
    private boolean verilerYuklendi;

    private IstasyonMerkezi() {
        ornekYakitlariKur();
        verileriYukle();
    }

    /** Tek merkez nesnesini verir. */
    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) instance = new IstasyonMerkezi();
        return instance;
    }

    /** Varsayilan uc yakit turunu ve baslangic stoklarini kurar. */
    private void ornekYakitlariKur() {
        yakitlar.put("BENZIN", new Benzin(42.5, 12000));
        yakitlar.put("DIZEL", new Dizel(41.2, 15000));
        yakitlar.put("LPG", new Lpg(21.75, 8000));
    }

    /** Kart ve yakit verilerini goreli dosyalardan yukler; ilk calismada ornekleri yazar. */
    public synchronized void verileriYukle() {
        if (verilerYuklendi) return;
        try {
            List<String> kartSatirlari = DosyaYardimcisi.satirlariOku(veriDosyalari[0]);
            for (String satir : kartSatirlari) {
                String[] alan = satir.split(";", -1);
                if (alan.length < 4 || alan[0].trim().isEmpty()) continue;
                try {
                    YakitKarti kart = new YakitKarti(alan[0], alan[1], Double.valueOf(alan[2]),
                            Boolean.valueOf(alan[3]), new Date());
                    kartlar.put(kart.getKartNo(), kart);
                    benzersizKartlar.add(kart);
                } catch (RuntimeException hata) {
                    System.out.println("Bir kart satiri atlandi: " + hata.getMessage());
                }
            }
            if (kartlar.isEmpty()) ornekKartlariKur();

            List<String> yakitSatirlari = DosyaYardimcisi.satirlariOku(veriDosyalari[1]);
            for (String satir : yakitSatirlari) {
                String[] alan = satir.split(";", -1);
                if (alan.length < 3) continue;
                try {
                    String tur = yakitAdiBul(alan[0]);
                    Yakit yakit = yakitlar.get(tur);
                    yakit.setLitreFiyati(Double.parseDouble(alan[1]));
                    yakit.setStokLitresi(Double.parseDouble(alan[2]));
                } catch (RuntimeException hata) {
                    System.out.println("Bir yakit satiri atlandi: " + hata.getMessage());
                }
            }
            uyeleriYukle();
            satislariYukle();
            verilerYuklendi = true;
        } catch (IOException hata) {
            System.out.println("Veri dosyasi okunamadi: " + hata.getMessage());
            if (kartlar.isEmpty()) ornekKartlariKur();
            verilerYuklendi = true;
        }
        kaydetmeyeCalis();
    }

    /** Baslangic icin uc demo kartini kaydeder. */
    private void ornekKartlariKur() {
        String[][] ornekler = {{"1001", "Ayse Yilmaz", "5000"}, {"1002", "Mehmet Demir", "2500"}, {"1003", "Deniz Kaya", "250"}};
        for (String[] satir : ornekler) {
            YakitKarti kart = new YakitKarti(satir[0], satir[1], Double.parseDouble(satir[2]), true, new Date());
            kartlar.put(kart.getKartNo(), kart);
            benzersizKartlar.add(kart);
        }
    }

    /** Kayitli satislari dosyadan okuyup tarih indekslerini kurar. */
    private void satislariYukle() throws IOException {
        for (String satir : DosyaYardimcisi.satirlariOku(veriDosyalari[2])) {
            String[] alan = satir.split(";", -1);
            if (alan.length < 7) continue;
            try {
                Date tarih = new Date(Long.parseLong(alan[1]));
                Satis satis = new Satis(alan[0], tarih, alan[2], yakitAdiBul(alan[3]),
                        Double.parseDouble(alan[4]), Double.parseDouble(alan[5]), alan[6]);
                satislar.add(satis);
                satisIndeksle(satis);
                islemDeposu.ekle(satis);
                SIRADAKI_ISLEM++;
            } catch (RuntimeException hata) {
                System.out.println("Bir satis kaydi atlandi: " + hata.getMessage());
            }
        }
    }

    private String yakitAdiBul(String ad) {
        if (ad == null) return "";
        String sonuc = ad.trim().toUpperCase(Locale.ROOT);
        if (sonuc.equals("BENZIN") || sonuc.equals("BENZİN")) return "BENZIN";
        if (sonuc.equals("DIZEL") || sonuc.equals("DİZEL")) return "DIZEL";
        if (sonuc.equals("LPG")) return "LPG";
        throw new IllegalArgumentException("Yakit turu bulunamadi: " + ad);
    }

    private int yakitIndeksi(String tur) {
        if (tur.equals("BENZIN")) return 0;
        if (tur.equals("DIZEL")) return 1;
        return 2;
    }

    /** Kart numarasina gore karti bulur. */
    public synchronized YakitKarti kartBul(String kartNo) { return kartlar.get(kartNo); }
    /** Yeni üye ve sıfır bakiyeli kart oluşturup hesabı kalıcı olarak kaydeder. */
    public synchronized UyeHesabi yeniUyeOlustur(String ad, String soyad, String telefon, String parola) {
        String adSoyad = zorunluUyeAlani(ad, "Ad") + " " + zorunluUyeAlani(soyad, "Soyad");
        String temizTelefon = zorunluUyeAlani(telefon, "Telefon numarası");
        if (zorunluUyeAlani(parola, "Şifre").length() < 4) {
            throw new IllegalArgumentException("Şifre en az 4 karakter olmalı.");
        }
        String uyeNo = yeniKartNumarasi();
        UyeHesabi uye = UyeHesabi.yeni(uyeNo, adSoyad, temizTelefon, parola);
        YakitKarti kart = new YakitKarti(uyeNo, adSoyad, 0.0);
        uyeler.put(uyeNo, uye);
        kartlar.put(uyeNo, kart);
        benzersizKartlar.add(kart);
        kaydetmeyeCalis();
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
        kart.bakiyeYukle(tutar);
        kaydetmeyeCalis();
    }

    private void uyeleriYukle() throws IOException {
        for (String satir : DosyaYardimcisi.satirlariOku(veriDosyalari[3])) {
            String[] alan = satir.split(";", -1);
            if (alan.length < 4 || alan[0].trim().isEmpty()) continue;
            try {
                uyeler.put(alan[0], UyeHesabi.kayittan(alan[0], alan[1], alan[2], alan[3]));
            } catch (RuntimeException hata) {
                System.out.println("Bir üye kaydı atlandı: " + hata.getMessage());
            }
        }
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
    /** Tum kartlari kopya liste olarak verir. */
    public synchronized List<YakitKarti> kartlariGetir() { return new ArrayList<>(kartlar.values()); }
    /** Yakit turune gore urun bulur. */
    public synchronized Yakit yakitBul(String tur) { return yakitlar.get(yakitAdiBul(tur)); }
    /** Yakitlari arayuzden degistirilemeyen bir kopya liste olarak verir. */
    public synchronized List<Yakit> yakitlariGetir() { return new ArrayList<>(yakitlar.values()); }
    /** Satis kayitlarini kopya liste olarak verir. */
    public synchronized List<Satis> satislariGetir() { return new ArrayList<>(satislar); }
    /** Kayıtlı üye hesaplarını kopya liste olarak verir. */
    public synchronized List<UyeHesabi> uyeHesaplariniGetir() { return new ArrayList<>(uyeler.values()); }
    /** Aracın depodaki mevcut yakıtına göre alabileceği litre miktarını verir. */
    public synchronized double aracDeposuKalanKapasitesi(String plaka) {
        String temizPlaka = plakaKontrolEt(plaka);
        double alinanYakit = 0;
        List<Satis> aracSatislari = plakaSatislari.get(temizPlaka);
        if (aracSatislari != null) {
            for (Satis satis : aracSatislari) {
                alinanYakit += satis.getLitre();
            }
        }
        return Math.max(0, DEMO_DEPO_KAPASITESI - ISTASYONA_GELIS_YAKITI - alinanYakit);
    }
    /** Isletmeci arayuzunun goruntuleyecegi isim ve rol orneklerini polimorfik verir. */
    public synchronized List<Kullanici> kullanicilariGetir() {
        List<Kullanici> kisiler = new ArrayList<>();
        kisiler.add(new BireyselMusteri("M-01", "Demo Musteri", "000", "1001", "34 ABC 123"));
        kisiler.add(new Musteri("M-02", "Ornek Musteri", "111", true, "1002", "06 DEF 456", "demo@ornek.com", 0));
        kisiler.add(new Isletmeci("I-01", "Istasyon Isletmecisi", "222", "IST-01"));
        return kisiler;
    }

    /** Yaklasik tutari litre miktarina cevirir. */
    public double litreHesapla(double tutar, double litreFiyati) {
        if (tutar <= 0 || litreFiyati <= 0) throw new IllegalArgumentException("Tutar ve fiyat pozitif olmali.");
        return Math.floor((tutar / litreFiyati) * 100.0) / 100.0;
    }

    /** Plaka, tur ve litre istegiyle satis yapar. */
    public synchronized Satis satisBaslat(String kartNo, String plaka, String tur, double litre)
            throws StokYetersizException {
        YakitKarti kart = kartBul(kartNo);
        Yakit yakit = yakitBul(tur);
        if (kart == null) throw new IllegalArgumentException("Bu kart numarasi kayitli degil.");
        if (yakit == null || !yakit.isSatista()) throw new IllegalArgumentException("Secilen yakit su an satista degil.");
        String temizPlaka = plakaKontrolEt(plaka);
        if (!Double.isFinite(litre) || litre <= 0) throw new IllegalArgumentException("Litre miktari pozitif olmali.");
        double kalanDepo = aracDeposuKalanKapasitesi(temizPlaka);
        if (litre > kalanDepo) throw new IllegalArgumentException("Araç deposunda yalnızca " + kalanDepo + " litre yer kaldı.");
        if (yakit.getStokLitresi() < litre) throw new StokYetersizException("Depoda yeterli " + tur + " yok.");
        double fiyat = yakit.getLitreFiyati();
        double toplam = paraYuvarla(litre * fiyat);
        if (kart.bakiyeGetir() < toplam) throw new YetersizBakiyeException("Yetersiz bakiye. Gerekli: " + toplam + " TL, mevcut: " + kart.getBakiye() + " TL.");

        // Bakiye ve stok ayni kilit altinda degistirilerek cift satis onlenir.
        Odenebilir odemeAraci = kart;
        StokTakipEdilebilir stokAraci = yakit;
        odemeAraci.odemeYap(toplam);
        kartlar.replace(kartNo, kart);
        stokAraci.stokDus(litre);
        Satis satis = new Satis("S" + SIRADAKI_ISLEM++, new Date(), temizPlaka, tur, litre, fiyat, kartNo);
        satislar.add(satis);
        satisIndeksle(satis);
        islemDeposu.ekle(satis);
        sonHareketler.addFirst(satis.getIslemNo());
        if (sonHareketler.size() > 20) sonHareketler.removeLast();
        toplamSatisSayisi++;
        kaydetmeyeCalis();
        return satis;
    }

    /** TL miktariyla satis yapar ve litreyi hesaplar. */
    public synchronized Satis satisBaslat(String kartNo, String plaka, String tur, double miktarTl, boolean tlIle)
            throws StokYetersizException {
        if (!tlIle) throw new IllegalArgumentException("Bu secenek TL miktariyla alim icindir.");
        Yakit yakit = yakitBul(tur);
        if (yakit == null) throw new IllegalArgumentException("Yakit bulunamadi.");
        return satisBaslat(kartNo, plaka, tur, litreHesapla(miktarTl, yakit.getLitreFiyati()));
    }

    /** Arac deposunda kalan boslugu dolduracak kadar yakit satar. */
    public synchronized Satis depoDoldur(String kartNo, String plaka, String tur) throws StokYetersizException {
        double kalanKapasite = aracDeposuKalanKapasitesi(plaka);
        return satisBaslat(kartNo, plaka, tur, kalanKapasite);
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

    /** Satis kaydini plaka, gun ve aylik ozet koleksiyonlarina ekler. */
    private void satisIndeksle(Satis satis) {
        List<Satis> plakaKayitlari = plakaSatislari.get(satis.getPlaka());
        if (plakaKayitlari == null) {
            plakaKayitlari = new ArrayList<>();
            plakaSatislari.put(satis.getPlaka(), plakaKayitlari);
        }
        plakaKayitlari.add(satis);
        String gun = new SimpleDateFormat("yyyy-MM-dd").format(satis.getTarih());
        gunlukSatisAdedi.put(gun, gunlukSatisAdedi.getOrDefault(gun, 0) + 1);
        aylikOzet[yakitIndeksi(satis.getYakitTuru())][0] += satis.getLitre();
        aylikOzet[yakitIndeksi(satis.getYakitTuru())][1] += satis.getTutar();
    }

    /** Isletmecinin yakit fiyatini gunceller ve kalici dosyaya kaydeder. */
    public synchronized void fiyatGuncelle(String tur, double yeniFiyat) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) throw new IllegalArgumentException("Yakit turu bulunamadi.");
        yakit.setLitreFiyati(yeniFiyat);
        kaydetmeyeCalis();
    }

    /** Isletmecinin yakit deposuna yeni teslimat ekler. */
    public synchronized void stokEkle(String tur, double litre) {
        Yakit yakit = yakitBul(tur);
        if (yakit == null) throw new IllegalArgumentException("Yakit turu bulunamadi.");
        yakit.stokEkle(litre);
        kaydetmeyeCalis();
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

    /** Satis dosyasini gunluk ayiracla okuyup tarihe gore arama icin indeks tutar. */
    public synchronized Map<String, Integer> gunlukOzetGetir() { return new TreeMap<>(gunlukSatisAdedi); }
    /** Plaka ve satis listelerini icerik kopyasiyla verir. */
    public synchronized Map<String, List<Satis>> plakaSatislariniGetir() {
        Map<String, List<Satis>> kopya = new TreeMap<>();
        for (Map.Entry<String, List<Satis>> kayit : plakaSatislari.entrySet()) kopya.put(kayit.getKey(), new ArrayList<>(kayit.getValue()));
        return kopya;
    }
    /** Aylik yakit turu ozet matrisini kopyalar. */ public synchronized double[][] aylikOzetGetir() {
        double[][] kopya = new double[aylikOzet.length][aylikOzet[0].length];
        for (int satir=0; satir<aylikOzet.length; satir++) for(int sutun=0; sutun<aylikOzet[satir].length; sutun++) kopya[satir][sutun]=aylikOzet[satir][sutun];
        return kopya;
    }
    /** Islem deposundaki generic listeyi verir. */ public synchronized GenericDepo<Islem> getIslemDeposu() { return islemDeposu; }

    /** Bir satisi kayit listesinden kaldirip indeksleri yeniden olusturur. */
    public synchronized boolean satisSil(String islemNo) {
        boolean silindi = false;
        Iterator<Satis> iterator = satislar.iterator();
        while (iterator.hasNext()) {
            Satis satis = iterator.next();
            if (satis.getIslemNo().equals(islemNo)) {
                iterator.remove();
                silindi = true;
            }
        }
        if (silindi) {
            plakaSatislari.clear();
            gunlukSatisAdedi.clear();
            for (double[] satir : aylikOzet) { satir[0]=0; satir[1]=0; }
            for (Satis satis : satislar) satisIndeksle(satis);
            kaydetmeyeCalis();
        }
        return silindi;
    }

    /** Fiyat, stok, kart ve satis verilerini dosyalara yazar. */
    public synchronized void kaydetmeyeCalis() {
        try {
            List<String> kartSatirlari = new ArrayList<>();
            for (YakitKarti kart : kartlar.values()) kartSatirlari.add(kart.getKartNo()+";"+kart.getKartSahibi()+";"+kart.getBakiye()+";"+kart.isAktif());
            List<String> uyeSatirlari = new ArrayList<>();
            for (UyeHesabi uye : uyeler.values()) {
                uyeSatirlari.add(uye.getKullaniciNo()+";"+uye.getAdSoyad()+";"+uye.getTelefon()+";"+uye.getParola());
            }
            List<String> yakitSatirlari = new ArrayList<>();
            for (Yakit yakit : yakitlar.values()) yakitSatirlari.add(DOSYA_ETIKETLERI.get(yakit.getTur())+";"+yakit.getLitreFiyati()+";"+yakit.getStokLitresi());
            List<String> satisSatirlari = new ArrayList<>();
            for (Satis satis : satislar) satisSatirlari.add(satis.getIslemNo()+";"+satis.getTarih().getTime()+";"+satis.getPlaka()+";"+satis.getYakitTuru()+";"+satis.getLitre()+";"+satis.getLitreFiyati()+";"+satis.getKartNo());
            DosyaYardimcisi.satirlariYaz(veriDosyalari[0], kartSatirlari);
            DosyaYardimcisi.satirlariYaz(veriDosyalari[1], yakitSatirlari);
            DosyaYardimcisi.satirlariYaz(veriDosyalari[2], satisSatirlari);
            DosyaYardimcisi.satirlariYaz(veriDosyalari[3], uyeSatirlari);
        } catch (IOException | SecurityException hata) {
            System.out.println("Veriler dosyaya kaydedilemedi: " + hata.getMessage());
        }
    }

    /** Para miktarini iki ondaliga yuvarlar. */ public static double paraYuvarla(double miktar) { return Math.round(miktar * 100.0) / 100.0; }
    /** Satin alinabilecek litre miktarini farkli tipte argumanlarla hesaplar. */
    public double satisTahmini(double tl, String tur) { return litreHesapla(tl, yakitBul(tur).getLitreFiyati()); }
    /** Kayitli toplam satis sayisini verir. */ public synchronized long getToplamSatisSayisi() { return toplamSatisSayisi; }
    /** Son islem numaralarini sirali LinkedList'ten kopyalar. */ public synchronized List<String> sonHareketleriGetir() { return new ArrayList<>(sonHareketler); }
    /** Sabit istasyon adini verir. */ public String istasyonAdi() { return ISTASYON_ADI; }
    /** Verinin ilk surum numarasini verir. */ public byte getVeriSurumu() { return veriSurumu; }
    /** Bir vardiyanin standart saat sayisini verir. */ public short getVarsayilanVardiyaSaati() { return varsayilanVardiyaSaati; }
}
