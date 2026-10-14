package com.efeocakli.filmtakip.dto;

/** Kütüphane sıralama seçenekleri. Etiketler arayüzdeki "Sırala" menüsünde görünür. */
public enum LibrarySort {

    YENI("Eklenme: yeni → eski"),
    ISIM("Ad: A → Z"),
    PUAN("Puan: yüksek → düşük"),
    YIL("Yıl: yeni → eski"),
    IZLEME("İzleme tarihi: yeni → eski");

    private final String label;

    LibrarySort(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
