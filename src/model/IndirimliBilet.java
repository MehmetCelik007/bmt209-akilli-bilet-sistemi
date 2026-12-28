package model;

import exception.GecersizVeriException;

public class IndirimliBilet extends StandartBilet {
    private float indirimOrani;

    public IndirimliBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun, float indirimOrani) {
        super(biletId, yolcu, sefer, koltukNo, koltukSutun, true);
        setIndirimOrani(indirimOrani);
    }

    @Override
    public String biletTuruAdi() {
        return "Indirimli";
    }

    @Override
    protected String kodOnEkiUret() {
        return "IND";
    }

    // Ust siniftaki standart ucrete indirim orani uygular
    @Override
    public double ucretHesapla() {
        return super.ucretHesapla() * (1.0 - indirimOrani);
    }

    public float getIndirimOrani() {
        return indirimOrani;
    }

    public void setIndirimOrani(float indirimOrani) {
        if (indirimOrani <= 0.0f || indirimOrani >= 1.0f) {
            throw new GecersizVeriException("Indirim orani 0.0 ile 1.0 arasinda olmalidir.");
        }
        this.indirimOrani = indirimOrani;
    }

    @Override
    public String toString() {
        int yuzde = (int) Math.round(indirimOrani * 100);
        return super.toString() + " | Indirim: %" + yuzde;
    }
}