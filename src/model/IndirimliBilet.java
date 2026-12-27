package model;

public class IndirimliBilet extends StandartBilet {
    public IndirimliBilet(long biletId, Yolcu yolcu, Sefer sefer, int koltukNo, char koltukSutun, float indirimOrani) {
        super(biletId, yolcu, sefer, koltukNo, koltukSutun, true);
    }

    @Override public String biletTuruAdi() { return "Indirimli"; }
    @Override public double ucretHesapla() { return super.ucretHesapla(); }
}