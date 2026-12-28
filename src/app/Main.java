package app;

import exception.GecersizVeriException;
import exception.KoltukDoluException;
import exception.SeferBulunamadiException;
import model.AcikBilet;
import model.Bilet;
import model.IptalEdilebilir;
import model.OtobusSeferi;
import model.Sefer;
import model.StandartBilet;
import model.YHTSeferi;
import model.Yolcu;
import service.BiletServisi;
import service.GiseSatisThread;
import service.OtomatikKayitGorevi;
import service.SistemYoneticisi;
import util.DosyaIslemleri;
import util.GirdiYardimcisi;
import util.RenkliKonsol;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        SistemYoneticisi yonetici = SistemYoneticisi.getInstance();
        yonetici.verileriYukle();
        BiletServisi servis = new BiletServisi();

        Thread otomatikKayitThread = new Thread(new OtomatikKayitGorevi(), "OtomatikKayit");
        otomatikKayitThread.setDaemon(true);
        otomatikKayitThread.start();

        RenkliKonsol.bilgiYaz("\n===============================================================");
        RenkliKonsol.bilgiYaz("  " + SistemYoneticisi.SISTEM_BASLIK);
        RenkliKonsol.bilgiYaz("===============================================================");

        int secim;
        do {
            menuyuYazdir();
            secim = GirdiYardimcisi.tamSayiAl("Seciminiz (1-10): ", 1, 10);

            switch (secim) {
                case 1:
                    seferleriVeHaritayiListele(yonetici, servis);
                    break;
                case 2:
                    guzergahaGoreBiletSat(yonetici, servis);
                    break;
                case 3:
                    standartBiletiAcikBileteCevir(yonetici, servis);
                    break;
                case 4:
                    acikBiletleRezervasyonYap(yonetici, servis);
                    break;
                case 5:
                    yolcuGecmisiniDosyadanGoster(servis);
                    break;
                case 6:
                    seferleriSiralaMenu(servis);
                    break;
                case 7:
                    biletIptalMenu(yonetici, servis);
                    break;
                case 8:
                    yeniSeferEkleMenu(servis);
                    break;
                case 9:
                    eszamanliGiseSimulasyonu(servis);
                    break;
                case 10:
                    yonetici.verileriKaydet();
                    otomatikKayitThread.interrupt();
                    System.out.println(yonetici.new RaporOlusturucu().ozetRaporUret());
                    RenkliKonsol.basariYaz("Tum veriler kaydedildi. Sistemden cikiliyor...");
                    break;
                default:
                    RenkliKonsol.uyariYaz("Gecersiz secim.");
                    continue;
            }
        } while (secim != 10);
    }

    private static void menuyuYazdir() {
        System.out.println("\n------------------- ANA MENU -------------------");
        System.out.println("1. Guncel Seferleri ve Koltuk Doluluk Haritasini Listele");
        System.out.println("2. Guzergaha Gore Bilet Satisi Yap (Standart / Indirimli)");
        System.out.println("3. Standart Bileti Acik Bilete Donustur");
        System.out.println("4. Acik Bilet Kullanarak Yeni Sefere Rezervasyon Yap");
        System.out.println("5. Yolcu Gecmis Seyahatleri ve Acik Bilet Bakiyesi (Dosyadan)");
        System.out.println("6. Seferleri Sirala (Tarih / Fiyat / Saat / Sure)");
        System.out.println("7. Bilet Iptal Et ve Iade Islemi Gerceklestir");
        System.out.println("8. Yonetici / Gise Yetkisiyle Yeni Sefer Ekle");
        System.out.println("9. Eszamanli Gise Satis Simulasyonu (Thread + synchronized)");
        System.out.println("10. Verileri Kaydet ve Cikis Yap");
        System.out.println("------------------------------------------------");
    }

    private static void seferleriVeHaritayiListele(SistemYoneticisi yonetici, BiletServisi servis) {
        List<Sefer> seferler = yonetici.getSeferler();
        if (seferler.isEmpty()) {
            RenkliKonsol.uyariYaz("Sistemde kayitli sefer bulunmuyor.");
            return;
        }
        System.out.println("\n--- GUNCEL SEFERLER ---");
        seferListesiYazdir(seferler, servis);

        int detay = GirdiYardimcisi.tamSayiAl("\nBir seferin koltuk haritasini gormek ister misiniz? (1: Evet, 0: Hayir): ", 0, 1);
        if (detay == 1) {
            String kod = GirdiYardimcisi.metinAl("Sefer Kodu: ");
            try {
                Sefer secilen = servis.seferBul(kod);
                System.out.println("\n[" + secilen.getSeferKodu() + "] " + servis.seferOzellikMetni(secilen)
                        + " | Bos Koltuk: " + secilen.bosKoltukSayisi());
                secilen.koltukHaritasiYazdir();
            } catch (SeferBulunamadiException e) {
                RenkliKonsol.hataYaz(e.getMessage());
            }
        }
    }

    private static void guzergahaGoreBiletSat(SistemYoneticisi yonetici, BiletServisi servis) {
        String kalkis = GirdiYardimcisi.metinAl("Kalkis sehri: ");
        String varis = GirdiYardimcisi.metinAl("Varis sehri: ");
        List<Sefer> bulunanlar = servis.seferAra(kalkis, varis);

        if (bulunanlar.isEmpty()) {
            RenkliKonsol.uyariYaz("Bu guzergaha uygun sefer bulunamadi.");
            return;
        }
        seferListesiYazdir(bulunanlar, servis);

        String seferKodu = GirdiYardimcisi.metinAl("Secmek istediginiz sefer kodu: ");
        Sefer secilenSefer;
        try {
            secilenSefer = servis.seferBul(seferKodu);
        } catch (SeferBulunamadiException e) {
            RenkliKonsol.hataYaz(e.getMessage());
            return;
        }

        secilenSefer.koltukHaritasiYazdir();
        int koltukNo = GirdiYardimcisi.tamSayiAl("Koltuk Numarasi: ");

        Yolcu yolcu = yolcuSecVeyaOlustur(yonetici);
        if (yolcu == null) {
            return;
        }

        int tur = GirdiYardimcisi.tamSayiAl("Bilet Turu (1: Standart, 2: Indirimli): ", 1, 2);
        try {
            Bilet bilet;
            if (tur == 2) {
                double oran = GirdiYardimcisi.ondalikliSayiAl("Indirim orani (orn. 0.20): ");
                if (oran <= 0.0 || oran >= 1.0) {
                    RenkliKonsol.uyariYaz("Gecersiz oran girildi, varsayilan %20 (0.20) uygulaniyor.");
                    oran = 0.20;
                }
                bilet = servis.biletSat(yolcu, secilenSefer, koltukNo, (float) oran);
            } else {
                bilet = servis.biletSat(yolcu, secilenSefer, koltukNo);
            }

            RenkliKonsol.basariYaz("Bilet satisi basarili!");
            System.out.println("  PNR    : " + bilet.pnrOlustur() + " (" + servis.pnrKisalt(bilet.pnrOlustur()) + ")");
            System.out.println("  Tur    : " + bilet.biletTuruAdi());
            System.out.println("  Yolcu  : " + yolcu.getAdSoyad() + " (ID: " + yolcu.getYolcuId() + ")");
            System.out.println("  Koltuk : " + bilet.getKoltukNo() + bilet.getKoltukSutun());
            System.out.println("  Ucret  : " + String.format("%.2f", bilet.ucretHesapla()) + " TL");
        } catch (KoltukDoluException e) {
            RenkliKonsol.hataYaz("Satis basarisiz: " + e.getMessage());
        } catch (IllegalArgumentException | GecersizVeriException e) {
            RenkliKonsol.hataYaz("Veri hatasi: " + e.getMessage());
        }
    }

    private static void standartBiletiAcikBileteCevir(SistemYoneticisi yonetici, BiletServisi servis) {
        Yolcu yolcu = mevcutYolcuAl(yonetici);
        if (yolcu == null) {
            return;
        }
        List<Bilet> biletler = yonetici.yolcuBiletleriniGetir(yolcu);
        List<StandartBilet> adaylar = new ArrayList<>();
        for (Bilet bilet : biletler) {
            if (bilet instanceof StandartBilet && bilet.isAktifMi()) {
                adaylar.add((StandartBilet) bilet);
            }
        }
        if (adaylar.isEmpty()) {
            RenkliKonsol.uyariYaz("Bu yolcunun acik bilete cevrilebilecek aktif standart bileti yok.");
            return;
        }

        for (StandartBilet sb : adaylar) {
            String kod = sb.getSefer() != null ? sb.getSefer().getSeferKodu() : "-";
            System.out.println("Bilet ID: " + sb.getBiletId() + " | Sefer: " + kod
                    + " | Koltuk: " + sb.getKoltukNo() + " | Tur: " + sb.biletTuruAdi());
        }

        long biletId = GirdiYardimcisi.tamSayiAl("Cevirmek istediginiz Bilet ID: ");
        StandartBilet secilen = null;
        for (StandartBilet sb : adaylar) {
            if (sb.getBiletId() == biletId) {
                secilen = sb;
                break;
            }
        }
        if (secilen == null) {
            RenkliKonsol.hataYaz("Belirtilen ID ile uygun bilet bulunamadi.");
            return;
        }

        AcikBilet acikBilet = servis.acikBileteDonustur(secilen);
        if (acikBilet == null) {
            RenkliKonsol.hataYaz("Donusum yapilamadi (kalkisa " + SistemYoneticisi.VARSAYILAN_IPTAL_MIN_SAAT
                    + " saatten az kalmis veya kurala uygun degil).");
            return;
        }

        RenkliKonsol.basariYaz("Bilet basariyla acik bilete donusturuldu!");
        System.out.println("  Acik Bilet ID : " + acikBilet.getBiletId());
        System.out.println("  Deger         : " + String.format("%.2f", acikBilet.getDeger()) + " TL");
        System.out.println("  Son Kullanim  : " + acikBilet.getSonKullanimTarihi());
        System.out.println("  Toplam Bakiye : " + String.format("%.2f", yolcu.getAcikBiletBakiyesi()) + " TL");
    }

    private static void acikBiletleRezervasyonYap(SistemYoneticisi yonetici, BiletServisi servis) {
        Yolcu yolcu = mevcutYolcuAl(yonetici);
        if (yolcu == null) {
            return;
        }
        List<AcikBilet> aciklar = new ArrayList<>();
        for (Bilet bilet : yonetici.yolcuBiletleriniGetir(yolcu)) {
            if (bilet instanceof AcikBilet && bilet.isAktifMi()) {
                aciklar.add((AcikBilet) bilet);
            }
        }
        if (aciklar.isEmpty()) {
            RenkliKonsol.uyariYaz("Aktif acik bilet bulunmuyor. (Mevcut bakiye: "
                    + String.format("%.2f", yolcu.getAcikBiletBakiyesi()) + " TL)");
            return;
        }

        for (AcikBilet ab : aciklar) {
            System.out.println("Acik Bilet ID: " + ab.getBiletId()
                    + " | Deger: " + String.format("%.2f", ab.getDeger()) + " TL"
                    + " | Son Kullanim: " + ab.getSonKullanimTarihi());
        }

        long secilenId = GirdiYardimcisi.tamSayiAl("Kullanilacak Acik Bilet ID: ");
        AcikBilet secilenAcik = null;
        for (AcikBilet ab : aciklar) {
            if (ab.getBiletId() == secilenId) {
                secilenAcik = ab;
                break;
            }
        }
        if (secilenAcik == null) {
            RenkliKonsol.hataYaz("Gecerli bir acik bilet secilmedi.");
            return;
        }

        seferListesiYazdir(yonetici.getSeferler(), servis);
        String seferKodu = GirdiYardimcisi.metinAl("Yeni Sefer Kodu: ");
        Sefer yeniSefer;
        try {
            yeniSefer = servis.seferBul(seferKodu);
        } catch (SeferBulunamadiException e) {
            RenkliKonsol.hataYaz(e.getMessage());
            return;
        }

        yeniSefer.koltukHaritasiYazdir();
        int koltukNo = GirdiYardimcisi.tamSayiAl("Koltuk Numarasi: ");

        try {
            double fark = yeniSefer.ucretHesapla() - secilenAcik.getDeger();
            boolean ok = servis.acikBiletKullan(secilenAcik, yeniSefer, koltukNo);
            if (!ok) {
                RenkliKonsol.hataYaz("Acik bilet kullanilamadi (suresi dolmus veya gecersiz olabilir).");
                return;
            }
            RenkliKonsol.basariYaz("Acik biletle yeni rezervasyon olusturuldu!");
            if (fark > 0) {
                RenkliKonsol.uyariYaz("Gisede odenmesi gereken fiyat farki: " + String.format("%.2f", fark) + " TL");
            }
            System.out.println("  Kalan Bakiye: " + String.format("%.2f", yolcu.getAcikBiletBakiyesi()) + " TL");
        } catch (KoltukDoluException e) {
            RenkliKonsol.hataYaz("Rezervasyon hatasi: " + e.getMessage());
        }
    }

    private static void yolcuGecmisiniDosyadanGoster(BiletServisi servis) {
        List<Sefer> dosyaSeferler = DosyaIslemleri.seferleriOku();
        List<Yolcu> dosyaYolcular = DosyaIslemleri.yolculariOku();
        List<Bilet> dosyaBiletler = DosyaIslemleri.biletleriOku(dosyaSeferler, dosyaYolcular);

        if (dosyaYolcular.isEmpty()) {
            RenkliKonsol.uyariYaz("Dosyada kayitli yolcu bulunamadi.");
            return;
        }

        System.out.println("\n--- DOSYADAKI YOLCULAR ---");
        for (Yolcu y : dosyaYolcular) {
            System.out.println("ID: " + y.getYolcuId() + " | " + y.getAdSoyad()
                    + " | Acik Bilet Bakiyesi: " + String.format("%.2f", y.getAcikBiletBakiyesi()) + " TL");
        }

        long arananId = GirdiYardimcisi.tamSayiAl("Detayini gormek istediginiz Yolcu ID (iptal: 0): ");
        if (arananId == 0) {
            return;
        }

        Yolcu bulunan = null;
        for (Yolcu y : dosyaYolcular) {
            if (y.getYolcuId() == arananId) {
                bulunan = y;
                break;
            }
        }
        if (bulunan == null) {
            RenkliKonsol.hataYaz("Bu ID dosyada bulunamadi.");
            return;
        }

        System.out.println("\nYolcu: " + bulunan.getAdSoyad() + " | Tel: " + bulunan.getTelefon()
                + " | Bakiye: " + String.format("%.2f", bulunan.getAcikBiletBakiyesi()) + " TL");
        int adet = 0;
        for (Bilet b : dosyaBiletler) {
            if (b.getYolcu() != null && b.getYolcu().getYolcuId() == arananId) {
                adet++;
                String seferBilgi = b.getSefer() != null
                        ? b.getSefer().getSeferKodu() + " (" + servis.tarihFormatla(b.getSefer().getKalkisZamani()) + ")"
                        : "Acik Bilet";
                String durum = b.isAktifMi() ? "AKTIF" : "PASIF/IPTAL";
                System.out.println("  - ID: " + b.getBiletId() + " | Tur: " + b.biletTuruAdi()
                        + " | Sefer: " + seferBilgi + " | Koltuk: " + b.getKoltukNo() + " | " + durum);
            }
        }
        if (adet == 0) {
            System.out.println("  (Bu yolcunun dosyada kayitli bileti yok. Yeni islemler 10. menuden kaydedilir.)");
        }
    }

    private static void seferleriSiralaMenu(BiletServisi servis) {
        System.out.println("\nSiralama Kriteri:");
        System.out.println("1. Kalkis Tarihine Gore (Comparable)");
        System.out.println("2. Fiyata Gore (Comparator)");
        System.out.println("3. Kalkis Saatine Gore (Comparator)");
        System.out.println("4. Seyahat Suresine Gore (Anonim Comparator)");
        int kriter = GirdiYardimcisi.tamSayiAl("Secim (1-4): ", 1, 4);

        List<Sefer> sirali = servis.seferleriSirala(kriter);
        seferListesiYazdir(sirali, servis);
    }

    private static void biletIptalMenu(SistemYoneticisi yonetici, BiletServisi servis) {
        Yolcu yolcu = mevcutYolcuAl(yonetici);
        if (yolcu == null) {
            return;
        }
        List<Bilet> aktifler = new ArrayList<>();
        for (Bilet b : yonetici.yolcuBiletleriniGetir(yolcu)) {
            if (b instanceof IptalEdilebilir && b.isAktifMi()) {
                aktifler.add(b);
            }
        }
        if (aktifler.isEmpty()) {
            RenkliKonsol.uyariYaz("Bu yolcunun iptal edilebilecek aktif bileti yok.");
            return;
        }

        for (Bilet b : aktifler) {
            String kod = b.getSefer() != null ? b.getSefer().getSeferKodu() : "ACIK";
            System.out.println("Bilet ID: " + b.getBiletId() + " | Tur: " + b.biletTuruAdi()
                    + " | Sefer: " + kod + " | Koltuk: " + b.getKoltukNo());
        }

        long id = GirdiYardimcisi.tamSayiAl("Iptal edilecek Bilet ID: ");
        Bilet secilen = null;
        for (Bilet b : aktifler) {
            if (b.getBiletId() == id) {
                secilen = b;
                break;
            }
        }
        if (secilen == null) {
            RenkliKonsol.hataYaz("Belirtilen ID bulunamadi.");
            return;
        }

        IptalEdilebilir aday = (IptalEdilebilir) secilen;
        double beklenenIade = aday.iadeTutariHesapla();
        boolean basarili = servis.biletIptalEt(secilen);
        if (basarili) {
            RenkliKonsol.basariYaz("Bilet iptal edildi. Iade tutari: " + String.format("%.2f", beklenenIade) + " TL");
        } else {
            RenkliKonsol.hataYaz("Bilet iptal edilemedi (kalkisa " + SistemYoneticisi.VARSAYILAN_IPTAL_MIN_SAAT
                    + " saatten az kalmis olabilir).");
        }
    }

    private static void yeniSeferEkleMenu(BiletServisi servis) {
        int tur = GirdiYardimcisi.tamSayiAl("Sefer Turu (1: YHT, 2: Otobus): ", 1, 2);
        String seferKodu = GirdiYardimcisi.metinAl("Sefer Kodu (orn. YHT103 / OTB203): ").toUpperCase();
        String kalkis = GirdiYardimcisi.metinAl("Kalkis Sehri: ");
        String varis = GirdiYardimcisi.metinAl("Varis Sehri: ");

        LocalDateTime kalkisZamani = null;
        while (kalkisZamani == null) {
            String tarihStr = GirdiYardimcisi.metinAl("Kalkis Zamani (yyyy-MM-ddTHH:mm, orn. 2026-12-30T18:30): ");
            try {
                kalkisZamani = LocalDateTime.parse(tarihStr);
            } catch (DateTimeParseException e) {
                RenkliKonsol.hataYaz("Hatali tarih formati. Ornek: 2026-12-30T18:30");
            }
        }

        short sureDakika = (short) GirdiYardimcisi.tamSayiAl("Sure (dakika): ", 15, 2000);
        double tabanFiyat = GirdiYardimcisi.ondalikliSayiAl("Taban Fiyat (TL): ");
        byte satirSayisi = (byte) GirdiYardimcisi.tamSayiAl("Satir Sayisi (1-20): ", 1, 20);
        byte sutunSayisi = (byte) GirdiYardimcisi.tamSayiAl("Sutun Sayisi (2-6): ", 2, 6);

        try {
            Sefer yeniSefer;
            if (tur == 1) {
                byte vagonSayisi = (byte) GirdiYardimcisi.tamSayiAl("Vagon Sayisi (1-16): ", 1, 16);
                int yemekSecim = GirdiYardimcisi.tamSayiAl("Yemek Servisi (1: Var, 0: Yok): ", 0, 1);
                yeniSefer = new YHTSeferi(seferKodu, kalkis, varis, kalkisZamani, sureDakika,
                        tabanFiyat, satirSayisi, sutunSayisi, vagonSayisi, yemekSecim == 1);
            } else {
                String firmaAdi = GirdiYardimcisi.metinAl("Firma Adi: ");
                char koridorTipi = GirdiYardimcisi.metinAl("Koridor Tipi (T: Tekli / C: Ciftli): ").toUpperCase().charAt(0);
                yeniSefer = new OtobusSeferi(seferKodu, kalkis, varis, kalkisZamani, sureDakika,
                        tabanFiyat, satirSayisi, sutunSayisi, firmaAdi, koridorTipi);
            }
            servis.seferEkle(yeniSefer);
            RenkliKonsol.basariYaz("Yeni sefer eklendi: " + yeniSefer.getSeferKodu() + " (" + yeniSefer.seferTipiAdi() + ")");
        } catch (GecersizVeriException e) {
            RenkliKonsol.hataYaz("Gecersiz veri hatasi: " + e.getMessage());
        }
    }

    private static void eszamanliGiseSimulasyonu(BiletServisi servis) {
        String kod = GirdiYardimcisi.metinAl("Simulasyon Sefer Kodu (orn. YHT101): ");
        Sefer sefer;
        try {
            sefer = servis.seferBul(kod);
        } catch (SeferBulunamadiException e) {
            RenkliKonsol.hataYaz(e.getMessage());
            return;
        }
        int koltukNo = GirdiYardimcisi.tamSayiAl("Yarisilacak Koltuk Numarasi: ", 1, 120);

        RenkliKonsol.bilgiYaz("\n3 gise ayni anda " + sefer.getSeferKodu() + " seferindeki "
                + koltukNo + ". koltugu satmaya calisiyor...");

        GiseSatisThread[] giseler = new GiseSatisThread[]{
                new GiseSatisThread("Gise-1", sefer, koltukNo),
                new GiseSatisThread("Gise-2", sefer, koltukNo),
                new GiseSatisThread("Gise-3", sefer, koltukNo)
        };

        for (int i = 0; i < giseler.length; i++) {
            giseler[i].start();
        }
        for (int i = 0; i < giseler.length; i++) {
            try {
                giseler[i].join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                RenkliKonsol.hataYaz("Simulasyon kesildi: " + e.getMessage());
            }
        }

        RenkliKonsol.basariYaz("Tum gise thread'leri tamamlandi. Guncel bos koltuk: " + sefer.bosKoltukSayisi());
        sefer.koltukHaritasiYazdir();
    }

    private static void seferListesiYazdir(List<Sefer> seferler, BiletServisi servis) {
        for (int i = 0; i < seferler.size(); i++) {
            Sefer s = seferler.get(i);
            String durum = s.bosKoltukSayisi() > 0 ? ("Bos: " + s.bosKoltukSayisi()) : "DOLU";
            System.out.println((i + 1) + ". [" + s.getSeferKodu() + "] " + servis.seferOzellikMetni(s)
                    + " | " + s.getKalkis() + " -> " + s.getVaris()
                    + " | " + servis.tarihFormatla(s.getKalkisZamani())
                    + " | " + s.getSureDakika() + " dk"
                    + " | Fiyat: " + String.format("%.2f", s.ucretHesapla()) + " TL"
                    + " | " + durum);
        }
    }

    private static Yolcu yolcuSecVeyaOlustur(SistemYoneticisi yonetici) {
        int secim = GirdiYardimcisi.tamSayiAl("1: Kayitli Yolcu Sec, 2: Yeni Yolcu Olustur: ", 1, 2);
        if (secim == 1) {
            return mevcutYolcuAl(yonetici);
        }
        while (true) {
            String adSoyad = GirdiYardimcisi.metinAl("Ad Soyad: ");
            String telefon = GirdiYardimcisi.metinAl("Telefon (10-13 karakter, orn. 05551234567): ");
            try {
                Yolcu yeni = yonetici.yolcuEkle(adSoyad, telefon);
                RenkliKonsol.bilgiYaz("Yeni yolcu olusturuldu -> ID: " + yeni.getYolcuId());
                return yeni;
            } catch (GecersizVeriException e) {
                RenkliKonsol.hataYaz("Yolcu olusturulamadi: " + e.getMessage() + " Lutfen tekrar deneyin.");
            }
        }
    }

    private static Yolcu mevcutYolcuAl(SistemYoneticisi yonetici) {
        if (yonetici.getYolcular().isEmpty()) {
            RenkliKonsol.uyariYaz("Kayitli yolcu bulunmuyor.");
            return null;
        }
        for (Yolcu y : yonetici.getYolcular()) {
            System.out.println("  ID: " + y.getYolcuId() + " | " + y.getAdSoyad()
                    + " | Bakiye: " + String.format("%.2f", y.getAcikBiletBakiyesi()) + " TL");
        }
        long yolcuId = GirdiYardimcisi.tamSayiAl("Yolcu ID: ");
        Yolcu bulunan = yonetici.yolcuBul(yolcuId);
        if (bulunan == null) {
            RenkliKonsol.hataYaz("Yolcu bulunamadi: " + yolcuId);
        }
        return bulunan;
    }
}