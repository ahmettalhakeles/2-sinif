package com.benzin.model;

/** Benzin yakiti icin somut urun sinifi. */
public class Benzin extends Yakit implements Comparable<Benzin> {
    private String oktan;
    private String marka;
    private boolean katkili;
    private int pompaNo;
    /** Benzin urununu varsayilan degerlerle olusturur. */
    public Benzin(double fiyat, double stok) { super(YakitTuru.BENZIN, fiyat, stok, 30000); this.oktan="95"; this.marka="Ornek"; this.katkili=false; this.pompaNo=1; }
    /** Urun adini verir. */ @Override public String urunAdi() { return "Benzin"; }
    /** Benzin nesnelerini litre fiyatina gore karsilastirir. */ @Override public int compareTo(Benzin diger) { return Double.compare(getLitreFiyati(), diger.getLitreFiyati()); }
    /** Benzin oktanini kalite bilgisi olarak verir. */ @Override public String kaliteBilgisi() { return oktan + " oktan"; }
    /** Benzin icin en dusuk alim miktarini verir. */ @Override public double minimumSatisLitresi() { return 0.1; }
    /** Oktan bilgisini verir. */ public String getOktan() { return oktan; }
    /** Oktan bilgisini gunceller. */ public void setOktan(String oktan) { if (oktan == null) throw new IllegalArgumentException("Oktan bos olamaz."); this.oktan=oktan; }
    /** Marka bilgisini verir. */ public String getMarka() { return marka; }
    /** Marka bilgisini gunceller. */ public void setMarka(String marka) { this.marka=marka; }
    /** Katki bilgisini verir. */ public boolean isKatkili() { return katkili; }
    /** Katki bilgisini gunceller. */ public void setKatkili(boolean katkili) { this.katkili=katkili; }
    /** Pompa numarasini verir. */ public int getPompaNo() { return pompaNo; }
    /** Pompa numarasini gunceller. */ public void setPompaNo(int no) { if(no<1) throw new IllegalArgumentException("Pompa numarasi pozitif olmali."); this.pompaNo=no; }
    /** Benzin kalite bilgisini urun satirina ekler. */ @Override public String toString() { return urunAdi() + " - " + temelStokBilgisi() + " (" + kaliteBilgisi() + ")"; }
}
