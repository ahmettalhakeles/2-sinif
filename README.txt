2. sinif - Benzin Istasyonu Yakit Karti Sistemi

Gereksinimler
- JDK 17 veya daha yeni bir surum
- IntelliJ IDEA ve Maven destegi
- SQL Server (yerel kurulumda SQLEXPRESS)

Veritabani
1. SQL Server Management Studio'da YakitIstasyonu veritabanini olusturan
   SQL betigini bir kez calistirin. Yakitlar, Kullanicilar, Isletmeciler ve
   Satislar tablolari bulunmalidir. Satislar tablosundaki tetikleyici satis
   eklenince stok ve kullanici bakiyesini dusurur.
2. Veritabani baglanti ayarlari src/com/benzin/util/VeritabaniBaglantisi.java
   dosyasindadir. Varsayilan ayar localhost:1433, SQLEXPRESS'in TCP/IP
   portu 1433 ve Windows kullanici girisidir. Windows SQL kimlik dosyasi
   Maven tarafindan target/native klasorune kopyalanir.
3. SQL Server Configuration Manager'da SQLEXPRESS icin TCP/IP acik olmali.
   Uygulama sadece bu bilgisayardaki localhost'a baglanir; SQL Server icin
   Windows Guvenlik Duvari'nda disaridan gelen baglanti kurali acmayin.

IntelliJ IDEA ile calistirma
1. Proje klasorunu acin; pom.xml icin Load Maven Project'i secin.
2. Maven penceresinden Lifecycle > compile gorevini bir kez calistirin.
   Bu adim JDBC surucusunu indirir ve Windows kimlik dosyasini hazirlar.
3. Main calistirma ayarinda VM options degerinin
   -Djava.library.path=$PROJECT_DIR$/target/native oldugunu kontrol edin.
4. src/com/benzin/app/Main.java dosyasini calistirin.

Terminalden Maven kuruluysa proje kokunde:
  mvn compile exec:exec

Kalici veriler artik CSV dosyalarinda degil SQL Server'daki YakitIstasyonu
veritabanindadir. Uygulama acilista yakit, kullanici ve satis kayitlarini
veritabanindan okur. Yeni kullanici, bakiye yukleme, satis, yakit fiyati ve
stok degisikligi dogrudan veritabanina yazilir.

Uye parolalari bu ders projesinde duz metin saklanir. Gercek sistemlerde
bu yontem kullanilmamalidir.

Ornek arac deposu en fazla 50 litredir. Arac istasyona 5 litre yakitla gelir,
bu nedenle bir seferde en fazla 45 litre alabilir. Kabul edilen plaka ornekleri
05abh3000 ve 35RT40 bicimindedir. Bakiye yukleme ust siniri 10.000 TL'dir.

Isletmeci giris sifresi uygulamada 1905'tir. Isletmeci menusu satislari,
stoklari, fiyatlari ve kayitli kullanicilari gosterir.

Projede nesne yonelimli programlama, koleksiyonlar, exception ve thread
ornekleri bulunur. Kalici veri depolama SQL Server/JDBC ile yapilir.
