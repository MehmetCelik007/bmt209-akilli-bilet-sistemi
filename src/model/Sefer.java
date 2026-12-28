package model;

import exception.GecersizVeriException;
import exception.KoltukDoluException;
import util.RenkliKonsol;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public abstract class Sefer implements Comparable<Sefer> {
    public static final double MAKS_FIYAT = 50000.0;
    public static final float KDV_ORANI = 0.20f;
    public static final short MIN_SURE_DAKIKA = 15;

    private static int seferSayaci = 0;

    private final String seferKodu;
    private String kalkis;
    private String varis;
    private LocalDateTime kalkisZamani;
    private short sureDakika;
    private double tabanFiyat;
    private byte satirSayisi;
    private byte sutunSayisi;
    private int kapasite;
    private char[] sutunHarfleri;
    private KoltukDurumu[][] koltukHaritasi;

    protected Sefer(String seferKodu, String kalkis, String varis, LocalDateTime kalkisZamani,
                    short sureDakika, double tabanFiyat, byte satirSayisi, byte sutunSayisi) {
        if (seferKodu == null || seferKodu.trim().isEmpty()) {
            throw new GecersizVeriException("Sefer kodu bos olamaz.");
        }
        if (satirSayisi < 1 || satirSayisi > 30 || sutunSayisi < 1 || sutunSayisi > 6) {
            throw new GecersizVeriException("Satir (1-30) veya sutun (1-6) sayisi gecersiz.");
        }
        this.seferKodu = seferKodu.trim().toUpperCase();
        setKalkis(kalkis);
        setVaris(varis);
        setKalkisZamani(kalkisZamani);
        setSureDakika(sureDakika);
        setTabanFiyat(tabanFiyat);
        this.satirSayisi = satirSayisi;
        this.sutunSayisi = sutunSayisi;
        this.kapasite = satirSayisi * sutunSayisi;

        // Tek boyutlu dizi ile sutun harflerini (A, B, C...) olustur
        this.sutunHarfleri = new char[sutunSayisi];
        for (int j = 0; j < sutunSayisi; j++) {
            this.sutunHarfleri[j] = (char) ('A' + j);
        }

        // 2D koltuk matrisini BOS olarak baslat
        this.koltukHaritasi = new KoltukDurumu[satirSayisi][sutunSayisi];
        for (int i = 0; i < satirSayisi; i++) {
            for (int j = 0; j < sutunSayisi; j++) {
                this.koltukHaritasi[i][j] = KoltukDurumu.BOS;
            }
        }
        seferSayaci++;
    }

    public abstract double ucretHesapla();
    public abstract String seferTipiAdi();

    public static int getSeferSayaci() {
        return seferSayaci;
    }

    public static String yeniSeferKodu(String onek) {
        String temizOnek = (onek == null || onek.trim().isEmpty()) ? "SFR" : onek.trim().toUpperCase();
        return temizOnek + (100 + seferSayaci + 1);
    }

    // Alt siniflar ve paket ici kullanim icin koltuk indeks hesabi
    protected int[] koltukIndeksHesapla(int koltukNo) {
        if (koltukNo < 1 || koltukNo > kapasite) {
            throw new GecersizVeriException("Koltuk numarasi 1-" + kapasite + " araliginda olmalidir.");
        }
        int satir = (koltukNo - 1) / sutunSayisi;
        int sutun = (koltukNo - 1) % sutunSayisi;
        return new int[]{satir, sutun};
    }

    public char koltukSutunBul(int koltukNo) {
        int[] indeks = koltukIndeksHesapla(koltukNo);
        return sutunHarfleri[indeks[1]];
    }

    // Ayni koltugun eszamanli satilmasini onlemek icin synchronized
    public synchronized void koltukSat(int koltukNo) throws KoltukDoluException {
        int[] indeks = koltukIndeksHesapla(koltukNo);
        int satir = indeks[0];
        int sutun = indeks[1];
        if (koltukHaritasi[satir][sutun] != KoltukDurumu.BOS) {
            throw new KoltukDoluException(seferKodu + " seferinde " + koltukNo
                    + " nolu koltuk musait degil (" + koltukHaritasi[satir][sutun] + ").");
        }
        koltukHaritasi[satir][sutun] = KoltukDurumu.DOLU;
    }

    public synchronized void koltukBosalt(int koltukNo) {
        int[] indeks = koltukIndeksHesapla(koltukNo);
        koltukHaritasi[indeks[0]][indeks[1]] = KoltukDurumu.BOS;
    }

    public int bosKoltukSayisi() {
        int bosSayisi = 0;
        for (KoltukDurumu[] satir : koltukHaritasi) {
            for (KoltukDurumu durum : satir) {
                if (durum != KoltukDurumu.BOS) {
                    continue;
                }
                bosSayisi++;
            }
        }
        return bosSayisi;
    }

    public String sureFormatla() {
        int saat = sureDakika / 60;
        int dakika = sureDakika % 60;
        return saat + " sa " + dakika + " dk";
    }

    public void koltukHaritasiYazdir() {
        System.out.print("\n" + seferKodu + " (" + seferTipiAdi() + ") Koltuk Haritasi:\n   ");
        for (char harf : sutunHarfleri) {
            System.out.print("  " + harf + "  ");
        }
        System.out.println();

        int koltukNo = 1;
        for (int i = 0; i < satirSayisi; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < sutunSayisi; j++) {
                KoltukDurumu durum = koltukHaritasi[i][j];
                String renk = (durum == KoltukDurumu.BOS) ? RenkliKonsol.YESIL
                        : (durum == KoltukDurumu.REZERVE ? RenkliKonsol.SARI : RenkliKonsol.KIRMIZI);
                System.out.print(renk + String.format("[%2d] ", koltukNo) + RenkliKonsol.SIFIRLA);
                koltukNo++;
            }
            System.out.println();
        }
        System.out.println(RenkliKonsol.YESIL + "[Yesil: BOS] " + RenkliKonsol.SARI + "[Sari: REZERVE] "
                + RenkliKonsol.KIRMIZI + "[Kirmizi: DOLU]" + RenkliKonsol.SIFIRLA + "\n");
    }

    public String getSeferKodu() {
        return seferKodu;
    }

    public String getKalkis() {
        return kalkis;
    }

    public void setKalkis(String kalkis) {
        if (kalkis == null || kalkis.trim().isEmpty()) {
            throw new GecersizVeriException("Kalkis sehri bos olamaz.");
        }
        this.kalkis = kalkis.trim();
    }

    public String getVaris() {
        return varis;
    }

    public void setVaris(String varis) {
        if (varis == null || varis.trim().isEmpty()) {
            throw new GecersizVeriException("Varis sehri bos olamaz.");
        }
        this.varis = varis.trim();
    }

    public LocalDateTime getKalkisZamani() {
        return kalkisZamani;
    }

    public void setKalkisZamani(LocalDateTime kalkisZamani) {
        if (kalkisZamani == null) {
            throw new GecersizVeriException("Kalkis zamani null olamaz.");
        }
        this.kalkisZamani = kalkisZamani;
    }

    public short getSureDakika() {
        return sureDakika;
    }

    public void setSureDakika(short sureDakika) {
        if (sureDakika < MIN_SURE_DAKIKA || sureDakika > 2000) {
            throw new GecersizVeriException("Sefer suresi 15-2000 dakika araliginda olmalidir.");
        }
        this.sureDakika = sureDakika;
    }

    public double getTabanFiyat() {
        return tabanFiyat;
    }

    public void setTabanFiyat(double tabanFiyat) {
        if (tabanFiyat <= 0 || tabanFiyat > MAKS_FIYAT) {
            throw new GecersizVeriException("Taban fiyat 0 ile " + MAKS_FIYAT + " arasinda olmalidir.");
        }
        this.tabanFiyat = tabanFiyat;
    }

    public byte getSatirSayisi() {
        return satirSayisi;
    }

    public byte getSutunSayisi() {
        return sutunSayisi;
    }

    public int getKapasite() {
        return kapasite;
    }

    public char[] getSutunHarfleri() {
        return sutunHarfleri.clone();
    }

    public KoltukDurumu[][] getKoltukHaritasi() {
        return koltukHaritasi;
    }

    // Dogal siralama: once kalkis zamani, esitse sefer kodu
    @Override
    public int compareTo(Sefer diger) {
        if (diger == null) {
            return -1;
        }
        int tarihKarsilastirma = this.kalkisZamani.compareTo(diger.kalkisZamani);
        if (tarihKarsilastirma != 0) {
            return tarihKarsilastirma;
        }
        return this.seferKodu.compareTo(diger.seferKodu);
    }

    // Ayni sefer kodunun tekrar eklenmesini engellemek icin equals/hashCode
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Sefer)) {
            return false;
        }
        Sefer diger = (Sefer) o;
        return this.seferKodu.equalsIgnoreCase(diger.seferKodu);
    }

    @Override
    public int hashCode() {
        return seferKodu.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        int tamUcret = (int) ucretHesapla();
        return String.format("[%s] %s | %s -> %s | %s (%s) | %.2f TL (~%d TL) | Bos: %d/%d",
                seferKodu, seferTipiAdi(), kalkis, varis, kalkisZamani.format(fmt),
                sureFormatla(), ucretHesapla(), tamUcret, bosKoltukSayisi(), kapasite);
    }
}