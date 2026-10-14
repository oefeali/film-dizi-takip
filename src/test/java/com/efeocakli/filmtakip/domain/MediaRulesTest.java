package com.efeocakli.filmtakip.domain;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("MediaRules — yapım tutarlılık kuralları")
class MediaRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 14);

    private static Media series(WatchStatus status, Integer total, Integer watched) {
        Media m = new Media();
        m.setTitle("Dizi");
        m.setType(MediaType.DIZI);
        m.setWatchStatus(status);
        m.setEpisodesTotal(total);
        m.setEpisodesWatched(watched);
        return m;
    }

    private static Media film(WatchStatus status) {
        Media m = new Media();
        m.setTitle("Film");
        m.setType(MediaType.FILM);
        m.setWatchStatus(status);
        return m;
    }

    @Test
    @DisplayName("Puan 1–10 arasında ya da boş olmalı")
    void ratingBounds() {
        assertThat(MediaRules.isValidRating(null)).isTrue();
        assertThat(MediaRules.isValidRating(1)).isTrue();
        assertThat(MediaRules.isValidRating(10)).isTrue();
        assertThat(MediaRules.isValidRating(0)).isFalse();
        assertThat(MediaRules.isValidRating(11)).isFalse();
    }

    @Nested
    @DisplayName("Durum değişikliği")
    class ChangeStatus {

        @Test
        @DisplayName("İzlendi: dizide tüm bölümler izlenir ve bugünün tarihi yazılır")
        void watchedCompletesSeries() {
            Media m = series(WatchStatus.IZLENIYOR, 10, 3);
            MediaRules.changeStatus(m, WatchStatus.IZLENDI, TODAY);
            assertThat(m.getEpisodesWatched()).isEqualTo(10);
            assertThat(m.getWatchedOn()).isEqualTo(TODAY);
        }

        @Test
        @DisplayName("İzlenecek: ilerleme sıfırlanır, izleme tarihi silinir")
        void toWatchResets() {
            Media m = series(WatchStatus.IZLENDI, 10, 10);
            m.setWatchedOn(TODAY.minusDays(3));
            MediaRules.changeStatus(m, WatchStatus.IZLENECEK, TODAY);
            assertThat(m.getEpisodesWatched()).isZero();
            assertThat(m.getWatchedOn()).isNull();
        }

        @Test
        @DisplayName("İzlendi → İzleniyor: yeniden izleme baştan başlar")
        void rewatchRestarts() {
            Media m = series(WatchStatus.IZLENDI, 8, 8);
            MediaRules.changeStatus(m, WatchStatus.IZLENIYOR, TODAY);
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENIYOR);
            assertThat(m.getEpisodesWatched()).isZero();
        }

        @Test
        @DisplayName("Filmde bölüm alanları her zaman boştur")
        void filmHasNoEpisodes() {
            Media m = film(WatchStatus.IZLENECEK);
            m.setSeasons(3);
            m.setEpisodesTotal(10);
            m.setSeasonEpisodes("5,5");
            MediaRules.changeStatus(m, WatchStatus.IZLENDI, TODAY);
            assertThat(m.getSeasons()).isNull();
            assertThat(m.getEpisodesTotal()).isNull();
            assertThat(m.getEpisodesWatched()).isNull();
            assertThat(m.getSeasonEpisodes()).isNull();
            assertThat(m.getWatchedOn()).isEqualTo(TODAY);
        }

        @Test
        @DisplayName("Var olan izleme tarihi korunur")
        void keepsExistingDate() {
            Media m = film(WatchStatus.IZLENDI);
            LocalDate earlier = TODAY.minusYears(1);
            m.setWatchedOn(earlier);
            MediaRules.changeStatus(m, WatchStatus.IZLENDI, TODAY);
            assertThat(m.getWatchedOn()).isEqualTo(earlier);
        }
    }

    @Nested
    @DisplayName("Bölüm ilerlemesi")
    class ChangeProgress {

        @Test
        @DisplayName("İlk bölüm izlenince durum İzleniyor olur")
        void firstEpisodeStartsWatching() {
            Media m = series(WatchStatus.IZLENECEK, 10, 0);
            MediaRules.changeProgress(m, 1, TODAY);
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENIYOR);
        }

        @Test
        @DisplayName("Son bölüm izlenince durum İzlendi olur; toplamı aşan değer kırpılır")
        void lastEpisodeFinishes() {
            Media m = series(WatchStatus.IZLENIYOR, 10, 9);
            MediaRules.changeProgress(m, 99, TODAY);
            assertThat(m.getEpisodesWatched()).isEqualTo(10);
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENDI);
            assertThat(m.getWatchedOn()).isEqualTo(TODAY);
        }

        @Test
        @DisplayName("Sıfıra inen ilerleme İzlenecek demektir; negatif değer sıfırlanır")
        void zeroMeansToWatch() {
            Media m = series(WatchStatus.IZLENIYOR, 10, 2);
            MediaRules.changeProgress(m, -5, TODAY);
            assertThat(m.getEpisodesWatched()).isZero();
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENECEK);
        }

        @Test
        @DisplayName("Toplamı bilinmeyen dizide İzlendi durumu ilerlemeyle kaybolmaz")
        void unknownTotalKeepsWatched() {
            Media m = series(WatchStatus.IZLENDI, null, 4);
            MediaRules.changeProgress(m, 5, TODAY);
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENDI);
            assertThat(m.getEpisodesWatched()).isEqualTo(5);
        }
    }

    @Nested
    @DisplayName("Uzlaştırma (formdan kayıt)")
    class Reconcile {

        @Test
        @DisplayName("Sezon haritası sezon ve toplam bölüm sayısını belirler")
        void mapDrivesTotals() {
            Media m = series(WatchStatus.IZLENIYOR, 99, 3);
            m.setSeasons(1);
            m.setSeasonEpisodes(" 4,6 ");
            MediaRules.reconcile(m, TODAY);
            assertThat(m.getSeasonEpisodes()).isEqualTo("4,6");
            assertThat(m.getSeasons()).isEqualTo(2);
            assertThat(m.getEpisodesTotal()).isEqualTo(10);
        }

        @Test
        @DisplayName("Geçersiz harita silinir")
        void invalidMapCleared() {
            Media m = series(WatchStatus.IZLENECEK, 10, 0);
            m.setSeasonEpisodes("abc");
            MediaRules.reconcile(m, TODAY);
            assertThat(m.getSeasonEpisodes()).isNull();
        }

        @Test
        @DisplayName("İlerlemesi olan İzlenecek dizi İzleniyor sayılır")
        void progressImpliesWatching() {
            Media m = series(WatchStatus.IZLENECEK, 10, 4);
            MediaRules.reconcile(m, TODAY);
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENIYOR);
        }

        @Test
        @DisplayName("Son bölüme gelmiş İzleniyor dizi İzlendi olur")
        void completeImpliesWatched() {
            Media m = series(WatchStatus.IZLENIYOR, 6, 6);
            MediaRules.reconcile(m, TODAY);
            assertThat(m.getWatchStatus()).isEqualTo(WatchStatus.IZLENDI);
            assertThat(m.getWatchedOn()).isEqualTo(TODAY);
        }

        @Test
        @DisplayName("İzlendi olmayan yapımın izleme tarihi silinir")
        void dateOnlyWhenWatched() {
            Media m = film(WatchStatus.IZLENIYOR);
            m.setWatchedOn(TODAY);
            MediaRules.reconcile(m, TODAY);
            assertThat(m.getWatchedOn()).isNull();
        }
    }
}
