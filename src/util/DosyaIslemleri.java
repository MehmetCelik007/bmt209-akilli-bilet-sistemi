package util;

import exception.KoltukDoluException;
import model.AcikBilet;
import model.Bilet;
import model.IndirimliBilet;
import model.KoltukDurumu;
import model.Sefer;
import model.OtobusSeferi;
import model.StandartBilet;
import model.YHTSeferi;
import model.Yolcu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class DosyaIslemleri {
    public static final String VERI_KLASORU = "data" + File.separator;//platformdan bağımsız yol
    private static final String SEFER_DOSYASI = VERI_KLASORU + "seferler.txt";
    private static final String YOLCU_DOSYASI = VERI_KLASORU + "yolcular.txt";
    private static final String BILET_DOSYASI = VERI_KLASORU + "biletler.txt";
    private static final DateTimeFormatter ZAMAN_FORMATI = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public static List<Sefer> seferleriOku()
    {
        List<Sefer> seferler = new ArrayList<>();
        File dosya = new File(SEFER_DOSYASI);
        if(!dosya.exists())
        {
            RenkliKonsol.uyariYaz("Uyari: " + SEFER_DOSYASI + " bulunamadi, bos liste ile devam ediliyor.");
            return seferler;
        }
        try(BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8)))//StandardCharsets.UTF_8 türkçe harflerin sorunsuz yazılması için
        {
            String satir;
            while ((satir = okuyucu.readLine()) !=null)
            {
                satir = satir.trim();
                if(satir.isEmpty())
                {
                    continue;
                }
                String[] parcalar = satir.split(";");
                if(parcalar.length < 11)
                {
                    continue;
                }

                String tip = parcalar[0].trim().toUpperCase();
                String seferKodu = parcalar[1].trim();
                String kalkis = parcalar[2].trim();
                String varis = parcalar[3].trim();
                LocalDateTime kalkisZamani = LocalDateTime.parse(parcalar[4].trim());
                short sureDakika = Short.parseShort(parcalar[5].trim());
                double tabanFiyat = Double.parseDouble(parcalar[6].trim());
                byte satirSayisi = Byte.parseByte(parcalar[7].trim());
                byte sutunSayisi = Byte.parseByte(parcalar[8].trim());

                if("YHT".equals(tip))
                {
                    byte vagonSayisi = Byte.parseByte(parcalar[9].trim());
                    boolean yemekServisiVar = Boolean.parseBoolean(parcalar[10].trim());
                    seferler.add(new YHTSeferi(seferKodu, kalkis, varis, kalkisZamani, sureDakika,tabanFiyat, satirSayisi, sutunSayisi, vagonSayisi, yemekServisiVar));
                } else if ("OTOBUS".equals(tip))
                {
                    String firmaAdi = parcalar[9].trim();
                    char koridorTipi = parcalar[10].trim().charAt(0);
                    seferler.add(new OtobusSeferi(seferKodu, kalkis, varis, kalkisZamani, sureDakika,tabanFiyat, satirSayisi, sutunSayisi, firmaAdi, koridorTipi));
                }
            }
        } catch (IOException e){
            RenkliKonsol.hataYaz("Sefer dosyasi okunurken I/O hatasi olustu: " + e.getMessage());
        } catch (Exception e) {
            RenkliKonsol.hataYaz("Sefer verisi islenirken beklenmeyen hata olustu: " + e.getMessage());
        } finally {
        }

        return seferler;
    }
    public static void seferleriYaz(List<Sefer> seferler) {
        if (seferler == null) {
            return;
        }
        klasorHazirla();
        File dosya = new File(SEFER_DOSYASI);
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, StandardCharsets.UTF_8))) {
            for (Sefer sefer : seferler) {
                KoltukDurumu[][] harita = sefer.getKoltukHaritasi();
                int satirSayisi = (harita != null && harita.length > 0) ? harita.length : 8;
                int sutunSayisi = (harita != null && harita.length > 0 && harita[0] != null && harita[0].length > 0)
                        ? harita[0].length : 4;
                String zamanStr = sefer.getKalkisZamani() != null
                        ? sefer.getKalkisZamani().format(ZAMAN_FORMATI)
                        : LocalDateTime.now().format(ZAMAN_FORMATI);
                String satir;
                if (sefer instanceof YHTSeferi) {
                    // Merge sonrasi YHTSeferi getter'lari eklendiginde vagonSayisi ve yemekServisiVar oradan alinabilir.
                    satir = "YHT;" + sefer.getSeferKodu() + ";" + sefer.getKalkis() + ";" + sefer.getVaris()
                            + ";" + zamanStr + ";" + sefer.getSureDakika() + ";" + sefer.getTabanFiyat()
                            + ";" + satirSayisi + ";" + sutunSayisi + ";8;true";
                } else if (sefer instanceof OtobusSeferi) {
                    // Merge sonrasi OtobusSeferi getter'lari eklendiginde firmaAdi ve koridorTipi oradan alinabilir.
                    satir = "OTOBUS;" + sefer.getSeferKodu() + ";" + sefer.getKalkis() + ";" + sefer.getVaris()
                            + ";" + zamanStr + ";" + sefer.getSureDakika() + ";" + sefer.getTabanFiyat()
                            + ";" + satirSayisi + ";" + sutunSayisi + ";StandartTurizm;T";
                } else {
                    continue;
                }
                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            RenkliKonsol.hataYaz("Sefer dosyasi yazilirken I/O hatasi olustu: " + e.getMessage());
        } catch (Exception e) {
            RenkliKonsol.hataYaz("Seferler kaydedilirken beklenmeyen hata olustu: " + e.getMessage());
        }
    }
    public static List<Yolcu> yolculariOku() {
        List<Yolcu> yolcular = new ArrayList<>();
        File dosya = new File(YOLCU_DOSYASI);
        if (!dosya.exists()) {
            RenkliKonsol.uyariYaz("Uyari: " + YOLCU_DOSYASI + " bulunamadi, bos liste ile devam ediliyor.");
            return yolcular;
        }

        Scanner dosyaOkuyucu = null;
        try {
            dosyaOkuyucu = new Scanner(dosya, StandardCharsets.UTF_8);
            while (dosyaOkuyucu.hasNextLine()) {
                String satir = dosyaOkuyucu.nextLine().trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                if (parcalar.length < 4) {
                    continue;
                }

                long yolcuId = Long.parseLong(parcalar[0].trim());
                String adSoyad = parcalar[1].trim();
                String telefon = parcalar[2].trim();
                double acikBiletBakiyesi = Double.parseDouble(parcalar[3].trim());

                yolcular.add(new Yolcu(yolcuId, adSoyad, telefon, acikBiletBakiyesi));
            }
        } catch (IOException e) {
            RenkliKonsol.hataYaz("Yolcu dosyasi okunurken I/O hatasi olustu: " + e.getMessage());
        } catch (NoSuchElementException | NumberFormatException e) {
            RenkliKonsol.hataYaz("Yolcu dosyasi format hatasi: " + e.getMessage());
        } catch (Exception e) {
            RenkliKonsol.hataYaz("Yolcular okunurken beklenmeyen hata olustu: " + e.getMessage());
        } finally {
            if (dosyaOkuyucu != null) {
                dosyaOkuyucu.close();
            }
        }

        return yolcular;
    }

    public static void yolculariYaz(List<Yolcu> yolcular)
    {
        if(yolcular == null){
            return;
        }
        klasorHazirla();
        File dosya = new File(YOLCU_DOSYASI);

        try(BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, StandardCharsets.UTF_8))){
            for (Yolcu yolcu : yolcular) {
                String satir = yolcu.getYolcuId() + ";" + yolcu.getAdSoyad() + ";"
                        + yolcu.getTelefon() + ";" + yolcu.getAcikBiletBakiyesi();
                yazici.write(satir);
                yazici.newLine();
            }
        }catch (IOException e ){
            RenkliKonsol.hataYaz("Yolcu dosyasi yazilirken I/O hatasi olustu: " + e.getMessage());

        }catch (Exception e) {
            RenkliKonsol.hataYaz("Yolcular kaydedilirken beklenmeyen hata olustu: " + e.getMessage());
        }
    }

    public static List<Bilet> biletleriOku(List<Sefer> seferler, List<Yolcu> yolcular)
    {
        List<Bilet> biletler = new ArrayList<>();
        File dosya = new File(BILET_DOSYASI);
        if (!dosya.exists()) {
            return biletler;
        }
        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya, StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                if (parcalar.length < 7) {
                    continue;
                }

                String tur = parcalar[0].trim().toUpperCase();
                long biletId = Long.parseLong(parcalar[1].trim());
                long yolcuId = Long.parseLong(parcalar[2].trim());
                String seferKodu = parcalar[3].trim();
                int koltukNo = Integer.parseInt(parcalar[4].trim());
                char koltukSutun = parcalar[5].trim().charAt(0);
                boolean aktifMi = Boolean.parseBoolean(parcalar[6].trim());

                Yolcu yolcu = yolcuBul(yolcular, yolcuId);
                Sefer sefer = "YOK".equalsIgnoreCase(seferKodu) ? null : seferBul(seferler, seferKodu);
                if (yolcu == null) {
                    continue;
                }

                Bilet bilet = null;
                if ("STANDART".equals(tur) && sefer != null) {
                    bilet = new StandartBilet(biletId, yolcu, sefer, koltukNo, koltukSutun, aktifMi);
                } else if ("INDIRIMLI".equals(tur) && sefer != null && parcalar.length >= 8) {
                    float indirimOrani = Float.parseFloat(parcalar[7].trim());
                    bilet = new IndirimliBilet(biletId, yolcu, sefer, koltukNo, koltukSutun, indirimOrani);
                    bilet.setAktifMi(aktifMi);
                } else if ("ACIK".equals(tur) && parcalar.length >= 9) {
                    double deger = Double.parseDouble(parcalar[7].trim());
                    LocalDate sonKullanim = LocalDate.parse(parcalar[8].trim());
                    bilet = new AcikBilet(biletId, yolcu, sefer, koltukNo, koltukSutun, deger, sonKullanim);
                    bilet.setAktifMi(aktifMi);
                }

                if (bilet != null) {
                    biletler.add(bilet);
                    if (aktifMi && sefer != null && !(bilet instanceof AcikBilet) && koltukNo > 0) {
                        try {
                            sefer.koltukSat(koltukNo);
                        } catch (KoltukDoluException ignored) {
                            // Koltuk zaten dolu ise isleme devam edilir.
                        }
                    }
                }
            }
        } catch (IOException e) {
            RenkliKonsol.hataYaz("Bilet dosyasi okunurken I/O hatasi olustu: " + e.getMessage());
        } catch (Exception e) {
            RenkliKonsol.hataYaz("Bilet verisi islenirken beklenmeyen hata olustu: " + e.getMessage());
        }

        return biletler;
    }
    public static void biletleriYaz(List<Bilet> biletler)
    {
        if (biletler == null) {
            return;
        }
        klasorHazirla();
        File dosya = new File(BILET_DOSYASI);
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, StandardCharsets.UTF_8))) {
            for (Bilet bilet : biletler) {
                long yolcuId = bilet.getYolcu() != null ? bilet.getYolcu().getYolcuId() : 0L;
                String seferKodu = bilet.getSefer() != null ? bilet.getSefer().getSeferKodu() : "YOK";
                String satir;

                if (bilet instanceof IndirimliBilet) {
                    float indirimOrani = 0.20f;
                    if (bilet.getSefer() != null && bilet.getSefer().ucretHesapla() > 0) {
                        double oran = 1.0 - (bilet.ucretHesapla() / bilet.getSefer().ucretHesapla());
                        if (oran > 0.0 && oran < 1.0) {
                            indirimOrani = (float) oran;
                        }
                    }
                    satir = "INDIRIMLI;" + bilet.getBiletId() + ";" + yolcuId + ";" + seferKodu + ";"
                            + bilet.getKoltukNo() + ";" + bilet.getKoltukSutun() + ";"
                            + bilet.isAktifMi() + ";" + indirimOrani + ";-";
                } else if (bilet instanceof StandartBilet) {
                    satir = "STANDART;" + bilet.getBiletId() + ";" + yolcuId + ";" + seferKodu + ";"
                            + bilet.getKoltukNo() + ";" + bilet.getKoltukSutun() + ";"
                            + bilet.isAktifMi() + ";-;-";
                } else if (bilet instanceof AcikBilet) {
                    AcikBilet acikBilet = (AcikBilet) bilet;
                    String sonTarih = acikBilet.getSonKullanimTarihi() != null
                            ? acikBilet.getSonKullanimTarihi().toString()
                            : LocalDate.now().plusDays(90).toString();
                    satir = "ACIK;" + bilet.getBiletId() + ";" + yolcuId + ";" + seferKodu + ";"
                            + bilet.getKoltukNo() + ";" + bilet.getKoltukSutun() + ";"
                            + bilet.isAktifMi() + ";" + acikBilet.getDeger() + ";" + sonTarih;
                } else {
                    continue;
                }

                yazici.write(satir);
                yazici.newLine();
            }
        } catch (IOException e) {
            RenkliKonsol.hataYaz("Bilet dosyasi yazilirken I/O hatasi olustu: " + e.getMessage());
        } catch (Exception e) {
            RenkliKonsol.hataYaz("Biletler kaydedilirken beklenmeyen hata olustu: " + e.getMessage());
        }
    }
    private static void klasorHazirla() {
        File klasor = new File("data");
        if (!klasor.exists()) {
            klasor.mkdirs();
        }
    }
    private static Yolcu yolcuBul(List<Yolcu> yolcular, long yolcuId) {
        if (yolcular == null) {
            return null;
        }
        for (Yolcu yolcu : yolcular) {
            if (yolcu.getYolcuId() == yolcuId) {
                return yolcu;
            }
        }
        return null;
    }
    private static Sefer seferBul(List<Sefer> seferler, String seferKodu) {
        if (seferler == null) {
            return null;
        }
        for (Sefer sefer : seferler) {
            if (sefer.getSeferKodu().equalsIgnoreCase(seferKodu)) {
                return sefer;
            }
        }
        return null;
    }
}