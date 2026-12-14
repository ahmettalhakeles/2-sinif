2. Sinif - Benzin Istasyonu Yakit Karti Sistemi

Gereksinim: JDK 17 veya yenisi. SQL Server ve JDBC gerekmez.

IntelliJ IDEA ile:
1. Proje klasorunu acin ve Maven projesini yukleyin.
2. src/akaryakitistasyonu/app/Main.java dosyasini calistirin.

Terminalde Maven varsa proje klasorunde mvn compile exec:java komutunu kullanin.

Uygulama ilk acilista data/istasyon.txt dosyasini olusturur. Benzin, dizel
ve LPG icin ornek fiyat ve stok degerleri dosyaya yazilir. Uyelikler ve satislar
uygulamadan olusturulur. Bakiye, fiyat, stok ve satis degisiklikleri her islemde
dosyaya kaydedilir. Dosya satirlari YAKIT, UYE ve SATIS etiketleriyle baslar.
Kayitlari uygulama kapaliyken elle degistirirken | isaretini kullanmayin.

Isletmeci sifresi: 1905. Isletmeci secenekleri satislari tutar veya tarihe gore
siralayabilir; ayri kart bakiyesi listeleme secenegi yoktur. Uye girisinden sonra
kendi bakiye bilgisi gorunur ve uye bakiye yukleyebilir.

Ornek arac deposu 50 litredir; arac istasyona 5 litreyle gelir. Tek satis en
fazla 45 litredir. Ornek plaka bicimleri 05abh3000 ve 35RT40'tir.

Uye parolalari bu ogrenci projesinde duz metin tutulur.
