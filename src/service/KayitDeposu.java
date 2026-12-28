package service;

import java.util.ArrayList;
import java.util.List;

// Farkli model turlerini tek yapi altinda tutan generic depo sinifi
public class KayitDeposu<T> {
    private final List<T> kayitlar;

    public KayitDeposu() {
        this.kayitlar = new ArrayList<>();
    }

    public boolean ekle(T oge) {
        if (oge == null || kayitlar.contains(oge)) {
            return false;
        }
        return kayitlar.add(oge);
    }

    public boolean sil(T oge) {
        if (oge == null) {
            return false;
        }
        return kayitlar.remove(oge);
    }

    public boolean icerirMi(T oge) {
        return oge != null && kayitlar.contains(oge);
    }

    public T getir(int indeks) {
        if (indeks < 0 || indeks >= kayitlar.size()) {
            return null;
        }
        return kayitlar.get(indeks);
    }

    public List<T> tumunuGetir() {
        return new ArrayList<>(kayitlar);
    }

    public int boyut() {
        return kayitlar.size();
    }

    public boolean bosMu() {
        return kayitlar.isEmpty();
    }

    public void temizle() {
        kayitlar.clear();
    }

    @Override
    public String toString() {
        return "KayitDeposu [kayitSayisi=" + kayitlar.size() + "]";
    }
}