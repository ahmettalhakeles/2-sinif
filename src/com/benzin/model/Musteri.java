package com.benzin.model;

/** Yakit karti kullanabilen musteri roludur. */
public class Musteri extends Kullanici implements Comparable<Musteri> {
    private String kartNo;
    private String plaka;
    private String eposta;
    private int toplamAlim;

    /** Musteri bilgilerini kurar. */
    public Musteri(String no, String ad, String telefon, boolean aktif, String kartNo, String plaka, String eposta, int toplamAlim) {
        super(no, ad, telefon, aktif);
        this.kartNo = kartNo;
        setPlaka(plaka);
        this.eposta = eposta;
        setToplamAlim(toplamAlim);
    }
    /** Musteri rol adini verir. */
    @Override public String rolAdi() { return rolEtiketi("Musteri"); }
    /** Musteri menu basligini verir. */
    @Override public String menuBasligi() { return "Yakit alimi ve kart bakiyesi"; }
    /** Aktif musteri yakit alabilir. */
    @Override public boolean islemYetkisiVar() { return isAktif(); }
    @Override public int compareTo(Musteri diger) { return getAdSoyad().compareTo(diger.getAdSoyad()); }
    /** Musteri satis sayisini bir artirir. */
    public void alimEkle() { toplamAlim++; }
    /** Plakayi harf ve bosluklardan arindirip buyuk yazar. */
    public void setPlaka(String plaka) {
        if (plaka == null || plaka.trim().length() < 4 || !plaka.trim().contains(" ")) {
            throw new IllegalArgumentException("Plaka ornegi 34 ABC 123 biciminde olmali.");
        }
        this.plaka = plaka.trim().toUpperCase().replaceAll("\\s+", " ");
    }
    /** Plakayi verir. */ public String getPlaka() { return plaka; }
    /** Kart numarasini verir. */ public String getKartNo() { return kartNo; }
    /** Kart numarasini gunceller. */ public void setKartNo(String kartNo) { this.kartNo = kartNo; }
    /** E-posta adresini verir. */ public String getEposta() { return eposta; }
    /** E-posta adresini gunceller. */ public void setEposta(String eposta) { this.eposta = eposta; }
    /** Tamamlanan alim sayisini verir. */ public int getToplamAlim() { return toplamAlim; }
    /** Alim sayisini aralik kontroluyle gunceller. */
    public void setToplamAlim(int toplamAlim) {
        if (toplamAlim < 0) throw new IllegalArgumentException("Alim sayisi negatif olamaz.");
        this.toplamAlim = toplamAlim;
    }
    /** Musteri ve kart bilgilerini verir. */
    @Override public String toString() { return super.toString() + ", Kart: " + kartNo + ", Plaka: " + plaka; }
}
