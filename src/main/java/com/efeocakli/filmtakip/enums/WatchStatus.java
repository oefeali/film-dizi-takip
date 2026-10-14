package com.efeocakli.filmtakip.enums;

/**
 * Bir yapımın izlenme durumu.
 * Arayüzde renkli rozet yerine üç evreli simge olarak gösterilir:
 * boş halka (izlenecek) → yarım halka (izleniyor) → dolu disk (izlendi).
 */
public enum WatchStatus {

    IZLENECEK("İzlenecek"),
    IZLENIYOR("İzleniyor"),
    IZLENDI("İzlendi");

    private final String label;

    WatchStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Hızlı durum düğmesinin döngüsü: izlenecek → izleniyor → izlendi → izlenecek. */
    public WatchStatus next() {
        return switch (this) {
            case IZLENECEK -> IZLENIYOR;
            case IZLENIYOR -> IZLENDI;
            case IZLENDI -> IZLENECEK;
        };
    }

    /** İstek parametresinden güvenli dönüşüm: geçersiz/boş değer için null. */
    public static WatchStatus parse(String value) {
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
