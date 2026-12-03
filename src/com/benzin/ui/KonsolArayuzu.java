package com.benzin.ui;

import com.benzin.exception.StokYetersizException;
import com.benzin.exception.YetersizBakiyeException;
import com.benzin.model.*;
import com.benzin.service.IstasyonMerkezi;
import com.benzin.service.RaporThread;
import com.benzin.service.StokIzleyici;
import com.benzin.util.Formatlayici;
import com.benzin.util.GenericDepo;

import java.util.*;

/** Musteri ve isletmeci rollerine ayrilan konsol arayuzudur. */
public class KonsolArayuzu {
    private final IstasyonMerkezi merkez;
    private final Scanner klavye;
    private boolean calisiyor;

    /** Istasyon servisiyle arayuz nesnesi olusturur. */
    public KonsolArayuzu(IstasyonMerkezi merkez) { this.merkez=merkez; this.klavye=new Scanner(System.in); }

    /** Ana menuyu tekrarli girdi alip uygulama sonlanana kadar gosterir. */
    public void baslat() {
        calisiyor=true;
        System.out.println("\n*** " + merkez.istasyonAdi() + " ***");
        System.out.println("Veri surumu " + merkez.getVeriSurumu() + " | Para simgesi " + merkez.getParaSimgesi());
        System.out.println("Demo kartlar: 1001, 1002, 1003");
        do {
            anaMenuyuGoster();
            int secim=sayiOku("Seciminiz: ");
            switch (secim) {
                case 1:
                    musteriMenusu();
                    break;
                case 2:
                    isletmeciMenusu();
                    break;
                case 0:
                    calisiyor=false;
                    break;
                default:
                    System.out.println("1, 2 veya 0 secin.");
            }
        } while (calisiyor);
        merkez.kaydetmeyeCalis();
        System.out.println("Program kapatildi. Veriler kaydedildi.");
    }

    /** Ana menude musteri ve isletmeci rollerini gosterir. */
    private void anaMenuyuGoster() {
        System.out.println("\n--- ANA MENÜ ---");
        System.out.println("1) Müşteri");
        System.out.println("2) İşletmeci");
        System.out.println("0) Çıkış");
    }

