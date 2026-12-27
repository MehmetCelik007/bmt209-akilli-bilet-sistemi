package model;

import java.time.LocalDateTime;

public class YHTSeferi extends Sefer {
    public YHTSeferi(String seferKodu, String kalkis, String varis, LocalDateTime kalkisZamani,
                     short sureDakika, double tabanFiyat, byte satirSayisi, byte sutunSayisi,
                     byte vagonSayisi, boolean yemekServisiVar) {
        super(seferKodu, kalkis, varis, kalkisZamani, sureDakika, tabanFiyat, satirSayisi, sutunSayisi);
    }

    @Override public double ucretHesapla() { return 0.0; }
    @Override public String seferTipiAdi() { return "YHT"; }
}