package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.dto.LibraryFilter;
import com.efeocakli.filmtakip.dto.LibrarySort;
import com.efeocakli.filmtakip.dto.LibraryView;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ViewFormatter — şablon biçimlendiricileri")
class ViewFormatterTest {

    private static final String NBSP = " ";
    private final ViewFormatter fmt = new ViewFormatter();

    private static String nb(String s) {
        return s.replace(" ", NBSP);
    }

    @ParameterizedTest(name = "{0} dk → {1}")
    @CsvSource(delimiter = '|', value = {"148|2 sa 28 dk", "120|2 sa", "45|45 dk", "0|''"})
    void runtime(int minutes, String expected) {
        assertThat(fmt.runtime(minutes)).isEqualTo(nb(expected));
        assertThat(fmt.runtime(null)).isEmpty();
    }

    @ParameterizedTest(name = "{0} dk → {1}")
    @CsvSource(delimiter = '|', value = {"24724|17 gün 4 saat", "2880|2 gün", "320|5 saat 20 dk", "120|2 saat", "7|7 dk", "0|0 dk"})
    void span(long minutes, String expected) {
        assertThat(fmt.span(minutes)).isEqualTo(nb(expected));
    }

    @Test
    @DisplayName("Tarihler Türkçe ve göreli yazılır")
    void dates() {
        LocalDate today = LocalDate.of(2026, 10, 14);
        assertThat(fmt.date(LocalDate.of(2026, 10, 6))).isEqualTo("6 Ekim 2026");
        assertThat(fmt.dayMonth(LocalDate.of(2026, 8, 11))).isEqualTo("11 Ağustos");
        assertThat(fmt.weekdayDate(today)).isEqualTo("Çarşamba, 14 Ekim");
        assertThat(fmt.relative(today, today)).isEqualTo("bugün");
        assertThat(fmt.relative(today.minusDays(1), today)).isEqualTo("dün");
        assertThat(fmt.relative(today.minusDays(3), today)).isEqualTo("3" + NBSP + "gün önce");
        assertThat(fmt.relative(LocalDate.of(2026, 2, 1), today)).isEqualTo("1 Şubat");
        assertThat(fmt.relative(LocalDate.of(2025, 2, 1), today)).isEqualTo("1 Şubat 2025");
        assertThat(fmt.relative(null, today)).isEmpty();
        assertThat(fmt.date(null)).isEmpty();
    }

    @Test
    @DisplayName("Sayılar Türkçe ayraçlarla yazılır")
    void numbers() {
        assertThat(fmt.decimal(8.44)).isEqualTo("8,4");
        assertThat(fmt.decimal(null)).isEqualTo("—");
        assertThat(fmt.number(1776)).isEqualTo("1.776");
    }

    @Test
    @DisplayName("Dizi künyesi: bölüm sayısı, sezon ve sıradaki bölüm")
    void seriesInfo() {
        Media m = new Media();
        m.setType(MediaType.DIZI);
        m.setWatchStatus(WatchStatus.IZLENIYOR);
        m.setSeasonEpisodes("10,10");
        m.setEpisodesTotal(20);
        m.setEpisodesWatched(12);
        m.setReleaseYear(2019);
        m.setSeasons(2);
        m.setPlatform(Platform.NETFLIX);

        assertThat(fmt.episodes(m)).isEqualTo(nb("12/20 bölüm"));
        assertThat(fmt.seasons(2)).isEqualTo(nb("2 sezon"));
        assertThat(fmt.next(m)).isEqualTo("S2 · B3");
        assertThat(fmt.meta(m, true)).isEqualTo("2019 · " + nb("2 sezon") + " · Netflix");
        assertThat(fmt.meta(m, false)).isEqualTo("2019 · Netflix");

        m.setEpisodesTotal(null);
        assertThat(fmt.episodes(m)).isEqualTo(nb("12 bölüm"));
    }

    @Test
    @DisplayName("Filmde dizi alanları boş; belirsiz platform yazılmaz")
    void filmInfo() {
        Media m = new Media();
        m.setType(MediaType.FILM);
        m.setPlatform(Platform.DIGER);
        assertThat(fmt.episodes(m)).isEmpty();
        assertThat(fmt.next(m)).isEmpty();
        assertThat(fmt.meta(m, true)).isEmpty();
        assertThat(fmt.meta(null, true)).isEmpty();
    }

    @Test
    @DisplayName("TVmaze afişinin küçük sürümü ve srcset üretilir")
    void posters() {
        String original = "https://static.tvmaze.com/uploads/images/original_untouched/1/2.jpg";
        assertThat(fmt.thumb(original)).isEqualTo("https://static.tvmaze.com/uploads/images/medium_portrait/1/2.jpg");
        assertThat(fmt.srcset(original)).endsWith(original + " 680w").contains("210w");
        assertThat(fmt.srcset("https://example.org/p.jpg")).isNull();
        assertThat(fmt.thumb(null)).isNull();
    }

    @Test
    @DisplayName("Baş harf vekil çiftleri bölmez; boş başlıkta soru işareti")
    void initial() {
        assertThat(fmt.initial("ışık")).isEqualTo("I");
        assertThat(fmt.initial("  inception")).isEqualTo("İ");
        assertThat(fmt.initial("🎬 Film")).isEqualTo("🎬");
        assertThat(fmt.initial(" ")).isEqualTo("?");
    }

    @Test
    @DisplayName("Kütüphane adresi yalnızca dolu ve varsayılan olmayan süzgeçleri taşır")
    void libraryUrl() {
        LibraryFilter f = new LibraryFilter();
        assertThat(fmt.libraryUrl(f, 1)).isEqualTo("/media");

        f.setType(MediaType.DIZI);
        f.setStatus(WatchStatus.IZLENDI);
        f.setQ("kış");
        f.setSort(LibrarySort.PUAN);
        f.setView(LibraryView.LIST);
        f.setFav(true);
        assertThat(fmt.libraryUrl(f, 2))
                .startsWith("/media?type=DIZI&status=IZLENDI")
                .contains("fav=true", "q=k%C4%B1%C5%9F", "sort=PUAN", "view=LIST", "page=2");
    }

    @Test
    @DisplayName("Oyuncu listesi virgülle bölünür")
    void names() {
        assertThat(fmt.names(" Keanu Reeves, ,Michael Nyqvist ")).containsExactly("Keanu Reeves", "Michael Nyqvist");
        assertThat(fmt.names(null)).isEmpty();
    }
}
