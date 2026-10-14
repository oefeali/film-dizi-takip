package com.efeocakli.filmtakip.enums;

/**
 * Yapımın izlendiği ya da izleneceği yayın platformu.
 * Veritabanında sabit adıyla saklanır (EnumType.STRING); sıralama değişse de kayıtlar bozulmaz.
 */
public enum Platform {

    NETFLIX("Netflix"),
    AMAZON_PRIME("Prime Video"),
    DISNEY_PLUS("Disney+"),
    BLUTV("BluTV"),
    EXXEN("Exxen"),
    GAIN("Gain"),
    APPLE_TV("Apple TV+"),
    MUBI("MUBI"),
    SINEMA("Sinema"),
    DIGER("Diğer");

    private final String label;

    Platform(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Platform parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
