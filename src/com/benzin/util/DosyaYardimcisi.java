package com.benzin.util;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Goreli dosya yollarinda basit metin okuma ve yazma islemleri yapar. */
public final class DosyaYardimcisi {
    /** Yardimci sinifin nesne olarak kurulmasini engeller. */
    private DosyaYardimcisi() { }
    /** Dosya satirlarini Scanner ile okur. */
    public static List<String> satirlariOku(String yol) throws IOException {
        List<String> satirlar = new ArrayList<>();
        File dosya = new File(yol);
        if (!dosya.exists()) return satirlar;
        try (Scanner dosyaOkuyucu = new Scanner(dosya, "UTF-8")) {
            while (dosyaOkuyucu.hasNextLine()) satirlar.add(dosyaOkuyucu.nextLine());
        }
        return satirlar;
    }
    /** Satirlari BufferedWriter ile dosyaya yazar. */
    public static void satirlariYaz(String yol, List<String> satirlar) throws IOException {
        File dosya = new File(yol);
        File ustDizin = dosya.getParentFile();
        if (ustDizin != null && !ustDizin.exists() && !ustDizin.mkdirs()) throw new IOException("data klasoru olusturulamadi.");
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosya, false))) {
            for (String satir : satirlar) { yazici.write(satir); yazici.newLine(); }
        }
    }
}
