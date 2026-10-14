package com.efeocakli.filmtakip.dto;

/** Kütüphanenin görünümü: afiş ızgarası ya da yoğun liste (tablo). */
public enum LibraryView {

    GRID("Afişler"),
    LIST("Liste");

    private final String label;

    LibraryView(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
