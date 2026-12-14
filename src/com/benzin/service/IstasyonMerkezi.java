package com.benzin.service;

import com.benzin.exception.StokYetersizException;
import com.benzin.exception.YetersizBakiyeException;
import com.benzin.model.*;
import java.io.*;
import java.util.*;

/** Uye, yakit ve satis kayitlarini yonetir. */
public final class IstasyonMerkezi {
    public static final String ISTASYON_ADI = "Anadolu Yakit Istasyonu";
    public static final double DEMO_DEPO_KAPASITESI = 50, ISTASYONA_GELIS_YAKITI = 5;
    private static final String DOSYA = "data" + File.separator + "istasyon.txt";
    private static final String ORNEK_DOSYA;
    static { ORNEK_DOSYA = "src" + File.separator + "com" + File.separator + "benzin" + File.separator + "util" + File.separator + "istasyon-ornek.txt"; }
    private static IstasyonMerkezi instance;
    private final Map<String,Yakit> yakitlar = new LinkedHashMap<>();
    private final Map<String,UyeHesabi> uyeler = new HashMap<>();
    private final Set<YakitKarti> kartlar = new HashSet<>();
    private final Depo<Satis> satisDeposu = new Depo<>();
    private IstasyonMerkezi() { dosyayiYukle(); }
    public static synchronized IstasyonMerkezi getInstance() {
        if (instance == null) instance = new IstasyonMerkezi();
        return instance;
    }

