package akaryakitistasyonu.uyeislemleri;

import akaryakitistasyonu.hatalar.GecersizKayitException;
import akaryakitistasyonu.hatalar.YetersizBakiyeException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class YakitKartiTest {
    @Test
    public void bakiyeYuklemeVeOdemeSonundaBakiyeDogruKalir() {
        YakitKarti kart = new YakitKarti("1001", 20.0);

        kart.bakiyeYukle(15.0);
        kart.odemeYap(12.5);

        assertEquals(22.5, kart.getBakiye(), 0.001);
    }

    @Test
    public void bosKartNumarasiKabulEdilmez() {
        assertThrows(GecersizKayitException.class,
                () -> new YakitKarti("   ", 0));
    }

    @Test
    public void bakiyedenFazlaOdemeYapilamaz() {
        YakitKarti kart = new YakitKarti("1001", 10.0);

        assertThrows(YetersizBakiyeException.class,
                () -> kart.odemeYap(11.0));
        assertEquals(10.0, kart.getBakiye(), 0.001);
    }
}
