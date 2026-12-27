package service;

import exception.KoltukDoluException;
import exception.SeferBulunamadiException;
import model.AcikBilet;
import model.Bilet;
import model.Sefer;
import model.StandartBilet;
import model.Yolcu;
import java.util.ArrayList;
import java.util.List;

public class BiletServisi {
    boolean koltukDurumDogrula(Sefer sefer, int koltukNo) {
        return false; // paket ici erisim
    }

    public List<Sefer> seferAra(String kalkis, String varis) { return new ArrayList<>(); }
    public Sefer seferBul(String seferKodu) throws SeferBulunamadiException { return null; }
    public Bilet biletSat(Yolcu yolcu, Sefer sefer, int koltukNo) throws KoltukDoluException { return null; }
    public Bilet biletSat(Yolcu yolcu, Sefer sefer, int koltukNo, float indirimOrani) throws KoltukDoluException { return null; }
    public AcikBilet acikBileteDonustur(StandartBilet bilet) { return null; }
    public boolean acikBiletKullan(AcikBilet acikBilet, Sefer yeniSefer, int koltukNo) throws KoltukDoluException { return false; }
    public boolean biletIptalEt(Bilet bilet) { return false; }
    public void seferEkle(Sefer sefer) { }
}