package akaryakitistasyonu.uyeislemleri;

/** Sisteme kayitli bir kullanicinin temel bilgilerini tutar. */
public class UyeHesabi {
    private final String kullaniciNo;
    private final String adSoyad;
    private final String telefon;
    private final String parola;

    public UyeHesabi(String kullaniciNo, String adSoyad, String telefon, String parola) {
        this.kullaniciNo = kullaniciNo;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
        this.parola = parola;
    }

    public boolean parolaDogruMu(String girilenParola) {
        return girilenParola != null && parola.equals(girilenParola);
    }

    public String getKullaniciNo() {
        return kullaniciNo;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public String parolaGetir() {
        return parola;
    }
}
