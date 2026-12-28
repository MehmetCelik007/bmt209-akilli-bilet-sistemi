package service;

import model.Sefer;

import java.util.Comparator;

// Seferleri gun icindeki kalkis saatine gore siralar
public class SaateGoreComparator implements Comparator<Sefer> {
    @Override
    public int compare(Sefer s1, Sefer s2) {
        if (s1 == null && s2 == null) {
            return 0;
        }
        if (s1 == null || s1.getKalkisZamani() == null) {
            return 1;
        }
        if (s2 == null || s2.getKalkisZamani() == null) {
            return -1;
        }
        int saatFarki = s1.getKalkisZamani().toLocalTime().compareTo(s2.getKalkisZamani().toLocalTime());
        if (saatFarki != 0) {
            return saatFarki;
        }
        int tarihFarki = s1.getKalkisZamani().compareTo(s2.getKalkisZamani());
        if (tarihFarki != 0) {
            return tarihFarki;
        }
        return s1.getSeferKodu().compareToIgnoreCase(s2.getSeferKodu());
    }
}