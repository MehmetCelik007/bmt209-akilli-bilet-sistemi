========================================================================
BMT-209 NESNE YONELIMLI PROGRAMLAMA DONEM PROJESI
Akilli Sehirlerarasi Seyahat ve Acik Bilet Yonetimi Sistemi
========================================================================

1. PROJE EKIBI
- Ogrenci 1: Mehmet Çelik (25181616041) - Model, Istisnalar, Generics, Thread
- Ogrenci 2: Zikreddin Tekin (25181616050) - Servis, I/O, Util, Konsol Arayuzu

2. SUNUM VE CANLI DEMO VIDEOSU
- Video Baglantisi: [YOUTUBE_LISTE_DISI_LINKI_BURAYA_EKLENECEK]

3. GELISTIRME ORTAMI VE GEREKSINIMLER
- Programlama Dili : Java
- JDK Surumu       : Oracle OpenJDK 27 (No new language features)
- IDE              : IntelliJ IDEA
- Veri Depolama    : Metin dosyalari (data/seferler.txt, data/yolcular.txt, data/biletler.txt)

4. KLASOR VE PAKET YAPISI
- src/app/       : Main.java (10 maddeli konsol menusu ve uygulama giris noktasi)
- src/model/     : Sefer, YHTSeferi, OtobusSeferi, Yolcu, Bilet, StandartBilet,
                   IndirimliBilet, AcikBilet, KoltukDurumu, AcikBileteCevrilebilir,
                   IptalEdilebilir
- src/service/   : SistemYoneticisi (Singleton + RaporOlusturucu), BiletServisi,
                   KayitDeposu, FiyataGoreComparator, SaateGoreComparator,
                   GiseSatisThread, OtomatikKayitGorevi
- src/util/      : DosyaIslemleri, GirdiYardimcisi, RenkliKonsol
- src/exception/ : GecersizVeriException, KoltukDoluException, SeferBulunamadiException
- data/          : Kalici veri dosyalari (UTF-8, ';' ayiricili)

5. TERMINALDEN DERLEME VE CALISTIRMA KOMUTLARI
Proje kok dizininde (src/ ve data/ klasorlerinin bulundugu konumda) terminali aciniz:

Adim 1 - Derleme (Tum paketler, UTF-8 kodlamasi ile):
javac -encoding UTF-8 -d out src/exception/*.java src/model/*.java src/util/*.java src/service/*.java src/app/*.java

Adim 2 - Calistirma:
java -cp out app.Main

6. KULLANIM NOTLARI
- Program acildiginda data/ klasorundeki mevcut seferler, yolcular ve biletler
  otomatik olarak yuklenir.
- Yapilan yeni satis, acik bilete donusturme, iptal ve sefer ekleme islemlerinin
  dosyalara kalici olarak kaydedilmesi icin ana menuden "10. Verileri Kaydet ve
  Cikis Yap" secenegi kullanilmalidir.
- Sayisal alanlara harf veya gecersiz veri girildiginde sistem sonlanmadan uyari
  vererek tekrar giris ister.
- 9. menu secenegi, ayni seferdeki ayni koltuk icin 3 gise thread'inin eszamanli
  satis yarisini (synchronized kontrolu ile) canli olarak gostermektedir.