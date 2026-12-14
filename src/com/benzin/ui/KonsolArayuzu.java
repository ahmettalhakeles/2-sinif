package com.benzin.ui;

import com.benzin.exception.StokYetersizException;
import com.benzin.exception.YetersizBakiyeException;
import com.benzin.model.*;
import com.benzin.service.IstasyonMerkezi;
import com.benzin.util.Formatlayici;

import java.util.*;

/** Uye ve istasyon yonetimi icin konsol arayuzudur. */
public class KonsolArayuzu {
    private static final String ISLETMECI_SIFRESI = "1905";
    private final IstasyonMerkezi merkez;
    private final Scanner klavye;
    private boolean calisiyor;

    /** Istasyon servisiyle arayuz nesnesi olusturur. */
    public KonsolArayuzu(IstasyonMerkezi merkez) { this.merkez=merkez; this.klavye=new Scanner(System.in); }

    /** Ana menuyu tekrarli girdi alip uygulama sonlanana kadar gosterir. */
    public void baslat() {
        calisiyor=true;
        System.out.println("\n*** " + merkez.istasyonAdi() + " ***");
        do {
            anaMenuyuGoster();
            int secim=sayiOku("Seciminiz: ");
            switch (secim) {
                case 1:
                    kullaniciMenusu();
                    break;
                case 2:
                    isletmeciGirisi();
                    break;
                case 0:
                    calisiyor=false;
                    break;
                default:
                    System.out.println("1, 2 veya 0 secin.");
            }
        } while (calisiyor);
        System.out.println("Program kapatildi. Veriler data/istasyon.txt dosyasinda saklandi.");
    }

    /** Ana menude musteri ve isletmeci rollerini gosterir. */
    private void anaMenuyuGoster() {
        System.out.println("\n--- ANA MENÜ ---");
        System.out.println("1) Kullanıcı");
        System.out.println("2) İşletmeci");
        System.out.println("0) Çıkış");
    }

    /** Üye girişi veya yeni üyelik seçeneklerini gösterir. */
    private void kullaniciMenusu() {
        System.out.println("\n--- KULLANICI ---");
        System.out.println("1) Üye girişi  2) Yeni üye oluştur  0) Ana menü");
        int secim = sayiOku("Seçim: ");
        if (secim == 1) {
            String telefon = metinOkuMinimum("Telefon numarası: ", 1);
            String parola = sifreOku("Şifre: ");
            UyeHesabi uye = merkez.uyeDogrula(telefon, parola);
            if (uye == null) { System.out.println("Telefon numarası veya şifre hatalı."); return; }
            uyeMenusu(uye);
        } else if (secim == 2) {
            yeniUyeKaydi();
        } else if (secim != 0) {
            System.out.println("Geçersiz seçim.");
        }
    }

    /** Üye kaydı alır ve oluşturulan hesaba giriş yapar. */
    private void yeniUyeKaydi() {
        try {
            String ad = metinOkuMinimum("Ad: ", 1);
            String soyad = metinOkuMinimum("Soyad: ", 1);
            String telefon = metinOkuMinimum("Telefon numarası: ", 1);
            String parola = sifreOku("Şifre (en az 4 karakter): ");
            UyeHesabi uye = merkez.yeniUyeOlustur(ad, soyad, telefon, parola);
            System.out.println("Üyelik oluşturuldu. Giriş için telefon numaranızı kullanın. Üye numaranız: " + uye.getKullaniciNo());
            uyeMenusu(uye);
        } catch (RuntimeException hata) {
            System.out.println("Üyelik oluşturulamadı: " + hata.getMessage());
        }
    }

