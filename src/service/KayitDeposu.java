package service;

import model.Bilet;
import model.Sefer;
import java.util.ArrayList;
import java.util.List;

public class KayitDeposu<T extends Sefer> {
    public void ekle(T oge) { }
    public boolean sil(T oge) { return false; }
    public List<T> tumunuGetir() { return new ArrayList<>(); }
    public <E> void listeYazdir(List<E> liste) { }
    public <E extends Bilet> double toplamTutar(List<E> biletler) { return 0.0; }
    public double sayisalToplam(List<? extends Number> sayilar) { return 0.0; }
    public void genelGoster(List<?> liste) { }
}