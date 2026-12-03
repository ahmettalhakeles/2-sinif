package com.benzin.util;

import com.benzin.model.Islem;
import java.util.ArrayList;
import java.util.List;

/** Islem turundeki nesneleri sinirli generic listede tutar. */
public class GenericDepo<T extends Islem> {
    private final List<T> kayitlar = new ArrayList<>();
    /** Depoya kayit ekler. */ public void ekle(T kayit) { kayitlar.add(kayit); }
    /** Depodaki kayitlari korumali liste olarak verir. */ public List<T> tumunuGetir() { return new ArrayList<>(kayitlar); }
    /** Islem numarasina gore kayit arar. */ public T bul(String no) { for(T kayit:kayitlar) if(kayit.getIslemNo().equals(no)) return kayit; return null; }
    /** Islem numarasiyla arayip bulunan kaydi yenisiyle degistirir. */
    public boolean guncelle(String no, T yeniKayit) {
        for (int i=0; i<kayitlar.size(); i++) if (kayitlar.get(i).getIslemNo().equals(no)) { kayitlar.set(i, yeniKayit); return true; }
        return false;
    }
    /** Islem numarasiyla kayit siler. */
    public boolean sil(String no) {
        for (int i = 0; i < kayitlar.size(); i++) {
            if (kayitlar.get(i).getIslemNo().equals(no)) {
                kayitlar.remove(i);
                return true;
            }
        }
        return false;
    }
    /** Bir listedeki Comparable ogelerin en buyugunu bulur. */
    public static <E extends Comparable<? super E>> E enBuyuk(List<E> ogeler) {
        if (ogeler.isEmpty()) return null;
        E enBuyuk=ogeler.get(0);
        for(E oge:ogeler) if(oge.compareTo(enBuyuk)>0) enBuyuk=oge;
        return enBuyuk;
    }
    /** Wildcard listeyi satir sayisiyla ozetler. */ public static String listeOzeti(List<?> liste) { return "Kayit sayisi: " + liste.size(); }
    /** Her turdeki listeye ait ilk elemani guvenli sekilde alir. */
    public static <E> E ilkEleman(List<? extends E> liste) { return liste.isEmpty() ? null : liste.get(0); }
}