    /** Üyenin bakiye yükleme ve yakıt alma işlemlerini sunar. */
    private void uyeMenusu(UyeHesabi uye) {
        YakitKarti kart = merkez.uyeKartiGetir(uye);
        if (kart == null) { System.out.println("Üye kartı bulunamadı."); return; }
        boolean menuAcik = true;
        while (menuAcik) {
            System.out.println("\n--- ÜYE MENÜSÜ: " + uye.getAdSoyad() + " ---");
            System.out.println("Bakiye: " + Formatlayici.para(kart.getBakiye()));
            System.out.println("1) Yakıt al  2) Bakiye yükle  3) Satışlarım  0) Çıkış");
            int secim = sayiOku("Seçim: ");
            switch (secim) {
                case 1: yakitAl(kart); break;
                case 2: bakiyeYuklemeEkrani(kart); break;
                case 3: uyeSatislariniGoster(kart.getKartNo()); break;
                case 0: menuAcik = false; break;
                default: System.out.println("Geçersiz seçim.");
            }
        }
    }

    /** Plaka ve yakıt miktarını alıp araç depo kapasitesini aşmadan satış yapar. */
    private void yakitAl(YakitKarti kart) {
        String plaka;
        try {
            plaka=merkez.plakaKontrolEt(metinOku("Araç plakası (örnek 05abh3000 veya 35RT40): "));
        } catch (IllegalArgumentException hata) {
            System.out.println("Plaka hatali: " + hata.getMessage());
            return;
        }
        System.out.println("Plaka: " + plaka);
        System.out.println("Kart bakiyesi: " + Formatlayici.para(kart.getBakiye()));
        System.out.println("\nGüncel yakıt türleri ve litre fiyatları:");
        fiyatlariGoster();
        String tur=yakitTuruSec();
        if(tur==null) return;
        try {
            double kalanDepo = merkez.aracDeposuKalanKapasitesi(plaka);
            System.out.println("Depoda kalan kapasite: " + Formatlayici.litre(kalanDepo)
                    + " (araç 50 L kapasiteli ve istasyona 5 L yakıtla gelir).");
            double miktar = pozitifSayiOku("Alınacak yakıt (litre): ");
            Satis satis=merkez.satisBaslat(kart.getKartNo(), plaka, tur, miktar);
            fisiYazdir(satis);
            System.out.println("Yeni kart bakiyesi: " + Formatlayici.para(kart.getBakiye()));
        } catch (YetersizBakiyeException hata) {
            System.out.println("Bakiye yetersiz: " + hata.getMessage());
        } catch (StokYetersizException | IllegalArgumentException hata) {
            System.out.println("Yakit alimi yapilamadi: " + hata.getMessage());
        } catch (Exception hata) {
            System.out.println("Beklenmeyen islem hatasi: " + hata.getMessage());
        } finally {
            System.out.println("Islem adimi tamamlandi.");
        }
    }

    /** Üye kartına işlem başına en fazla 10.000 TL bakiye yükler. */
    private void bakiyeYuklemeEkrani(YakitKarti kart) {
        System.out.println("\n--- BAKİYE YÜKLEME ---");
        System.out.println("Tek seferde en fazla 10.000 TL yükleyebilirsiniz.");
        double tutar = pozitifSayiOku("Yüklenecek tutar (TL): ");
        try {
            merkez.bakiyeYukle(kart.getKartNo(), tutar);
            System.out.println("Bakiye yüklendi. Yeni bakiye: " + Formatlayici.para(kart.getBakiye()));
        } catch (RuntimeException hata) {
            System.out.println("Bakiye yüklenemedi: " + hata.getMessage());
        }
    }
    private void uyeSatislariniGoster(String kartNo) {
        List<Satis> liste=new ArrayList<>();
        for(Satis satis:merkez.satislariGetir()) if(satis.getKartNo().equals(kartNo)) liste.add(satis);
        Depo.yazdir(liste);
        if(liste.isEmpty()) System.out.println("Henüz satışınız yok.");
    }

