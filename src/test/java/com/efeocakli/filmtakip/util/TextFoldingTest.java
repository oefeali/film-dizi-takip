package com.efeocakli.filmtakip.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TextFolding — Türkçe-duyarlı arama katlaması")
class TextFoldingTest {

    @ParameterizedTest(name = "\"{0}\" → \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "Kış Uykusu|kis uykusu",
            "IŞIK|isik",
            "ışık|isik",
            "İstanbul|istanbul",
            "Schindler's List|schindlers list",
            "Çağ’ın  Şövalyesi!!|cagin sovalyesi",
            "  — Amélie —  |amelie",
            "WALL·E 2008|wall e 2008"
    })
    void folds(String input, String expected) {
        assertThat(TextFolding.fold(input)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource(value = {"''", "'   '"})
    @DisplayName("Boş metin boş döner")
    void blank(String input) {
        assertThat(TextFolding.fold(input)).isEmpty();
        assertThat(TextFolding.fold(null)).isEmpty();
    }
}
