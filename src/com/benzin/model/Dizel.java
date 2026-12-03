package com.benzin.model;

/** Dizel yakiti icin somut urun sinifi. */
public class Dizel extends Yakit {
    private String mevsim;
    private String marka;
    private boolean dusukKukurt;
    private int pompaNo;
    /** Dizel urununu varsayilan degerlerle olusturur. */
    public Dizel(double fiyat, double stok) { super(YakitTuru.DIZEL, fiyat, stok, 30000); this.mevsim="Tum sezon"; this.marka="Ornek"; this.dusukKukurt=true; this.pompaNo=2; }
    /** Urun adini verir. */@Override public String urunAdi() { return "Dizel"; }
    /** Dizelin mevsim ve kukurt bilgisini verir. */ @Override public String kaliteBilgisi() { return mevsim + (dusukKukurt ? ", dusuk kukurt" : ""); }
    /** Dizel icin en dusuk alim miktarini verir. */ @Override public double minimumSatisLitresi() { return 0.1; }
    /** Mevsim bilgisini verir. */ public String getMevsim() { return mevsim; }
    /** Mevsim bilgisini gunceller. */ public void setMevsim(String m) { this.mevsim=m; }
    /** Marka bilgisini verir. */ public String getMarka() { return marka; }
    /** Marka bilgisini gunceller. */ public void setMarka(String m) { this.marka=m; }
    /** Kukurt bilgisini verir. */ public boolean isDusukKukurt() { return dusukKukurt; }
    /** Kukurt bilgisini gunceller. */ public void setDusukKukurt(boolean d) { this.dusukKukurt=d; }
    /** Pompa numarasini verir. */ public int getPompaNo() { return pompaNo; }
    /** Pompa numarasini gunceller. */ public void setPompaNo(int n) { if(n<1) throw new IllegalArgumentException("Pompa numarasi pozitif olmali."); this.pompaNo=n; }
    /** Dizel kalite bilgisini urun satirina ekler. */ @Override public String toString() { return urunAdi() + " - " + temelStokBilgisi() + " (" + kaliteBilgisi() + ")"; }
}
