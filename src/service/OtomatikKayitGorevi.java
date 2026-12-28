package service;

// Arka planda verileri belirli araliklarla dosyaya kaydeden gorev
public class OtomatikKayitGorevi implements Runnable {
    private static final long VARSAYILAN_ARALIK_MS = 60_000L;

    private final long aralikMs;
    private int kayitSayisi;

    public OtomatikKayitGorevi() {
        this(VARSAYILAN_ARALIK_MS);
    }

    public OtomatikKayitGorevi(long aralikMs) {
        this.aralikMs = aralikMs > 0 ? aralikMs : VARSAYILAN_ARALIK_MS;
        this.kayitSayisi = 0;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(aralikMs);
                SistemYoneticisi.getInstance().verileriKaydet();
                kayitSayisi++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public int getKayitSayisi() {
        return kayitSayisi;
    }
}