2. sinif - Benzin Istasyonu Yakit Karti Sistemi

Gereksinimler
- Java JDK 17 veya daha yeni bir surum
- IntelliJ IDEA

IntelliJ IDEA ile acma
1. IntelliJ IDEA'da File > Open secin.
2. Bu klasoru secin: java proje
3. Project SDK olarak JDK 17 veya ustunu secin.
4. src klasorunu Sources Root olarak isaretleyin.
5. src/com/benzin/app/Main.java dosyasindaki main metodunu calistirin.

Terminalden calistirma
Proje kokunde su komutlari calistirin:
  javac --release 17 -encoding UTF-8 -d out $(find src -name "*.java")
  java -cp out com.benzin.app.Main

Program calisirken proje kok klasorunde baslatilmalidir. Kalici veriler data/
altindaki kartlar.csv, yakitlar.csv, satislar.csv ve uyeler.csv dosyalarindadir.
Ilk acilista ornek kartlar ve yakitlar olusturulur. Yeni kullanici kaydi
olusturulabilir; her uyeye otomatik numara ve sifir bakiyeli kart verilir.
Parolalar bu ders projesinde duz metin olarak saklanir; gercek sistemlerde
bu yontem kullanilmamalidir.

Ornek arac deposu en fazla 50 litredir. Arac istasyona 5 litre yakitla gelir,
bu nedenle bir seferde en fazla 45 litre alabilir. Kabul edilen plaka ornekleri
05abh3000 ve 35RT40 bicimindedir. Bakiye yukleme ust siniri 10.000 TL'dir.

Isletmeci giris sifresi 1905'tir. Isletmeci menusu satislari, stoklari,
fiyatlari ve kayitli kullanicilari gosterir; ayrica yakit fiyati ve stogu
degistirebilir, satislari siralayabilir ve basit thread orneklerini calistirir.
Menude 6 numarali secenek bulunmaz.

Projede siniflar ve nesneler, encapsulation, kalitim, abstract siniflar,
interface, polymorphism, Comparable, generic sinif, koleksiyonlar, exception,
dosya okuma/yazma ve temel thread ornekleri vardir. IstasyonMerkezi Singleton
yapisindadir. Main uygulama giris sinifi, Formatlayici tarih ve tutarlari
ekrana uygun yazan yardimci siniftir.