    /** Musteri yakit alimi icin kart, plaka, tur ve alim bicimini alir. */
    private void musteriMenusu() {
        System.out.println("\n--- YAKIT ALAN MÜŞTERİ ---");
        String kartNo=metinOku("Yakit karti numarasi: ");
        YakitKarti kart=merkez.kartBul(kartNo);
        if (kart==null) { System.out.println("Kart bulunamadi."); return; }
        if (!kart.isAktif()) { System.out.println("Kart kullanima kapali."); return; }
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
        YakitTuru tur=yakitTuruSec();
        if(tur==null) return;
        System.out.println("1) Litre miktari  2) TL miktari  3) Depoyu doldur (50 L sabit demo)");
        int alimTuru=sayiOku("Alim secenegi: ");
        try {
            Satis satis;
            switch (alimTuru) {
                case 1:
                    satis=merkez.satisBaslat(kartNo, plaka, tur, pozitifSayiOku("Kac litre?: "));
                    break;
                case 2:
                    satis=merkez.satisBaslat(kartNo, plaka, tur, pozitifSayiOku("Kac TL?: "), true);
                    break;
                case 3:
                    satis=merkez.depoDoldur(kartNo, plaka, tur);
                    break;
                default:
                    System.out.println("Alim secenegi 1, 2 veya 3 olmali.");
                    return;
            }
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

    /** Secilen yakit turunu enum olarak verir. */
    private YakitTuru yakitTuruSec() {
        System.out.println("Yakit turu: 1) Benzin  2) Dizel  3) LPG  0) Iptal");
        int secim=sayiOku("Secim: ");
        switch(secim) {
            case 1: return YakitTuru.BENZIN;
            case 2: return YakitTuru.DIZEL;
            case 3: return YakitTuru.LPG;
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
        System.out.println("Yakit turu: " + satis.getYakitTuru().getGorunenAd());
        System.out.println("Miktar: " + Formatlayici.litre(satis.getLitre()));
        System.out.println("Litre fiyati: " + Formatlayici.para(satis.getLitreFiyati()));
        System.out.println("Toplam: " + Formatlayici.para(satis.getTutar()));
        System.out.println("Para birimi simgesi: " + merkez.getParaSimgesi());
        System.out.println("================================\n");
    }

    /** Isletmeci menusu ile satis, stok, fiyat ve teslimat islevlerini sunar. */
    private void isletmeciMenusu() {
        boolean menuAcik=true;
        while(menuAcik) {
            System.out.println("\n--- İSTASYON İŞLETMECİSİ ---");
            System.out.println("Vardiya: " + merkez.getVarsayilanVardiyaSaati() + " saat");
            System.out.println("1) Satislari gor  2) Depo stoklari  3) Yakit fiyatini degistir");
            System.out.println("4) Depoya yakit ekle  5) Rol listesi  6) Fiyatlari gor");
            System.out.println("7) Satislari sirala  8) Arka plan raporu  9) Stok kontrolu");
            System.out.println("10) Kart bakiyesi sorgula  0) Ana menu");
            int secim=sayiOku("Secim: ");
            switch(secim) {
                case 1: satisGecmisiGoster(); break;
                case 2: stoklariGoster(); break;
                case 3: fiyatDegistir(); break;
                case 4: stokTeslimatiEkle(); break;
                case 5: rolleriGoster(); break;
                case 6: fiyatlariGoster(); break;
                case 7: satislariSirala(); break;
                case 8: arkaPlanRaporu(); break;
                case 9: stokKontroluBaslat(); break;
                case 10: kartBakiyesiGoster(); break;
                case 0: menuAcik=false; break;
                default: System.out.println("Gecersiz secim.");
            }
        }
    }

    /** Isletmecinin birim fiyatini degistirip kalici kaydeder. */
    private void fiyatDegistir() {
        YakitTuru tur=yakitTuruSec();
        if(tur==null) return;
        try {
            merkez.fiyatGuncelle(tur, pozitifSayiOku("Yeni litre fiyati (TL): "));
            System.out.println("Fiyat guncellendi: " + merkez.yakitBul(tur));
        } catch (RuntimeException hata) { System.out.println("Fiyat guncellenemedi: " + hata.getMessage()); }
    }

    /** Depoya tanker teslimatiyla stok ekler. */
    private void stokTeslimatiEkle() {
        YakitTuru tur=yakitTuruSec();
        if(tur==null) return;
        try {
            merkez.stokEkle(tur, pozitifSayiOku("Eklenecek litre: "));
            System.out.println("Yeni stok: " + Formatlayici.litre(merkez.yakitBul(tur).getStokLitresi()));
        } catch (RuntimeException hata) { System.out.println("Stok guncellenemedi: " + hata.getMessage()); }
    }

    /** Kart bakiyesini goruntuler. */
    private void kartBakiyesiGoster() {
        String numara=metinOku("Kart numarasi: ");
        YakitKarti kart=merkez.kartBul(numara);
        if(kart==null) System.out.println("Kart bulunamadi.");
        else {
            System.out.println(kart);
            Calendar yenilemeTarihi = Calendar.getInstance();
            yenilemeTarihi.setTime(kart.getOlusturmaTarihi());
            yenilemeTarihi.add(Calendar.YEAR, 1);
            if (yenilemeTarihi.getTime().before(new Date())) System.out.println("Kart bir yildan eski; yenileme gerekebilir.");
        }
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
        for(Satis satis:satislar) System.out.println(satis);
        System.out.println(GenericDepo.listeOzeti(satislar));
    }

    /** Satislari dogal sira, fiyata gore veya tarihe gore listeler. */
    private void satislariSirala() {
        System.out.println("1) Tarih (eski-yeni)  2) En yuksek tutar  3) En yeni tarih");
        int secim=sayiOku("Siralama olcutu: ");
        if(secim<1 || secim>3) { System.out.println("Olcut 1-3 arasi olmali."); return; }
        List<Satis> sirali=merkez.satislariSirala(secim==1?0:secim);
        for(Satis satis:sirali) System.out.println(satis);
        if(!sirali.isEmpty()) System.out.println("Son kayit: " + GenericDepo.enBuyuk(sirali));
        System.out.println("Tek/cift satis grubu: " + (merkez.getToplamSatisSayisi()%2==0 ? "cift" : "tek"));
    }

    /** Kullanici rollerini tek bir ust sinif listesinde polimorfik gosterir. */
    private void rolleriGoster() {
        List<Kullanici> kullanicilar=merkez.kullanicilariGetir();
        for(Kullanici kullanici:kullanicilar) {
            System.out.println(kullanici.temelBilgi());
            if(kullanici instanceof Musteri) {
                Musteri musteri=(Musteri) kullanici;
                System.out.println("  Kart: " + musteri.getKartNo() + " | Plaka: " + musteri.getPlaka());
            } else if(kullanici instanceof Isletmeci) {
                Isletmeci isletmeci=(Isletmeci) kullanici;
                System.out.println("  Istasyon kodu: " + isletmeci.getIstasyonKodu());
            }
        }
    }

    /** Her iki thread olusturma yontemini calistirip tamamlanmalarini bekler. */
    private void arkaPlanRaporu() {
        RaporThread rapor=new RaporThread(merkez);
        Thread stokThread=new Thread(new StokIzleyici(merkez, 2), "stok-izleyici");
        rapor.start();
        stokThread.start();
        try { rapor.join(); stokThread.join(); }
        catch (InterruptedException hata) { Thread.currentThread().interrupt(); System.out.println("Rapor bekleme kesildi."); }
        System.out.println("Thread'ler tamamlandi.");
    }

    /** Runnable ile stok kontrolunu baslatir ve bitmesini bekler. */
    private void stokKontroluBaslat() {
        Thread thread=new Thread(new StokIzleyici(merkez, 3));
        thread.start();
        try { thread.join(); }
        catch (InterruptedException hata) { Thread.currentThread().interrupt(); System.out.println("Stok kontrolu bekleme kesildi."); }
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
        while(true) {
            System.out.print(mesaj);
            String metin=klavye.nextLine().trim();
            if(metin.trim().isEmpty()) { System.out.println("Bu alan bos birakilamaz."); continue; }
            if(metin.length()>=3) return metin;
            System.out.println("En az uc karakter girin.");
        }
    }
}
