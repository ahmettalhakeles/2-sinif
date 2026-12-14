package akaryakitistasyonu.yakitturleri;

import akaryakitistasyonu.hatalar.GecersizKayitException;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class YakitTest {
    @Test
    public void stokEklemeVeDusmeSonucuDogruHesaplanir() {
        Benzin benzin = new Benzin(42.5, 100.0, 500.0);

        benzin.stokEkle(25.0);
        benzin.stokDus(10.0);

        assertEquals(115.0, benzin.getStokLitresi(), 0.001);
    }

    @Test
    public void depoKapasitesiAsilamaz() {
        Benzin benzin = new Benzin(42.5, 490.0, 500.0);

        assertThrows(GecersizKayitException.class,
                () -> benzin.stokEkle(11.0));
        assertEquals(490.0, benzin.getStokLitresi(), 0.001);
    }

    @Test
    public void negatifFiyatKabulEdilmez() {
        Benzin benzin = new Benzin(42.5, 100.0);

        assertThrows(GecersizKayitException.class,
                () -> benzin.setLitreFiyati(-1.0));
    }
}
