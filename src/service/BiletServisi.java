package service;

import exception.KoltukDoluException;
import exception.SeferBulunamadiException;
import model.AcikBilet;
import model.Bilet;
import model.IndirimliBilet;
import model.IptalEdilebilir;
import model.KoltukDurumu;
import model.OtobusSeferi;
import model.Sefer;
import model.StandartBilet;
import model.YHTSeferi;
import model.Yolcu;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BiletServisi {
    public static final DateTimeFormatter TARIH_FORMATI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final SistemYoneticisi yonetici;

    public BiletServisi() {
        this.yonetici = SistemYoneticisi.getInstance();
    }

    // Paket ici (default) erisimli metot
    boolean koltukDurumDogrula(Sefer sefer, int koltukNo) {
        if (sefer == null || koltukNo <= 0) {
            return false;
        }
        KoltukDurumu[][] harita = sefer.getKoltukHaritasi();
        if (harita == null || harita.length == 0 || harita[0] == null || harita[0].length == 0) {
            return false;
        }
        int sutunSayisi = harita[0].length;
        int toplamKoltuk = harita.length * sutunSayisi;
        if (koltukNo > toplamKoltuk) {
            return false;
        }

        int indeks = koltukNo - 1;
        int satir = indeks / sutunSayisi;
        int sutun = indeks % sutunSayisi;
        KoltukDurumu durum = harita[satir][sutun];
        if (durum == null) {
            return false;
        }
        String durumMetni = durum.toString().toUpperCase(Locale.ROOT);
        return durumMetni.contains("BOS") || durumMetni.contains("BOŞ");
    }

    public List<Sefer> seferAra(String kalkis, String varis) {
        List<Sefer> bulunanlar = new ArrayList<>();
        String arananKalkis = metinNormalizeEt(kalkis);
        String arananVaris = metinNormalizeEt(varis);

        for (Sefer sefer : yonetici.getSeferler()) {
            String seferKalkis = metinNormalizeEt(sefer.getKalkis());
            String seferVaris = metinNormalizeEt(sefer.getVaris());
            if (seferKalkis.contains(arananKalkis) && seferVaris.contains(arananVaris)) {
                bulunanlar.add(sefer);
            }
        }
        return bulunanlar;
    }

    public Sefer seferBul(String seferKodu) throws SeferBulunamadiException {
        if (seferKodu == null || seferKodu.trim().isEmpty()) {
            throw new SeferBulunamadiException("Sefer kodu bos olamaz.");
        }
        String aranan = seferKodu.trim().toUpperCase(Locale.ROOT);
        for (Sefer sefer : yonetici.getSeferler()) {
            if (sefer.getSeferKodu().equalsIgnoreCase(aranan)
                    || sefer.getSeferKodu().toUpperCase(Locale.ROOT).startsWith(aranan)) {
                return sefer;
            }
        }
        throw new SeferBulunamadiException("Sefer bulunamadi: " + aranan);
    }

    public Bilet biletSat(Yolcu yolcu, Sefer sefer, int koltukNo) throws KoltukDoluException {
        return biletSatIc(yolcu, sefer, koltukNo, 0.0f);
    }

    public Bilet biletSat(Yolcu yolcu, Sefer sefer, int koltukNo, float indirimOrani) throws KoltukDoluException {
        float gecerliOran = indirimOrani;
        if (gecerliOran < 0.0f || gecerliOran >= 1.0f) {
            gecerliOran = 0.0f;
        }
        return biletSatIc(yolcu, sefer, koltukNo, gecerliOran);
    }

    private Bilet biletSatIc(Yolcu yolcu, Sefer sefer, int koltukNo, float indirimOrani) throws KoltukDoluException {
        if (yolcu == null || sefer == null) {
            throw new IllegalArgumentException("Yolcu ve sefer bilgileri bos olamaz.");
        }

        // Wrapper siniflari  ve autoboxing/unboxing
        Integer koltukNesne = Integer.valueOf(koltukNo);
        int dogrulananKoltuk = koltukNesne;

        KoltukDurumu[][] harita = sefer.getKoltukHaritasi();
        if (harita != null && harita.length > 0 && !koltukDurumDogrula(sefer, dogrulananKoltuk)) {
            throw new KoltukDoluException("Koltuk secilemez veya dolu: " + dogrulananKoltuk);
        }

        sefer.koltukSat(dogrulananKoltuk);

        char koltukSutun = koltukSutunHesapla(sefer, dogrulananKoltuk);
        Long biletIdNesne = Long.valueOf(yonetici.yeniBiletIdUret());
        long biletId = biletIdNesne;

        Bilet yeniBilet;
        if (indirimOrani > 0.0f) {
            yeniBilet = new IndirimliBilet(biletId, yolcu, sefer, dogrulananKoltuk, koltukSutun, indirimOrani);
        } else {
            yeniBilet = new StandartBilet(biletId, yolcu, sefer, dogrulananKoltuk, koltukSutun, true);
        }

        // Implicit (genisleyen) ve explicit (daralan) tip donusumu
        double sureDouble = sefer.getSureDakika();
        Double ucretNesne = Double.valueOf(yeniBilet.ucretHesapla());
        int yuvarlakUcret = (int) ucretNesne.doubleValue();
        if (sureDouble < 0 || yuvarlakUcret < 0) {
            // Veri tutarliligi kontrolu
            throw new IllegalStateException("Gecersiz sure veya ucret hesaplandi.");
        }

        yonetici.biletiKaydet(yolcu, yeniBilet);
        return yeniBilet;
    }

    public AcikBilet acikBileteDonustur(StandartBilet bilet) {
        if (bilet == null || !bilet.isAktifMi()) {
            return null;
        }
        Sefer sefer = bilet.getSefer();
        Yolcu yolcu = bilet.getYolcu();
        if (sefer == null || yolcu == null) {
            return null;
        }
        if (!iptalSuresiUygunMu(sefer) || !bilet.cevrilebilirMi()) {
            return null;
        }

        double eskiBakiye = yolcu.getAcikBiletBakiyesi();
        AcikBilet acikBilet = bilet.acikBileteCevir();
        if (acikBilet == null) {
            return null;
        }

        bilet.setAktifMi(false);
        sefer.koltukBosalt(bilet.getKoltukNo());

        // Cift eklemeyi onle: StandartBilet.acikBileteCevir() bakiyeyi artirmadiysa ekle
        if (Double.compare(yolcu.getAcikBiletBakiyesi(), eskiBakiye) == 0) {
            yolcu.setAcikBiletBakiyesi(eskiBakiye + acikBilet.getDeger());
        }

        Map<Yolcu, List<Bilet>> biletHaritasi = yonetici.getYolcuBiletleri();
        List<Bilet> yolcuListesi = biletHaritasi.get(yolcu);
        if (yolcuListesi == null) {
            yolcuListesi = new ArrayList<>();
            biletHaritasi.put(yolcu, yolcuListesi);
        }
        int eskiIndeks = yolcuListesi.indexOf(bilet);
        if (eskiIndeks >= 0) {
            yolcuListesi.set(eskiIndeks, bilet);
        }
        yolcuListesi.add(acikBilet);
        biletHaritasi.replace(yolcu, yolcuListesi);

        return acikBilet;
    }

    public boolean acikBiletKullan(AcikBilet acikBilet, Sefer yeniSefer, int koltukNo) throws KoltukDoluException {
        if (acikBilet == null || yeniSefer == null || !acikBilet.isAktifMi()) {
            return false;
        }
        Yolcu yolcu = acikBilet.getYolcu();
        if (yolcu == null) {
            return false;
        }
        if (acikBilet.getSonKullanimTarihi() != null && LocalDate.now().isAfter(acikBilet.getSonKullanimTarihi())) {
            return false;
        }

        KoltukDurumu[][] harita = yeniSefer.getKoltukHaritasi();
        if (harita != null && harita.length > 0 && !koltukDurumDogrula(yeniSefer, koltukNo)) {
            throw new KoltukDoluException("Koltuk secilemez veya dolu: " + koltukNo);
        }

        yeniSefer.koltukSat(koltukNo);

        double yeniUcret = yeniSefer.ucretHesapla();
        double kullanilacakTutar = Math.min(acikBilet.getDeger(), yeniUcret);
        double kalanBakiye = Math.max(0.0, yolcu.getAcikBiletBakiyesi() - kullanilacakTutar);
        yolcu.setAcikBiletBakiyesi(kalanBakiye);

        acikBilet.setAktifMi(false);
        char koltukSutun = koltukSutunHesapla(yeniSefer, koltukNo);
        StandartBilet yeniBilet = new StandartBilet(
                yonetici.yeniBiletIdUret(), yolcu, yeniSefer, koltukNo, koltukSutun, true
        );

        yonetici.biletiKaydet(yolcu, yeniBilet);
        List<Bilet> liste = yonetici.getYolcuBiletleri().get(yolcu);
        if (liste != null) {
            yonetici.getYolcuBiletleri().replace(yolcu, liste);
        }
        return true;
    }

    public boolean biletIptalEt(Bilet bilet) {
        if (bilet == null || !bilet.isAktifMi()) {
            return false;
        }
        if (!(bilet instanceof IptalEdilebilir)) {
            return false;
        }
        Sefer sefer = bilet.getSefer();
        if (!(bilet instanceof AcikBilet) && sefer != null && !iptalSuresiUygunMu(sefer)) {
            return false;
        }

        IptalEdilebilir iptalEdilebilir = (IptalEdilebilir) bilet;
        if (!iptalEdilebilir.iptalEdilebilirMi()) {
            return false;
        }

        double iadeTutari = iptalEdilebilir.iadeTutariHesapla();
        boolean sonuc = iptalEdilebilir.iptalEt();
        if (!sonuc) {
            return false;
        }

        bilet.setAktifMi(false);
        if (bilet instanceof AcikBilet) {
            AcikBilet acik = (AcikBilet) bilet;
            Yolcu yolcu = acik.getYolcu();
            if (yolcu != null && iadeTutari >= 0) {
                yolcu.setAcikBiletBakiyesi(Math.max(0.0, yolcu.getAcikBiletBakiyesi() - acik.getDeger()));
            }
        } else if (sefer != null) {
            sefer.koltukBosalt(bilet.getKoltukNo());
        }
        return true;
    }

    public void seferEkle(Sefer sefer) {
        if (sefer == null) {
            return;
        }
        List<Sefer> seferler = yonetici.getSeferler();
        if (!seferler.contains(sefer)) {
            seferler.add(sefer);
        }
    }

    public boolean seferSil(String seferKodu) {
        List<Sefer> seferler = yonetici.getSeferler();
        Sefer silinecek = null;
        for (Sefer sefer : seferler) {
            if (sefer.getSeferKodu().equalsIgnoreCase(seferKodu.trim())) {
                silinecek = sefer;
                break;
            }
        }
        if (silinecek != null) {
            return seferler.remove(silinecek);
        }
        return false;
    }

    public List<Sefer> seferleriSirala(int kriter) {
        List<Sefer> kopya = new ArrayList<>(yonetici.getSeferler());
        if (kriter == 1) {
            Collections.sort(kopya);
        } else if (kriter == 2) {
            kopya.sort(new FiyataGoreComparator());
        } else if (kriter == 3) {
            kopya.sort(new SaateGoreComparator());
        } else {
            // Anonim sinif Comparator (sureye gore artan siralama)
            kopya.sort(new Comparator<Sefer>() {
                @Override
                public int compare(Sefer s1, Sefer s2) {
                    return Short.compare(s1.getSureDakika(), s2.getSureDakika());
                }
            });
        }
        return kopya;
    }

    public Bilet biletBul(long biletId) {
        for (Map.Entry<Yolcu, List<Bilet>> giris : yonetici.getYolcuBiletleri().entrySet()) {
            List<Bilet> liste = giris.getValue();
            if (liste == null) {
                continue;
            }
            for (int i = 0; i < liste.size(); i++) {
                Bilet bilet = liste.get(i);
                if (bilet.getBiletId() == biletId) {
                    return bilet;
                }
            }
        }
        return null;
    }

    public String seferOzellikMetni(Sefer sefer) {
        if (sefer instanceof YHTSeferi) {
            YHTSeferi yht = (YHTSeferi) sefer;
            // Merge sonrasi getVagonSayisi() ve isYemekServisiVar() eklendiginde buraya yazilabilir.
            return yht.seferTipiAdi() + " (Yuksek Hizli Tren)";
        } else if (sefer instanceof OtobusSeferi) {
            OtobusSeferi otobus = (OtobusSeferi) sefer;
            // Merge sonrasi getFirmaAdi() ve getKoridorTipi() eklendiginde buraya yazilabilir.
            return otobus.seferTipiAdi() + " (Sehirlerarasi Otobus)";
        }
        return sefer != null ? sefer.seferTipiAdi() : "";
    }

    public boolean iptalSuresiUygunMu(Sefer sefer) {
        if (sefer == null || sefer.getKalkisZamani() == null) {
            return false;
        }
        LocalDateTime sinir = sefer.getKalkisZamani().minusHours(SistemYoneticisi.VARSAYILAN_IPTAL_MIN_SAAT);
        return LocalDateTime.now().isBefore(sinir);
    }

    public String tarihFormatla(LocalDateTime tarih) {
        return tarih != null ? tarih.format(TARIH_FORMATI) : "-";
    }

    public String pnrKisalt(String pnr) {
        if (pnr == null) {
            return "";
        }
        String temiz = pnr.trim();
        if (temiz.contains("-")) {
            String[] parcalar = temiz.split("-");
            return parcalar[0];
        }
        return temiz.length() > 6 ? temiz.substring(0, 6) : temiz;
    }

    private String metinNormalizeEt(String metin) {
        if (metin == null) {
            return "";
        }
        return metin.trim()
                .replace('İ', 'I')
                .replace('ı', 'i')
                .replace('ğ', 'g')
                .replace('Ğ', 'G')
                .replace('ş', 's')
                .replace('Ş', 'S')
                .replace('ö', 'o')
                .replace('Ö', 'O')
                .replace('ü', 'u')
                .replace('Ü', 'U')
                .replace('ç', 'c')
                .replace('Ç', 'C')
                .toLowerCase(Locale.ROOT)
                .toUpperCase(Locale.ROOT);
    }

    private char koltukSutunHesapla(Sefer sefer, int koltukNo) {
        KoltukDurumu[][] harita = sefer.getKoltukHaritasi();
        int sutunSayisi = (harita != null && harita.length > 0 && harita[0] != null && harita[0].length > 0)
                ? harita[0].length : 4;
        int sutunIndeks = (koltukNo - 1) % sutunSayisi;
        return (char) ('A' + sutunIndeks);
    }
}