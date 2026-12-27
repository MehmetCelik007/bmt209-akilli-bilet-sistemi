package model;

public abstract class Bilet {
    protected Bilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun, boolean aktifMi) { }

    public abstract String biletTuruAdi();
    public abstract double ucretHesapla();

    protected String kodOnEkiUret() { return "BLT"; }
    public final String pnrOlustur() { return ""; }
    public String detayOzeti() { return ""; }

    public long getBiletId() { return 0L; }
    public Yolcu getYolcu() { return null; }
    public Sefer getSefer() { return null; }
    public int getKoltukNo() { return 0; }
    public char getKoltukSutun() { return 'A'; }
    public boolean isAktifMi() { return false; }
    public void setAktifMi(boolean aktifMi) { }
}