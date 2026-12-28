package util;

import java.util.InputMismatchException;
import java.util.Scanner;

public class GirdiYardimcisi {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static int tamSayiAl(String mesaj)
    {   while(true)
      {
        System.out.println(mesaj);
        try
        {
            int deger  = SCANNER.nextInt(); //yazıdan sonraki enter karakteri sonraya kalır
            SCANNER.nextLine();// bunu yazarak vir sonraki metinAl çağrısında sonraya kalan enter karakterini iptal eder başta boşluk bırakmadan değer alabilir
            return  deger;
        } catch (InputMismatchException e) //deger i int aldık int girilmeme durumu için hata yakalama
        {
            SCANNER.nextLine();// burada tekrar bu komut alınır sebebi başta girilmiş tamsayı dışı değerin sürekli devam etmemesidir
            RenkliKonsol.hataYaz("Hata: Lutfen gecerli bir tam sayi giriniz.");
        }
      }
    }
    public static int tamSayiAl(String mesaj, int min, int max)//metod Overloading
    {
       while (true)
       {
           int deger =tamSayiAl(mesaj);
           if(deger>=min &&deger <=max)
           {
               return  deger;
           }
           RenkliKonsol.uyariYaz("Uyari: Lutfen " + min + " ile " + max + " arasinda bir deger giriniz.");
       }
    }
    public static double ondalikliSayiAl(String mesaj)
    {
        while (true)
        {
            System.out.println(mesaj);
            String girdi =SCANNER.nextLine().trim().replace(",",".");
            try
            {
                return Double.parseDouble(girdi);
            } catch (NumberFormatException e)
            {
                RenkliKonsol.hataYaz("Hata: Lutfen gecerli bir ondalikli sayi giriniz.");
            }
        }
    }
    public static String metinAl(String mesaj)
    {
        while(true)
        {
            System.out.println(mesaj);
            String girdi = SCANNER.nextLine().trim();
            if(!girdi.isEmpty())
            {
                return girdi;
            }
            RenkliKonsol.uyariYaz("Uyari: Bu alan bos birakilamaz.");
        }
    }
}