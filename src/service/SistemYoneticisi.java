package service;

import model.Bilet;
import model.Sefer;
import model.Yolcu;
import util.DosyaIslemleri;
import util.RenkliKonsol;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SistemYoneticisi {
    public static final String SISTEM_BASLIK;
    public static final int VARSAYILAN_ACIK_BILET_GUN;
    public static final int VARSAYILAN_IPTAL_MIN_SAAT;

    private static SistemYoneticisi instance;

    private final List<Sefer> seferler;
    private final Set<Yolcu> yolcular;
    private final Map<Yolcu, List<Bilet>> yolcuBiletleri;

    private long sonrakiBiletId = 1L;
    private long sonrakiYolcuId = 1004L;

    static {
        SISTEM_BASLIK = "BMT-209 Akilli Sehirlerarasi Seyahat ve Acik Bilet Yonetimi Sistemi";
        VARSAYILAN_ACIK_BILET_GUN = 90;
        VARSAYILAN_IPTAL_MIN_SAAT = 2;
    }

    private SistemYoneticisi() {
        this.seferler = new ArrayList<>();
        this.yolcular = new HashSet<>();
        this.yolcuBiletleri = new HashMap<>();
    }

    public static synchronized SistemYoneticisi getInstance() {
        if (instance == null) {
            instance = new SistemYoneticisi();
        }
        return instance;
    }

    public void verileriYukle() {
        seferler.clear();
        yolcular.clear();
        yolcuBiletleri.clear();

        List<Sefer> okunanSeferler = DosyaIslemleri.seferleriOku();
        List<Yolcu> okunanYolcular = DosyaIslemleri.yolculariOku();
        List<Bilet> okunanBiletler = DosyaIslemleri.biletleriOku(okunanSeferler, okunanYolcular);

        seferler.addAll(okunanSeferler);

        long enBuyukYolcuId = 1000L;
        for (Yolcu yolcu : okunanYolcular) {
            yolcular.add(yolcu);
            yolcuBiletleri.put(yolcu, new ArrayList<>());
            if (yolcu.getYolcuId() > enBuyukYolcuId) {
                enBuyukYolcuId = yolcu.getYolcuId();
            }
        }
        this.sonrakiYolcuId = enBuyukYolcuId + 1L;

        long enBuyukBiletId = 0L;
        for (Bilet bilet : okunanBiletler) {
            Yolcu yolcu = bilet.getYolcu();
            if (yolcu != null) {
                biletiKaydet(yolcu, bilet);
            }
            if (bilet.getBiletId() > enBuyukBiletId) {
                enBuyukBiletId = bilet.getBiletId();
            }
        }
        this.sonrakiBiletId = enBuyukBiletId + 1L;

        RenkliKonsol.bilgiYaz("Veriler yuklendi -> Sefer: " + seferler.size()
                + ", Yolcu: " + yolcular.size()
                + ", Bilet: " + okunanBiletler.size());
    }

    public synchronized void verileriKaydet() {
        DosyaIslemleri.seferleriYaz(seferler);
        DosyaIslemleri.yolculariYaz(new ArrayList<>(yolcular));
        DosyaIslemleri.biletleriYaz(tumBiletleriGetir());
    }

    public void biletiKaydet(Yolcu yolcu, Bilet bilet) {
        if (yolcu == null || bilet == null) {
            return;
        }
        yolcular.add(yolcu);
        List<Bilet> liste = yolcuBiletleri.get(yolcu);
        if (liste == null) {
            liste = new ArrayList<>();
            yolcuBiletleri.put(yolcu, liste);
        }
        if (!liste.contains(bilet)) {
            liste.add(bilet);
        }
    }

    public Yolcu yolcuBul(long yolcuId) {
        for (Yolcu yolcu : yolcular) {
            if (yolcu.getYolcuId() == yolcuId) {
                return yolcu;
            }
        }
        return null;
    }

    public Yolcu yolcuEkle(String adSoyad, String telefon) {
        Yolcu yeniYolcu = new Yolcu(yeniYolcuIdUret(), adSoyad, telefon, 0.0);
        yolcular.add(yeniYolcu);
        yolcuBiletleri.put(yeniYolcu, new ArrayList<>());
        return yeniYolcu;
    }

    public List<Bilet> yolcuBiletleriniGetir(Yolcu yolcu) {
        if (yolcu == null) {
            return new ArrayList<>();
        }
        List<Bilet> liste = yolcuBiletleri.get(yolcu);
        return liste != null ? liste : new ArrayList<>();
    }

    public List<Bilet> tumBiletleriGetir() {
        List<Bilet> tumu = new ArrayList<>();
        for (Map.Entry<Yolcu, List<Bilet>> giris : yolcuBiletleri.entrySet()) {
            if (giris.getValue() != null) {
                tumu.addAll(giris.getValue());
            }
        }
        return tumu;
    }

    public synchronized long yeniBiletIdUret() {
        return sonrakiBiletId++;
    }

    public synchronized long yeniYolcuIdUret() {
        return sonrakiYolcuId++;
    }

    @Override
    public String toString() {
        return SISTEM_BASLIK + " [Sefer=" + seferler.size() + ", Yolcu=" + yolcular.size() + "]";
    }

    public List<Sefer> getSeferler() {
        return seferler;
    }

    public Set<Yolcu> getYolcular() {
        return yolcular;
    }

    public Map<Yolcu, List<Bilet>> getYolcuBiletleri() {
        return yolcuBiletleri;
    }

    public class RaporOlusturucu {
        public String ozetRaporUret() {
            int toplamBilet = 0;
            int aktifBilet = 0;
            double toplamGelir = 0.0;
            double toplamAcikBakiye = 0.0;

            for (Yolcu yolcu : yolcular) {
                toplamAcikBakiye += yolcu.getAcikBiletBakiyesi();
            }

            for (Map.Entry<Yolcu, List<Bilet>> giris : yolcuBiletleri.entrySet()) {
                List<Bilet> liste = giris.getValue();
                if (liste == null) {
                    continue;
                }
                for (Bilet bilet : liste) {
                    toplamBilet++;
                    if (bilet.isAktifMi()) {
                        aktifBilet++;
                        toplamGelir += bilet.ucretHesapla();
                    }
                }
            }

            return "\n=== SISTEM OZET RAPORU ===\n"
                    + "Toplam Sefer       : " + seferler.size() + "\n"
                    + "Kayitli Yolcu      : " + yolcular.size() + "\n"
                    + "Toplam Bilet       : " + toplamBilet + " (Aktif: " + aktifBilet + ")\n"
                    + "Aktif Bilet Tutari : " + String.format("%.2f", toplamGelir) + " TL\n"
                    + "Toplam Acik Bakiye : " + String.format("%.2f", toplamAcikBakiye) + " TL\n";
        }
    }
}