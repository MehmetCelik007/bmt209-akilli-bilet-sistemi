package model;

import java.time.LocalDateTime;

public class OtobusSeferi extends Sefer {
    public OtobusSeferi(String seferKodu, String kalkis, String varis, LocalDateTime kalkisZamani,
                        short sureDakika, double tabanFiyat, byte satirSayisi, byte sutunSayisi,
                        String firmaAdi, char koridorTipi) {
        super(seferKodu, kalkis, varis, kalkisZamani, sureDakika, tabanFiyat, satirSayisi, sutunSayisi);
    }

    @Override public double ucretHesapla() { return 0.0; }
    @Override public String seferTipiAdi() { return "Otobus"; }
}