    private void dosyayiYukle() {
        File dosya = new File(DOSYA);
        if (!dosya.exists()) {
            try {
                File klasor = dosya.getParentFile(); klasor.mkdirs();
                try (Scanner ornek = new Scanner(new File(ORNEK_DOSYA)); BufferedWriter w = new BufferedWriter(new FileWriter(dosya))) {
                    while (ornek.hasNextLine()) { w.write(ornek.nextLine()); w.newLine(); }
                }
            } catch (IOException e) { throw new IllegalStateException("Ornek veri dosyasi olusturulamadi: " + e.getMessage()); }
        }
        try (Scanner sc = new Scanner(dosya)) {
            int satirNo=0;
            while (sc.hasNextLine()) {
                String satir=sc.nextLine(); satirNo++;
                if (satir.isBlank()) continue;
                try { kaydiOku(satir.split("\\|", -1)); }
                catch (RuntimeException e) { throw new IllegalStateException("istasyon.txt " + satirNo + ". satir hatali: " + e.getMessage()); }
            }
        } catch (FileNotFoundException e) { throw new IllegalStateException("Veri dosyasi okunamadi."); }
        if (yakitlar.isEmpty()) throw new IllegalStateException("Dosyada yakit kaydi yok.");
    }
    private void kaydiOku(String[] p) {
        switch (p[0]) {
            case "YAKIT" -> { if(p.length!=5) throw new IllegalArgumentException("YAKIT alani eksik."); yakitlar.put(p[1], yakitOlustur(p[1], Double.parseDouble(p[2]), Double.parseDouble(p[3]), Double.parseDouble(p[4]))); }
            case "UYE" -> { if(p.length!=7) throw new IllegalArgumentException("UYE alani eksik."); YakitKarti k=new YakitKarti(p[1],Double.parseDouble(p[5])); kartlar.add(k); uyeler.put(p[1],new UyeHesabi(p[1],p[2]+" "+p[3],p[4],p[6])); }
            case "SATIS" -> { if(p.length!=8) throw new IllegalArgumentException("SATIS alani eksik."); satisDeposu.ekle(new Satis(p[1],new Date(Long.parseLong(p[2])),p[3],p[4],Double.parseDouble(p[5]),Double.parseDouble(p[6]),p[7])); }
            default -> throw new IllegalArgumentException("Bilinmeyen kayit tipi: "+p[0]);
        }
    }
    private Yakit yakitOlustur(String t,double f,double s,double k) { return switch(t) { case "BENZIN" -> new Benzin(f,s,k); case "DIZEL" -> new Dizel(f,s,k); case "LPG" -> new Lpg(f,s,k); default -> throw new IllegalArgumentException("Bilinmeyen yakit: "+t); }; }
    private void kaydet() {
        new File("data").mkdirs();
        try (BufferedWriter w=new BufferedWriter(new FileWriter(DOSYA))) {
            for(Yakit y:yakitlar.values()) w.write("YAKIT|"+y.kayitTuru()+"|"+y.getLitreFiyati()+"|"+y.getStokLitresi()+"|"+y.getDepoKapasitesi()+"\n");
            for(UyeHesabi u:uyeler.values()) { YakitKarti k=kartBul(u.getKullaniciNo()); w.write("UYE|"+u.getKullaniciNo()+"|"+alan(u.getAdSoyad().split(" ")[0])+"|"+alan(u.getAdSoyad().substring(u.getAdSoyad().indexOf(' ')+1))+"|"+alan(u.getTelefon())+"|"+k.getBakiye()+"|"+alan(u.parolaGetir())+"\n"); }
            for(Satis s:satisDeposu.listele()) w.write("SATIS|"+s.getIslemNo()+"|"+s.getTarih().getTime()+"|"+s.getPlaka()+"|"+s.getYakitTuru()+"|"+s.getLitre()+"|"+s.getLitreFiyati()+"|"+s.getKartNo()+"\n");
        } catch(IOException e) { throw new IllegalStateException("Veriler kaydedilemedi: "+e.getMessage()); }
    }
    private String alan(String s) { if(s.contains("|")||s.contains("\n")||s.contains("\r")) throw new IllegalArgumentException("| ve satir sonu kullanilamaz."); return s; }
    public String istasyonAdi(){return ISTASYON_ADI;}
    public YakitKarti kartBul(String no) { for(YakitKarti k:kartlar) if(k.getKartNo().equals(no)) return k; return null; }
    public UyeHesabi uyeDogrula(String telefon,String parola) {
        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(telefon.trim()) && uye.parolaDogruMu(parola)) return uye;
        }
        return null;
    }
    public UyeHesabi yeniUyeOlustur(String ad,String soyad,String tel,String parola) {
        tel=alan(tel.trim());
        for (UyeHesabi uye : uyeler.values()) {
            if (uye.getTelefon().equals(tel)) throw new IllegalArgumentException("Bu telefon numarasıyla daha önce üyelik açılmış.");
        }
        String no="1000"; for(String k:uyeler.keySet()) try { no=String.valueOf(Math.max(Long.parseLong(no),Long.parseLong(k))); } catch(NumberFormatException ignored){} no=String.valueOf(Long.parseLong(no)+1);
        UyeHesabi u=new UyeHesabi(no,alan(ad.trim())+" "+alan(soyad.trim()),tel,alan(parola)); uyeler.put(no,u); kartlar.add(new YakitKarti(no,0)); kaydet(); return u;
    }
    public YakitKarti uyeKartiGetir(UyeHesabi u){return u==null?null:kartBul(u.getKullaniciNo());}
    public void bakiyeYukle(String no,double tutar){if(tutar<=0)throw new IllegalArgumentException("Tutar pozitif olmali."); kartBul(no).bakiyeYukle(tutar); kaydet();}
    public Yakit yakitBul(String t){return yakitlar.get(t.toUpperCase(Locale.ROOT));}
    public List<Yakit> yakitlariGetir(){return new ArrayList<>(yakitlar.values());}
    public List<Satis> satislariGetir(){return satisDeposu.listele();}
    public List<UyeHesabi> uyeHesaplariniGetir(){return new ArrayList<>(uyeler.values());}
    public double aracDeposuKalanKapasitesi(String p){plakaKontrolEt(p);return DEMO_DEPO_KAPASITESI-ISTASYONA_GELIS_YAKITI;}
    public Satis satisBaslat(String no,String plaka,String tur,double litre) throws StokYetersizException {
        YakitKarti k=kartBul(no); Yakit y=yakitBul(tur); if(k==null||y==null)throw new IllegalArgumentException("Kart veya yakit bulunamadi.");
        String p=plakaKontrolEt(plaka); if(litre<=0||litre>45)throw new IllegalArgumentException("Litre 0-45 araliginda olmali."); if(y.getStokLitresi()<litre)throw new StokYetersizException("Stok yetersiz.");
        double tutar=paraYuvarla(litre*y.getLitreFiyati()); if(k.getBakiye()<tutar)throw new YetersizBakiyeException("Bakiye yetersiz.");
        k.odemeYap(tutar); y.stokDus(litre); Satis s=new Satis("S"+System.currentTimeMillis(),new Date(),p,tur.toUpperCase(Locale.ROOT),litre,y.getLitreFiyati(),no); satisDeposu.ekle(s); kaydet(); return s;
    }
    public String plakaKontrolEt(String p){if(p==null)throw new IllegalArgumentException("Plaka bos olamaz.");String s=p.replaceAll("\\s+","").toUpperCase(Locale.ROOT);if(!s.matches("(0[1-9]|[1-7][0-9]|8[01])[A-Z]{1,3}[0-9]{2,5}"))throw new IllegalArgumentException("Plaka hatali.");return s;}
    public void fiyatGuncelle(String t,double f){yakitBul(t).setLitreFiyati(f);kaydet();}
    public void stokEkle(String t,double l){yakitBul(t).stokEkle(l);kaydet();}
    public static double paraYuvarla(double x){return Math.round(x*100)/100.0;}
}