    /** İşletmeci menüsünü doğru şifre girildiğinde açar. */
    private void isletmeciGirisi() {
        try {
            String girilenSifre = metinOkuMinimum("İşletmeci şifresi: ", 1);
            if (girilenSifre.equals(ISLETMECI_SIFRESI)) {
                isletmeciMenusu();
            } else {
                throw new IllegalArgumentException("İşletmeci şifresi hatalı.");
            }
        } catch (IllegalArgumentException hata) {
            System.out.println(hata.getMessage());
        }
    }
    /** Secilen yakit turunu enum olarak verir. */
    private String yakitTuruSec() {
        System.out.println("Yakit turu: 1) Benzin  2) Dizel  3) LPG  0) Iptal");
        int secim=sayiOku("Secim: ");
        switch(secim) {
            case 1: return "BENZIN";
            case 2: return "DIZEL";
            case 3: return "LPG";
            case 0: return null;
            default: System.out.println("Gecersiz yakit turu."); return null;
        }
    }

    /** Istasyon adini ve satis bilgilerinin ozetini fis biciminde yazar. */
    private void fisiYazdir(Satis satis) {
        System.out.println("\n========== YAKIT FISI ==========");
        System.out.println(merkez.istasyonAdi());
        System.out.println("Fis no: " + satis.getIslemNo());
        System.out.println("Tarih: " + Formatlayici.tarih(satis.getTarih()));
        System.out.println("Plaka: " + satis.getPlaka());
        System.out.println("Yakit turu: " + satis.getYakitTuru());
        System.out.println("Miktar: " + Formatlayici.litre(satis.getLitre()));
        System.out.println("Litre fiyati: " + Formatlayici.para(satis.getLitreFiyati()));
        System.out.println("Toplam: " + Formatlayici.para(satis.getTutar()));
        System.out.println("================================\n");
    }

    /** Istasyon menusu ile satis, stok, fiyat ve teslimat islevlerini sunar. */
    private void isletmeciMenusu() {
        boolean menuAcik=true;
        while(menuAcik) {
            System.out.println("\n--- İSTASYON İŞLETMECİSİ ---");
            System.out.println("1) Satış geçmişi ve sıralama  2) Depo stokları");
            System.out.println("3) Yakıt fiyatı güncelle  4) Depoya yakıt ekle");
            System.out.println("5) Kullanıcıları göster  6) Yakıt fiyatları  7) Satış ve stok raporu");
            System.out.println("0) Ana menu");
            int secim=sayiOku("Secim: ");
            switch(secim) {
                case 1: satisGecmisiGoster(); break;
                case 2: stoklariGoster(); break;
                case 3: fiyatDegistir(); break;
                case 4: stokTeslimatiEkle(); break;
                case 5: kullanicilariGoster(); break;
                case 6: fiyatlariGoster(); break;
                case 7: raporuGoster(); break;
                case 0: menuAcik=false; break;
                default: System.out.println("Gecersiz secim.");
            }
        }
    }

    /** Isletmecinin birim fiyatini degistirip kalici kaydeder. */
    private void fiyatDegistir() {
        String tur=yakitTuruSec();
        if(tur==null) return;
        try {
            merkez.fiyatGuncelle(tur, pozitifSayiOku("Yeni litre fiyati (TL): "));
            System.out.println("Fiyat guncellendi: " + merkez.yakitBul(tur));
        } catch (RuntimeException hata) { System.out.println("Fiyat guncellenemedi: " + hata.getMessage()); }
    }

    /** Depoya tanker teslimatiyla stok ekler. */
    private void stokTeslimatiEkle() {
        String tur=yakitTuruSec();
        if(tur==null) return;
        try {
            merkez.stokEkle(tur, pozitifSayiOku("Eklenecek litre: "));
            System.out.println("Yeni stok: " + Formatlayici.litre(merkez.yakitBul(tur).getStokLitresi()));
        } catch (RuntimeException hata) { System.out.println("Stok guncellenemedi: " + hata.getMessage()); }
    }

    /** Istasyon yakitlarinin kalan stoklarini listeler. */
    private void stoklariGoster() {
        System.out.println("\n--- DEPO DURUMU ---");
        for (Yakit yakit : merkez.yakitlariGetir()) {
            System.out.printf(Locale.forLanguageTag("tr-TR"), "%s: %.2f L kaldi | Fiyat %.2f TL/L%n", yakit.urunAdi(), yakit.getStokLitresi(), yakit.getLitreFiyati());
        }
    }

