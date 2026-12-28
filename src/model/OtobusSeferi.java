package model;

import exception.GecersizVeriException;

import java.time.LocalDateTime;

public class OtobusSeferi extends Sefer {
    private String firmaAdi;
    private char koridorTipi;
    private boolean prizVarMi;
    private byte ikramSayisi;

    public OtobusSeferi(String seferKodu, String kalkis, String varis, LocalDateTime kalkisZamani,
                        short sureDakika, double tabanFiyat, byte satirSayisi, byte sutunSayisi,
                        String firmaAdi, char koridorTipi) {
        super(seferKodu, kalkis, varis, kalkisZamani, sureDakika, tabanFiyat, satirSayisi, sutunSayisi);
        setFirmaAdi(firmaAdi);
        setKoridorTipi(koridorTipi);
        this.prizVarMi = true;
        this.ikramSayisi = 2;
    }

    // KDV ve 2+1 tekli koltuk konfor farki dahil otobus ucreti
    @Override
    public double ucretHesapla() {
        double kdvDahil = getTabanFiyat() * (1 + KDV_ORANI);
        double konforFarki = (koridorTipi == 'T') ? 50.0 : 0.0;
        return kdvDahil + konforFarki;
    }

    @Override
    public String seferTipiAdi() {
        return "Otobus";
    }

    public String getFirmaAdi() {
        return firmaAdi;
    }

    public void setFirmaAdi(String firmaAdi) {
        if (firmaAdi == null || firmaAdi.trim().isEmpty()) {
            throw new GecersizVeriException("Otobus firma adi bos olamaz.");
        }
        this.firmaAdi = firmaAdi.trim();
    }

    public char getKoridorTipi() {
        return koridorTipi;
    }

    // T: Tekli (2+1), C: Ciftli (2+2)
    public void setKoridorTipi(char koridorTipi) {
        char buyuk = Character.toUpperCase(koridorTipi);
        if (buyuk != 'T' && buyuk != 'C') {
            throw new GecersizVeriException("Koridor tipi 'T' (tekli) veya 'C' (ciftli) olmalidir.");
        }
        this.koridorTipi = buyuk;
    }

    public boolean isPrizVarMi() {
        return prizVarMi;
    }

    public void setPrizVarMi(boolean prizVarMi) {
        this.prizVarMi = prizVarMi;
    }

    public byte getIkramSayisi() {
        return ikramSayisi;
    }

    public void setIkramSayisi(byte ikramSayisi) {
        if (ikramSayisi < 0 || ikramSayisi > 10) {
            throw new GecersizVeriException("Ikram sayisi 0-10 araliginda olmalidir.");
        }
        this.ikramSayisi = ikramSayisi;
    }

    @Override
    public String toString() {
        return super.toString() + " | Firma: " + firmaAdi
                + " | Duzen: " + (koridorTipi == 'T' ? "2+1" : "2+2")
                + " | Ikram: " + ikramSayisi;
    }
}