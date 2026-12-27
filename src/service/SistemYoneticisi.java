package service;

import model.Bilet;
import model.Sefer;
import model.Yolcu;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SistemYoneticisi {
    private static SistemYoneticisi instance;

    private SistemYoneticisi() { }

    public static SistemYoneticisi getInstance() {
        if (instance == null) {
            instance = new SistemYoneticisi();
        }
        return instance;
    }

    public List<Sefer> getSeferler() { return new ArrayList<>(); }
    public Set<Yolcu> getYolcular() { return new HashSet<>(); }
    public Map<Yolcu, List<Bilet>> getYolcuBiletleri() { return new HashMap<>(); }

    public class RaporOlusturucu {
        public String ozetRaporUret() { return ""; }
    }
}