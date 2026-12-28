package service;

import exception.GecersizVeriException;
import exception.KoltukDoluException;
import model.Sefer;
import util.RenkliKonsol;

// Ayni koltuk icin eszamanli satis yarisini simule eden thread sinifi
public class GiseSatisThread extends Thread {
    private final String giseAdi;
    private final Sefer sefer;
    private final int koltukNo;
    private boolean satisBasarili;

    public GiseSatisThread(String giseAdi, Sefer sefer, int koltukNo) {
        super(giseAdi);
        this.giseAdi = giseAdi;
        this.sefer = sefer;
        this.koltukNo = koltukNo;
        this.satisBasarili = false;
    }

    @Override
    public void run() {
        if (sefer == null) {
            RenkliKonsol.hataYaz("[" + giseAdi + "] Sefer bilgisi gecersiz.");
            return;
        }
        try {
            // Giselerin ayni ana denk gelmesi icin kisa rastgele bekleme
            Thread.sleep((long) (Math.random() * 40));
            sefer.koltukSat(koltukNo);
            this.satisBasarili = true;
            RenkliKonsol.basariYaz("[" + giseAdi + "] BASARILI -> " + sefer.getSeferKodu()
                    + " seferinde " + koltukNo + ". koltuk satildi.");
        } catch (KoltukDoluException e) {
            RenkliKonsol.hataYaz("[" + giseAdi + "] ENGELLENDI -> " + e.getMessage());
        } catch (GecersizVeriException e) {
            RenkliKonsol.uyariYaz("[" + giseAdi + "] Gecersiz koltuk: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            RenkliKonsol.uyariYaz("[" + giseAdi + "] Satis islemi kesildi.");
        }
    }

    public String getGiseAdi() {
        return giseAdi;
    }

    public boolean isSatisBasarili() {
        return satisBasarili;
    }
}