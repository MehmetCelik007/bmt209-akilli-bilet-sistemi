package model;

import exception.GecersizVeriException;

public abstract class Bilet {
    private static int biletSayaci = 0;

    private final long biletId;
    private Yolcu yolcu;
    private Sefer sefer;
    private int koltukNo;
    private char koltukSutun;
    private boolean aktifMi;

    protected Bilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun, boolean aktifMi) {
        if (biletId <= 0) {
            throw new GecersizVeriException("Bilet ID pozitif olmalidir.");
        }
        if (yolcu == null) {
            throw new GecersizVeriException("Yolcu bilgisi bos olamaz.");
        }
        if (koltukNo < 0) {
            throw new GecersizVeriException("Koltuk numarasi negatif olamaz.");
        }
        this.biletId = biletId;
        this.yolcu = yolcu;
        this.sefer = sefer;
        this.koltukNo = koltukNo;
        this.koltukSutun = Character.toUpperCase(koltukSutun);
        this.aktifMi = aktifMi;
        biletSayaci++;
    }

    public abstract String biletTuruAdi();
    public abstract double ucretHesapla();

    public static int getBiletSayaci() {
        return biletSayaci;
    }

    // Alt siniflarin PNR onekini ozellestirmesi icin protected metot
    protected String kodOnEkiUret() {
        return "BLT";
    }

    // PNR formati alt siniflarda degistirilemesin diye final
    public final String pnrOlustur() {
        String seferKismi = (sefer != null) ? sefer.getSeferKodu() : "ACIK";
        return kodOnEkiUret() + "-" + biletId + "-" + seferKismi;
    }

    public String detayOzeti() {
        String seferBilgi = (sefer != null) ? sefer.getSeferKodu() : "Acik Bilet";
        String koltukBilgi = (koltukNo > 0) ? (koltukNo + String.valueOf(koltukSutun)) : "-";
        return pnrOlustur() + " | " + biletTuruAdi() + " | " + yolcu.getAdSoyad()
                + " | " + seferBilgi + " | Koltuk: " + koltukBilgi
                + " | " + String.format("%.2f TL", ucretHesapla());
    }

    public long getBiletId() {
        return biletId;
    }

    public Yolcu getYolcu() {
        return yolcu;
    }

    public Sefer getSefer() {
        return sefer;
    }

    public int getKoltukNo() {
        return koltukNo;
    }

    public char getKoltukSutun() {
        return koltukSutun;
    }

    public boolean isAktifMi() {
        return aktifMi;
    }

    public void setAktifMi(boolean aktifMi) {
        this.aktifMi = aktifMi;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Bilet diger = (Bilet) o;
        return this.biletId == diger.biletId;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(biletId) + getClass().hashCode();
    }

    @Override
    public String toString() {
        return detayOzeti() + " | Durum: " + (aktifMi ? "Aktif" : "Pasif");
    }
}