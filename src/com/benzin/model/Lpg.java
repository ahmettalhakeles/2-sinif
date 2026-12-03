package com.benzin.model;

/** LPG yakiti icin somut urun sinifi. */
public class Lpg extends Yakit {
    private String karisim;
    private String marka;
    private boolean kisUygun;
    private int pompaNo;
    /** LPG urununu varsayilan degerlerle olusturur. */
    public Lpg(double fiyat, double stok) { super(YakitTuru.LPG, fiyat, stok, 20000); this.karisim="Propan-butan"; this.marka="Ornek"; this.kisUygun=true; this.pompaNo=3; }
    /** Urun adini verir. */ @Override public String urunAdi() { return "LPG"; }
    /** LPG karisimini kalite bilgisi olarak verir. */ @Override public String kaliteBilgisi() { return karisim; }
    /** LPG icin en dusuk alim miktarini verir. */ @Override public double minimumSatisLitresi() { return 0.1; }
    /** Karisim bilgisini verir. */ public String getKarisim() { return karisim; }
    /** Karisim bilgisini gunceller. */ public void setKarisim(String k) { this.karisim=k; }
    /** Marka bilgisini verir. */ public String getMarka() { return marka; }
    /** Marka bilgisini gunceller. */ public void setMarka(String m) { this.marka=m; }
    /** Kis uygunlugunu verir. */ public boolean isKisUygun() { return kisUygun; }
    /** Kis uygunlugunu gunceller. */ public void setKisUygun(boolean u) { this.kisUygun=u; }
    /** Pompa numarasini verir. */ public int getPompaNo() { return pompaNo; }
    /** Pompa numarasini gunceller. */ public void setPompaNo(int n) { if(n<1) throw new IllegalArgumentException("Pompa numarasi pozitif olmali."); this.pompaNo=n; }
    /** LPG kalite bilgisini urun satirina ekler. */ @Override public String toString() { return urunAdi() + " - " + temelStokBilgisi() + " (" + kaliteBilgisi() + ")"; }
}
