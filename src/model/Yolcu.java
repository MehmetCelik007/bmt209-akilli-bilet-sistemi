package model;

import exception.GecersizVeriException;

public class Yolcu {
    private final long yolcuId;
    private String adSoyad;
    private String telefon;
    private double acikBiletBakiyesi;

    public Yolcu(long yolcuId, String adSoyad, String telefon, double acikBiletBakiyesi) {
        if (yolcuId <= 0) {
            throw new GecersizVeriException("Yolcu ID pozitif olmalidir.");
        }
        this.yolcuId = yolcuId;
        setAdSoyad(adSoyad);
        setTelefon(telefon);
        setAcikBiletBakiyesi(acikBiletBakiyesi);
    }

    public Yolcu(long yolcuId, String adSoyad, String telefon) {
        this(yolcuId, adSoyad, telefon, 0.0);
    }

    public void bakiyeEkle(double tutar) {
        if (tutar <= 0) {
            throw new GecersizVeriException("Eklenecek tutar pozitif olmalidir.");
        }
        this.acikBiletBakiyesi += tutar;
    }

    public void bakiyeDus(double tutar) {
        if (tutar <= 0 || tutar > this.acikBiletBakiyesi) {
            throw new GecersizVeriException("Yetersiz acik bilet bakiyesi veya gecersiz tutar.");
        }
        this.acikBiletBakiyesi -= tutar;
    }

    public long getYolcuId() {
        return yolcuId;
    }

    public String getAdSoyad() {
        return adSoyad;
    }

    public void setAdSoyad(String adSoyad) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) {
            throw new GecersizVeriException("Yolcu ad soyad bos olamaz.");
        }
        this.adSoyad = adSoyad.trim();
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        if (telefon == null) {
            throw new GecersizVeriException("Telefon numarasi null olamaz.");
        }
        String temiz = telefon.replace(" ", "").replace("-", "");
        if (temiz.length() < 10 || temiz.length() > 13) {
            throw new GecersizVeriException("Telefon numarasi 10-13 karakter olmalidir.");
        }
        this.telefon = temiz;
    }

    public double getAcikBiletBakiyesi() {
        return acikBiletBakiyesi;
    }

    public void setAcikBiletBakiyesi(double acikBiletBakiyesi) {
        if (acikBiletBakiyesi < 0) {
            throw new GecersizVeriException("Acik bilet bakiyesi negatif olamaz.");
        }
        this.acikBiletBakiyesi = acikBiletBakiyesi;
    }

    // HashSet ve HashMap anahtari olarak yolcuId uzerinden esitlik
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Yolcu)) {
            return false;
        }
        Yolcu diger = (Yolcu) o;
        return this.yolcuId == diger.yolcuId;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(yolcuId);
    }

    @Override
    public String toString() {
        Long idObj = yolcuId;
        Double bakiyeObj = acikBiletBakiyesi;
        return String.format("Yolcu #%d | %s | Tel: %s | Acik Bilet Bakiyesi: %.2f TL",
                idObj, adSoyad, telefon, bakiyeObj);
    }
}