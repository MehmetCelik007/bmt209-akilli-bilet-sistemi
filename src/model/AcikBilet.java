package model;

import java.time.LocalDate;

public class AcikBilet extends Bilet implements IptalEdilebilir {
    public AcikBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun,
                     double deger, LocalDate sonKullanimTarihi) {
        super(biletId, yolcu, sefer, koltukNo, koltukSutun, true);
    }

    @Override public String biletTuruAdi() { return "Acik"; }
    @Override public double ucretHesapla() { return 0.0; }
    @Override public boolean iptalEdilebilirMi() { return false; }
    @Override public boolean iptalEt() { return false; }
    @Override public double iadeTutariHesapla() { return 0.0; }

    public double getDeger() { return 0.0; }
    public LocalDate getSonKullanimTarihi() { return null; }
}