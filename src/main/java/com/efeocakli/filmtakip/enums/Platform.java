package com.efeocakli.filmtakip.enums;

import java.util.Locale;

/**
 * Yapımın izlendiği ya da izleneceği yayın platformu (Türkiye, 2026).
 * <p>
 * Veritabanında sabit adıyla saklanır (EnumType.STRING); sıralama değişse de kayıtlar bozulmaz.
 * Bir sabitin adı değişirse eski değerleri dönüştüren bir Flyway göçü yazılır
 * (bkz. {@code V2__seans_semasi.sql}: AMAZON_PRIME → PRIME_VIDEO, BLUTV → HBO_MAX).
 */
public enum Platform {

    NETFLIX("Netflix"),
    PRIME_VIDEO("Prime Video"),
    DISNEY_PLUS("Disney+"),
    HBO_MAX("HBO Max"),
    APPLE_TV("Apple TV"),
    MUBI("MUBI"),
    EXXEN("Exxen"),
    GAIN("Gain"),
    TABII("tabii"),
    SINEMA("Sinema"),
    DIGER("Diğer");

    private final String label;

    Platform(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** "Diğer": belirsiz veri arayüzde gösterilmez (kartta yalnızca yıl yazılır). */
    public boolean isUnspecified() {
        return this == DIGER;
    }

    /** Büyük/küçük harf duyarsız ayrıştırma; bilinmeyen ya da boş değerde {@code null}. */
    public static Platform parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
