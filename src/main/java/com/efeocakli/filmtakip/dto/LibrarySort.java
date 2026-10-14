package com.efeocakli.filmtakip.dto;

/** Kütüphane sıralama seçenekleri. Etiketler arayüzdeki "Sırala" menüsünde görünür. */
public enum LibrarySort {

    YENI("Yeni eklenen"),
    ISIM("Ada göre"),
    PUAN("Puana göre"),
    YIL("Çıkış yılına göre"),
    IZLEME("İzleme tarihine göre");

    private final String label;

    LibrarySort(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
