package com.efeocakli.filmtakip.enums;

/**
 * Medyanin izlenme durumu. UI'da bu deger renkli rozet (badge) olarak gosterilir.
 */
public enum WatchStatus {

    IZLENECEK("Izlenecek"),
    IZLENIYOR("Izleniyor"),
    IZLENDI("Izlendi");

    private final String label;

    WatchStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
