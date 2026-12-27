package model;

import exception.KoltukDoluException;
import java.time.LocalDateTime;

public abstract class Sefer implements Comparable<Sefer> {
    protected Sefer(String seferKodu, String kalkis, String varis, LocalDateTime kalkisZamani,
                    short sureDakika, double tabanFiyat, byte satirSayisi, byte sutunSayisi) {
    }

    public abstract double ucretHesapla();
    public abstract String seferTipiAdi();

    protected int[] koltukIndeksHesapla(int koltukNo) {
        return new int[]{0, 0};
    }

    public synchronized void koltukSat(int koltukNo) throws KoltukDoluException { }
    public synchronized void koltukBosalt(int koltukNo) { }
    public int bosKoltukSayisi() { return 0; }
    public void koltukHaritasiYazdir() { }

    public String getSeferKodu() { return ""; }
    public String getKalkis() { return ""; }
    public String getVaris() { return ""; }
    public LocalDateTime getKalkisZamani() { return null; }
    public short getSureDakika() { return 0; }
    public double getTabanFiyat() { return 0.0; }
    public KoltukDurumu[][] getKoltukHaritasi() { return new KoltukDurumu[0][0]; }

    @Override
    public int compareTo(Sefer diger) { return 0; }
}