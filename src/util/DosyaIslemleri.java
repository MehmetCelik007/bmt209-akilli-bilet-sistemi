package util;

import model.Bilet;
import model.Sefer;
import model.Yolcu;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class DosyaIslemleri {
    public static final String VERI_KLASORU = "data" + File.separator;

    public static List<Sefer> seferleriOku() { return new ArrayList<>(); }
    public static void seferleriYaz(List<Sefer> seferler) { }
    public static List<Yolcu> yolculariOku() { return new ArrayList<>(); }
    public static void yolculariYaz(List<Yolcu> yolcular) { }
    public static List<Bilet> biletleriOku(List<Sefer> seferler, List<Yolcu> yolcular) { return new ArrayList<>(); }
    public static void biletleriYaz(List<Bilet> biletler) { }
}