package akaryakitistasyonu.satisislemleri;
import java.util.*;
/** Islem kayitlarini tutan basit generic depo. */
public class Depo<T extends Islem> {
    private final List<T> kayitlar=new ArrayList<>();
    public void ekle(T kayit){kayitlar.add(kayit);}
    public List<T> listele(){return new ArrayList<>(kayitlar);}
    public static <E> void yazdir(List<E> liste){for(E e:liste)System.out.println(e);}
    public static <E> int say(List<? extends E> liste){return liste.size();}
}
