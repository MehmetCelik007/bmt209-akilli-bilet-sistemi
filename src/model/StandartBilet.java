package model;

public class StandartBilet extends Bilet implements AcikBileteCevrilebilir, IptalEdilebilir {
    public StandartBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun, boolean aktifMi) {
        super(biletId, yolcu, sefer, koltukNo, koltukSutun, aktifMi);
    }

    public StandartBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun) {
        this(biletId, yolcu, sefer, koltukNo, koltukSutun, true);
    }

    @Override public String biletTuruAdi() { return "Standart"; }
    @Override public double ucretHesapla() { return 0.0; }
    @Override public boolean cevrilebilirMi() { return false; }
    @Override public AcikBilet acikBileteCevir() { return null; }
    @Override public double acikBiletDegeriHesapla() { return 0.0; }
    @Override public boolean iptalEdilebilirMi() { return false; }
    @Override public boolean iptalEt() { return false; }
    @Override public double iadeTutariHesapla() { return 0.0; }
}