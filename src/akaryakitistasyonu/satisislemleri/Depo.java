package akaryakitistasyonu.satisislemleri;
import java.util.ArrayList;
import java.util.List;

/** Islem kayitlarini tutan basit generic depo. */
public class Depo<T extends Islem> {
    private final List<T> kayitlar=new ArrayList<>();

    /** Depoya bir işlem kaydı ekler. */
    public void ekle(T kayit){kayitlar.add(kayit);}

    /** Kayıtların dışarıdan değiştirilemeyen bir listesini verir. */
    public List<T> listele(){return new ArrayList<>(kayitlar);}

    /** Verilen listedeki her değeri konsola yazar. */
    public static <E> void yazdir(List<E> liste){for(E e:liste)System.out.println(e);}

    /** Üst türle uyumlu listedeki kayıt sayısını verir. */
    public static <E> int say(List<? extends E> liste){return liste.size();}
}
