package com.benzin.service;

import com.benzin.model.*;
import java.text.SimpleDateFormat;
import java.util.*;

/** Satis ve stok ozetini iki kucuk thread ile hazirlar. */
public class RaporServisi {
    private final List<String> satirlar = Collections.synchronizedList(new ArrayList<>());
    private final List<Satis> satislar;
    private final List<Yakit> yakitlar;
    public RaporServisi(List<Satis> satislar,List<Yakit> yakitlar){this.satislar=satislar;this.yakitlar=yakitlar;}
    public List<String> raporla() {
        Thread satisThread=new SatisRaporu();
        Thread stokThread=new Thread(new StokRaporu());
        satisThread.start(); stokThread.start();
        try { satisThread.join(); stokThread.join(); }
        catch(InterruptedException e){Thread.currentThread().interrupt();}
        return new ArrayList<>(satirlar);
    }
    private class SatisRaporu extends Thread {
        @Override public void run() {
            Map<String,List<Satis>> turBazli=new HashMap<>();
            TreeMap<String,Double> gunluk=new TreeMap<>();
            for(Satis s:satislar){turBazli.computeIfAbsent(s.getYakitTuru(),k->new ArrayList<>()).add(s);
                String gun=new SimpleDateFormat("yyyy-MM-dd").format(s.getTarih());gunluk.put(gun,gunluk.getOrDefault(gun,0.0)+s.getTutar());}
            synchronized(satirlar){
                for(String tur:turBazli.keySet()) satirlar.add(tur+" satışı: "+turBazli.get(tur).size());
                for(Map.Entry<String,Double> e:gunluk.entrySet()) satirlar.add(e.getKey()+" toplam: "+e.getValue()+" TL");
                double[][] ozet=new double[1][2]; for(Satis s:satislar){ozet[0][0]++;ozet[0][1]+=s.getTutar();}
                satirlar.add("Toplam satis: "+ozet[0][0]+", ciro: "+ozet[0][1]+" TL");
            }
        }
    }
    private class StokRaporu implements Runnable {
        public void run(){
            double[] stoklar=new double[yakitlar.size()]; int i=0;
            synchronized(satirlar){for(Yakit y:yakitlar){stoklar[i++]=y.getStokLitresi();satirlar.add(y.urunAdi()+" kalan stok: "+y.getStokLitresi()+" L");}}
        }
    }
}
