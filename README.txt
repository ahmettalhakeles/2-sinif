2.sınıf — Benzin İstasyonu Yakıt Kartı Sistemi

Gereksinimler
- Java JDK 17 veya daha yeni bir surum
- IntelliJ IDEA

IntelliJ IDEA ile acma
1. IntelliJ IDEA'da File > Open secin.
2. Bu klasoru secin: java proje
3. Project SDK olarak JDK 17 veya ustunu secin.
4. src klasorunu Sources Root olarak isaretleyin (IntelliJ cogunlukla otomatik tanir).
5. src/com/benzin/app/Main.java dosyasini acip main metodunu calistirin.

Terminalden calistirma
Proje kokunde terminal acip su komutlari calistirin:
  javac --release 17 -encoding UTF-8 -d out $(find src -name "*.java")
  java -cp out com.benzin.app.Main

Program calisirken calisma dizininin proje kok klasoru olmasi gerekir. Kalici
veriler data/ altindaki kartlar.csv, yakitlar.csv ve satislar.csv dosyalarinda
tutulur. Ilk acilista dosyalar yoksa ornek kart ve yakit verileri olusturulur.

Ornek yakit karti: 1001
Ornek yakit karti: 1002
Ornek yakit karti: 1003

Ana menu Musteri ve Isletmeci olarak ikiye ayrilir. Musteri kart numarasini ve
plakasini girer; plaka bosluklu girilse de bosluksuz hale getirilip buyuk harfe
cevrilir. Kabul edilen plaka ornekleri 05abh3000 ve 35RT40 bicimindedir.

Uygulamada yakit alimi, bakiye ve stok kontrolu, fis yazdirma, isletmeci fiyat
ve stok goruntuleme, fiyat guncelleme, satis raporlama ve dosyaya kaydetme
islevleri bulunur. Depoyu doldur secenegi 50 litrelik ve bos kabul edilen demo
arac deposunu kullanir.

IstasyonMerkezi Singleton yapisindadir. Satis metodu synchronized oldugu icin
ayni karta veya yakit stokuna es zamanli erisimde bakiye ve stok tutarliligi
korunur; bu kilit olmasaydi iki satis ayni bakiyeyi veya stok miktarini
eszamanli kullanip fazla satis olusturabilirdi. Main uygulama giris sinifi,
Formatlayici ise yalnizca statik yardimci metotlar saglayan final siniftir.
