package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class StandartBilet extends Bilet implements AcikBileteCevrilebilir, IptalEdilebilir {
    private static final int IPTAL_MIN_SAAT = 2;
    private static final double IADE_ORANI = 0.85;

    public StandartBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun, boolean aktifMi) {
        super(biletId, yolcu, sefer, koltukNo, koltukSutun, aktifMi);
    }

    public StandartBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun) {
        this(biletId, yolcu, sefer, koltukNo, koltukSutun, true);
    }

    @Override
    public String biletTuruAdi() {
        return "Standart";
    }

    @Override
    protected String kodOnEkiUret() {
        return "STD";
    }

    @Override
    public double ucretHesapla() {
        return getSefer() != null ? getSefer().ucretHesapla() : 0.0;
    }

    private boolean sureUygunMu() {
        Sefer sefer = getSefer();
        if (!isAktifMi() || sefer == null || sefer.getKalkisZamani() == null) {
            return false;
        }
        return LocalDateTime.now().isBefore(sefer.getKalkisZamani().minusHours(IPTAL_MIN_SAAT));
    }

    @Override
    public boolean cevrilebilirMi() {
        return sureUygunMu();
    }

    @Override
    public double acikBiletDegeriHesapla() {
        return ucretHesapla();
    }

    @Override
    public AcikBilet acikBileteCevir() {
        if (!cevrilebilirMi()) {
            return null;
        }
        double deger = acikBiletDegeriHesapla();
        long yeniAcikId = getBiletId() + 1000L;
        AcikBilet acikBilet = new AcikBilet(
                yeniAcikId,
                getYolcu(),
                null,
                0,
                '-',
                deger,
                LocalDate.now().plusDays(90)
        );
        setAktifMi(false);
        if (getKoltukNo() > 0) {
            getSefer().koltukBosalt(getKoltukNo());
        }
        getYolcu().bakiyeEkle(deger);
        return acikBilet;
    }

    @Override
    public boolean iptalEdilebilirMi() {
        return sureUygunMu();
    }

    @Override
    public double iadeTutariHesapla() {
        return iptalEdilebilirMi() ? ucretHesapla() * IADE_ORANI : 0.0;
    }

    @Override
    public boolean iptalEt() {
        if (!iptalEdilebilirMi()) {
            return false;
        }
        setAktifMi(false);
        if (getKoltukNo() > 0) {
            getSefer().koltukBosalt(getKoltukNo());
        }
        return true;
    }

    @Override
    public String toString() {
        return super.toString() + " | Cevrilebilir: " + (cevrilebilirMi() ? "Evet" : "Hayir");
    }
}