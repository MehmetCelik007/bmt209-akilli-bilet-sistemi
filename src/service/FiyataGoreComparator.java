package service;

import model.Sefer;

import java.util.Comparator;

// Seferleri hesaplanan ucrete gore kucukten buyuge siralar
public class FiyataGoreComparator implements Comparator<Sefer> {
    @Override
    public int compare(Sefer s1, Sefer s2) {
        if (s1 == null && s2 == null) {
            return 0;
        }
        if (s1 == null) {
            return 1;
        }
        if (s2 == null) {
            return -1;
        }
        int fiyatFarki = Double.compare(s1.ucretHesapla(), s2.ucretHesapla());
        if (fiyatFarki != 0) {
            return fiyatFarki;
        }
        return s1.getSeferKodu().compareToIgnoreCase(s2.getSeferKodu());
    }
}