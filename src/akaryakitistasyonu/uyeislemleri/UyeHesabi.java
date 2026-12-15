package akaryakitistasyonu.uyeislemleri;

/** Sisteme kayitli bir kullanicinin temel bilgilerini tutar. */
public class UyeHesabi {
    private final String kullaniciNo;
    private final String adSoyad;
    private final String telefon;
    private final String parola;

    /** Üye numarası ve kimlik bilgileriyle değişmez bir hesap oluşturur. */
    public UyeHesabi(String kullaniciNo, String adSoyad, String telefon, String parola) {
        this.kullaniciNo = kullaniciNo;
        this.adSoyad = adSoyad;
        this.telefon = telefon;
        this.parola = parola;
    }

    /** Verilen parolanın hesap parolasıyla eşleşip eşleşmediğini bildirir. */
    public boolean parolaDogruMu(String girilenParola) {
        return girilenParola != null && parola.equals(girilenParola);
    }

    /** Değişmez kullanıcı numarasını verir. */
    public String getKullaniciNo() {
        return kullaniciNo;
    }

    /** Üyenin ad ve soyadını verir. */
    public String getAdSoyad() {
        return adSoyad;
    }

    /** Üyenin telefon numarasını verir. */
    public String getTelefon() {
        return telefon;
    }

    /** Dosya kalıcılığı için parolayı verir. */
    public String parolaGetir() {
        return parola;
    }

    /** Üye kimliğini ve iletişim bilgilerini parola göstermeden verir. */
    @Override
    public String toString() {
        return "Üye " + kullaniciNo + " - " + adSoyad + " (" + telefon + ")";
    }
}
