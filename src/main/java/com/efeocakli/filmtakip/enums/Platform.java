package com.efeocakli.filmtakip.enums;

/**
 * Medyanin izlendigi yayin platformu.
 */
public enum Platform {

    NETFLIX("Netflix"),
    AMAZON_PRIME("Amazon Prime"),
    BLUTV("BluTV"),
    EXXEN("Exxen"),
    DISNEY_PLUS("Disney+"),
    DIGER("Diger");

    private final String label;

    Platform(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
