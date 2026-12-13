package com.benzin.util;

import java.util.List;

/** Listelerle ilgili genel rapor yardimcilari. */
public final class GenericDepo {
    private GenericDepo() { }

    /** Bir listedeki Comparable ogelerin en buyugunu bulur. */
    public static <E extends Comparable<? super E>> E enBuyuk(List<E> ogeler) {
        if (ogeler.isEmpty()) return null;
        E enBuyuk=ogeler.get(0);
        for(E oge:ogeler) if(oge.compareTo(enBuyuk)>0) enBuyuk=oge;
        return enBuyuk;
    }
    /** Wildcard listeyi satir sayisiyla ozetler. */ public static String listeOzeti(List<?> liste) { return "Kayit sayisi: " + liste.size(); }
}
