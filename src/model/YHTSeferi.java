package model;

import exception.GecersizVeriException;

import java.time.LocalDateTime;

public class YHTSeferi extends Sefer {
    private byte vagonSayisi;
    private boolean yemekServisiVar;
    private short maksHizKm;
    private boolean wifiVarMi;

    public YHTSeferi(String seferKodu, String kalkis, String varis, LocalDateTime kalkisZamani,
                     short sureDakika, double tabanFiyat, byte satirSayisi, byte sutunSayisi,
                     byte vagonSayisi, boolean yemekServisiVar) {
        super(seferKodu, kalkis, varis, kalkisZamani, sureDakika, tabanFiyat, satirSayisi, sutunSayisi);
        setVagonSayisi(vagonSayisi);
        this.yemekServisiVar = yemekServisiVar;
        this.maksHizKm = 250;
        this.wifiVarMi = true;
    }

    // KDV ve yemek servisi dahil YHT bilet ucreti
    @Override
    public double ucretHesapla() {
        double kdvDahil = getTabanFiyat() * (1 + KDV_ORANI);
        double yemekUcreti = yemekServisiVar ? 35.0 : 0.0;
        return kdvDahil + yemekUcreti;
    }

    @Override
    public String seferTipiAdi() {
        return "YHT";
    }

    public byte getVagonSayisi() {
        return vagonSayisi;
    }

    public void setVagonSayisi(byte vagonSayisi) {
        if (vagonSayisi < 1 || vagonSayisi > 20) {
            throw new GecersizVeriException("Vagon sayisi 1-20 araliginda olmalidir.");
        }
        this.vagonSayisi = vagonSayisi;
    }

    public boolean isYemekServisiVar() {
        return yemekServisiVar;
    }

    public void setYemekServisiVar(boolean yemekServisiVar) {
        this.yemekServisiVar = yemekServisiVar;
    }

    public short getMaksHizKm() {
        return maksHizKm;
    }

    public void setMaksHizKm(short maksHizKm) {
        if (maksHizKm < 120 || maksHizKm > 400) {
            throw new GecersizVeriException("Maksimum hiz 120-400 km/sa araliginda olmalidir.");
        }
        this.maksHizKm = maksHizKm;
    }

    public boolean isWifiVarMi() {
        return wifiVarMi;
    }

    public void setWifiVarMi(boolean wifiVarMi) {
        this.wifiVarMi = wifiVarMi;
    }

    @Override
    public String toString() {
        return super.toString() + " | Vagon: " + vagonSayisi
                + " | Yemek: " + (yemekServisiVar ? "Var" : "Yok")
                + " | Hiz: " + maksHizKm + " km/sa";
    }
}