    /** Yakittaki guncel litre fiyatlarini listeler. */
    private void fiyatlariGoster() {
        for(Yakit yakit:merkez.yakitlariGetir()) System.out.println(yakit.urunAdi()+": "+Formatlayici.para(yakit.getLitreFiyati())+" / litre");
    }

    /** Satislari gosterir; isletmeci rolunde tarih sirasi secilebilir. */
    private void satisGecmisiGoster() {
        List<Satis> satislar=merkez.satislariGetir();
        if(satislar.isEmpty()) { System.out.println("Henuz satis kaydi yok."); return; }
        System.out.println("Sıralama: 1) Tarih  2) Tutar  3) Yeni tarihten eskiye");
        int secim=sayiOku("Seçim: ");
        if(secim==1) Collections.sort(satislar);
        else if(secim==2) satislar.sort(Comparator.comparingDouble(Satis::getTutar));
        else if(secim==3) satislar.sort(Comparator.comparing(Satis::getTarih).reversed());
        for(Satis satis:satislar) System.out.println(satis);
        System.out.println("Satış sayısı: " + Depo.say(satislar));
    }

    /** Kayıtlı kullanıcı sayısını ve iletişim bilgilerini listeler. */
    private void kullanicilariGoster() {
        List<UyeHesabi> kullanicilar = merkez.uyeHesaplariniGetir();
        System.out.println("Kayıtlı kullanıcı sayısı: " + kullanicilar.size());
        for (UyeHesabi kullanici : kullanicilar) {
            System.out.println("Kullanıcı no: " + kullanici.getKullaniciNo()
                    + " | Ad soyad: " + kullanici.getAdSoyad()
                    + " | Telefon: " + kullanici.getTelefon());
        }
    }
    private void raporuGoster() {
        System.out.println("--- SATIŞ VE STOK RAPORU ---");
        for (String satir : new com.benzin.service.RaporServisi(merkez.satislariGetir(), merkez.yakitlariGetir()).raporla()) System.out.println(satir);
    }

    /** Konsoldan sayi okur; sayisal olmayan girdiyi yeniden ister. */
    private int sayiOku(String mesaj) {
        while(true) {
            System.out.print(mesaj);
            String girdi=klavye.nextLine().trim();
            try { return Integer.parseInt(girdi); }
            catch(NumberFormatException | IllegalStateException hata) { System.out.println("Lutfen tam sayi girin."); }
            catch(NoSuchElementException hata) { calisiyor=false; return 0; }
        }
    }

    /** Gizli olmayan konsol girişiyle en az dört karakterli parola alır. */
    private String sifreOku(String mesaj) { return metinOkuMinimum(mesaj, 4); }

    /** Pozitif ondalik sayi okur ve gecersiz girdiyi yeniden ister. */
    private double pozitifSayiOku(String mesaj) {
        while(true) {
            System.out.print(mesaj);
            String girdi=klavye.nextLine().trim().replace(',', '.');
            try {
                double sayi=Double.parseDouble(girdi);
                if(Double.isFinite(sayi) && sayi>0) return sayi;
                System.out.println("Sayi sifirdan buyuk olmali.");
            } catch(NumberFormatException hata) { System.out.println("Lutfen gecerli bir sayi girin."); }
        }
    }

    /** Bos olmayan metni alir. */
    private String metinOku(String mesaj) {
        return metinOkuMinimum(mesaj, 1);
    }

    private String metinOkuMinimum(String mesaj, int minimum) {
        while(true) {
            System.out.print(mesaj);
            String metin=klavye.nextLine().trim();
            if(metin.trim().isEmpty()) { System.out.println("Bu alan bos birakilamaz."); continue; }
            if(metin.length()>=minimum) return metin;
            System.out.println("En az " + minimum + " karakter girin.");
        }
    }
}
