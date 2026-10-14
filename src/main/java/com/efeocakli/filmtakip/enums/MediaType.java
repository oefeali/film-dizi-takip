package com.efeocakli.filmtakip.enums;

/**
 * Medyanin turu. String yerine Enum kullanmak; sabit, yazim hatasina kapali
 * ve tip guvenli bir secim kumesi saglar.
 */
public enum MediaType {

    FILM("Film"),
    DIZI("Dizi");

    private final String label;

    MediaType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
