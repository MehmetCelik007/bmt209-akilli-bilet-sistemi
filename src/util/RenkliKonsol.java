package util;

public final class RenkliKonsol {
    //sınıfı final yaptık çünkü başka sınıflar bunu kalıtım ile almayacak
    public static final String SIFIRLA = "\u001B[0m";
    //sıfırla olmasının sebebi o satırdan sonra basılan tüm normal yazıların belirlenen renk ile devam etmemesidir
    public static final String YESIL = "\u001B[32m";
    public static final String KIRMIZI = "\u001B[31m";
    public static final String SARI = "\u001B[33m";
    public static final String MAVI = "\u001B[34m";
    public static final String CAMGOBEGI = "\u001B[36m";
    public static final String KALIN = "\u001B[1m";

    private RenkliKonsol() { }//yapıcı metod private çünkü dışarıdan new ile bir nesne oluşturmayacağız

    public static void basariYaz(String mesaj) {
        System.out.println(YESIL + mesaj + SIFIRLA);
    }

    public static void hataYaz(String mesaj) {
        System.out.println(KIRMIZI + mesaj + SIFIRLA);
    }

    public static void uyariYaz(String mesaj) {
        System.out.println(SARI + mesaj + SIFIRLA);
    }

    public static void bilgiYaz(String mesaj) {
        System.out.println(MAVI + mesaj + SIFIRLA);
    }
}