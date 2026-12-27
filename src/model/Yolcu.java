package model;

public class Yolcu {
    public Yolcu(long yolcuId, String adSoyad, String telefon, double acikBiletBakiyesi) { }

    public Yolcu(long yolcuId, String adSoyad, String telefon) {
        this(yolcuId, adSoyad, telefon, 0.0);
    }

    public long getYolcuId() { return 0L; }
    public String getAdSoyad() { return ""; }
    public String getTelefon() { return ""; }
    public double getAcikBiletBakiyesi() { return 0.0; }
    public void setAcikBiletBakiyesi(double acikBiletBakiyesi) { }
}