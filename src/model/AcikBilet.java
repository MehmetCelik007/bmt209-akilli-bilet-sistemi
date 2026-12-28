package model;

import exception.GecersizVeriException;

import java.time.LocalDate;

public class AcikBilet extends Bilet implements IptalEdilebilir {
    private static final double ACIK_IADE_ORANI = 0.80;

    private double deger;
    private LocalDate sonKullanimTarihi;

    public AcikBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun,
                     double deger, LocalDate sonKullanimTarihi) {
        super(biletId, yolcu, sefer, koltukNo, koltukSutun, true);
        setDeger(deger);
        setSonKullanimTarihi(sonKullanimTarihi);
    }

    @Override
    public String biletTuruAdi() {
        return "Acik";
    }

    @Override
    protected String kodOnEkiUret() {
        return "ACK";
    }

    @Override
    public double ucretHesapla() {
        return deger;
    }

    public boolean suresiDolduMu() {
        return LocalDate.now().isAfter(sonKullanimTarihi);
    }

    @Override
    public boolean iptalEdilebilirMi() {
        return isAktifMi() && !suresiDolduMu();
    }

    @Override
    public double iadeTutariHesapla() {
        return iptalEdilebilirMi() ? deger * ACIK_IADE_ORANI : 0.0;
    }

    @Override
    public boolean iptalEt() {
        if (!iptalEdilebilirMi()) {
            return false;
        }
        // Bakiye dusumunu BiletServisi yaptigi icin yalniz pasife alinir
        setAktifMi(false);
        return true;
    }

    public double getDeger() {
        return deger;
    }

    public void setDeger(double deger) {
        if (deger <= 0.0) {
            throw new GecersizVeriException("Acik bilet degeri pozitif olmalidir.");
        }
        this.deger = deger;
    }

    public LocalDate getSonKullanimTarihi() {
        return sonKullanimTarihi;
    }

    public void setSonKullanimTarihi(LocalDate sonKullanimTarihi) {
        if (sonKullanimTarihi == null) {
            throw new GecersizVeriException("Son kullanim tarihi null olamaz.");
        }
        this.sonKullanimTarihi = sonKullanimTarihi;
    }

    @Override
    public String toString() {
        return super.toString() + " | Son Kullanim: " + sonKullanimTarihi
                + " | Sure: " + (suresiDolduMu() ? "Doldu" : "Gecerli");
    }
}