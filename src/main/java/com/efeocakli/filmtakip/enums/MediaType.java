package com.efeocakli.filmtakip.enums;

/**
 * Yapımın türü. String yerine Enum kullanmak sabit, yazım hatasına kapalı ve tip güvenli bir seçim kümesi sağlar.
 */
public enum MediaType {

    FILM("Film", "Filmler", "Yönetmen"),
    DIZI("Dizi", "Diziler", "Yaratıcı");

    private final String label;
    private final String pluralLabel;
    private final String creditLabel;

    MediaType(String label, String pluralLabel, String creditLabel) {
        this.label = label;
        this.pluralLabel = pluralLabel;
        this.creditLabel = creditLabel;
    }

    public String getLabel() {
        return label;
    }

    /** Liste başlıkları için çoğul ad ("Filmler"). */
    public String getPluralLabel() {
        return pluralLabel;
    }

    /** Film için "Yönetmen", dizi için "Yaratıcı". */
    public String getCreditLabel() {
        return creditLabel;
    }

    public boolean isSeries() {
        return this == DIZI;
    }

    public static MediaType parse(String value) {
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
