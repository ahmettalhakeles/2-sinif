2. Sınıf - Benzin İstasyonu Yakıt Kartı Sistemi

Gereksinim: JDK 17 veya yenisi. Maven kullanımı önerilir. SQL Server ve JDBC
gerekmez.

IntelliJ IDEA ile:
1. Proje klasörünü açıp Maven projesini yükleyin.
2. src/akaryakitistasyonu/app/Main.java dosyasını çalıştırın.

Terminalde proje klasöründe çalıştırma:
    mvn compile exec:java

Uygulama ilk açılışta data/istasyon.txt dosyasını oluşturur. Örnek yakıt fiyatı
ve stokları src/akaryakitistasyonu/dosya/istasyon-ornek.txt dosyasından alınır.
Üyelikler, satışlar, bakiye yüklemeleri, fiyat ve stok değişiklikleri veri
dosyasına kaydedilir. | karakteri kayıt alanı ayıracı olduğundan üyelik
alanlarında kullanılamaz.

Veri dosyası satırları şu türlerden oluşur:
- YAKIT: tür, litre fiyatı, stok ve depo kapasitesi.
- UYE: kullanıcı numarası, ad, soyad, telefon, bakiye ve parola.
- SATIS: işlem numarası, zaman damgası, plaka, yakıt türü, litre, litre fiyatı
  ve kart numarası.
- BAKIYE: işlem numarası, zaman damgası, yükleme tutarı ve kart numarası.

Eski dosyalardaki YAKIT, UYE ve SATIS satırları okunmaya devam eder. BAKIYE
satırları yalnızca yükleme geçmişini kurar; güncel bakiye UYE satırından
okunduğu için geçmiş kayıtlar açılışta bakiyeye yeniden eklenmez.

Ana menüden müşteri veya işletmeci seçilir. Müşteri kendi satış geçmişini
görebilir, bakiye yükleyebilir ve stokta bulunan yakıtlardan satın alabilir.
İşletmeci menüsünde satış geçmişi, stok ve fiyat işlemleri, kullanıcı listesi,
tüm işlem/stok raporu ve kullanıcı tarafından sıralanan son yedi gün raporu
bulunur. İşletmeci şifresi: 1905.

Tasarım notları:
- Üye kimliği ve parola, yakıt türü kodu, işlem kimliği/tarihi/açıklaması,
  satış ayrıntıları ve kart sahibi ilişkisi nesne oluşturulduktan sonra değişmez.
  Bu alanlar final tutulur, getter'ları vardır ve setter sunulmaz. Fiyat, stok,
  bakiye ve kartın aktiflik durumu değiştirilebilir; doğrulamalı setter'ları
  bulunur.
- Islem.temelIslemBilgisi protected olduğundan yalnızca alt işlem sınıfları
  ortak gösterimi genişletebilir. IstasyonMerkezi.paraYuvarla paket içi
  erişimdedir ve aynı dosya/rapor paketindeki kod tarafından kullanılır.
- RaporServisi iki iş parçacığıyla rapor üretir. İki iş parçacığı aynı rapor
  listesine yazdığı için synchronized kullanılır; bu kilit olmasa satırlar
  kaybolabilir veya liste kopyalanırken tutarsız sonuç alınabilir. join()
  rapor hazır olmadan sonucun okunmasını önler.
- Formatlayici final bir yardımcı sınıftır; genişletilecek durum ve nesne
  durumu bulunmadığından alt sınıf oluşturulması engellenmiştir.

Örnek plaka biçimleri 05abh3000 ve 35RT40'tır. Tek satış en fazla 45 litredir.
Örnek araç deposu 50 litre, başlangıç yakıtı 5 litredir. Üye parolaları bu
öğrenci projesinde düz metin tutulur.
