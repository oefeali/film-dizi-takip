package com.efeocakli.filmtakip.domain;

import com.efeocakli.filmtakip.domain.EpisodeMap.EpisodeRef;
import com.efeocakli.filmtakip.domain.EpisodeMap.SeasonRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EpisodeMap — sezon haritası ve sıradaki bölüm")
class EpisodeMapTest {

    @Test
    @DisplayName("\"10, 10,8\" ayrıştırılır ve normal biçime döner")
    void parsesAndFormats() {
        List<Integer> counts = EpisodeMap.parse("10, 10,8");
        assertThat(counts).containsExactly(10, 10, 8);
        assertThat(EpisodeMap.format(counts)).isEqualTo("10,10,8");
        assertThat(EpisodeMap.format(List.of())).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"10,x,8", "10,0", "-1", "501", " , "})
    @DisplayName("Geçersiz ya da sınır dışı harita bilinmez (boş) sayılır")
    void rejectsInvalidMaps(String csv) {
        assertThat(EpisodeMap.parse(csv)).isEmpty();
    }

    @Test
    @DisplayName("Sıradaki bölüm sezon sınırını doğru geçer")
    void nextCrossesSeasonBoundary() {
        EpisodeMap map = new EpisodeMap(List.of(10, 10, 8), 10);
        EpisodeRef next = map.next();
        assertThat(next).isEqualTo(new EpisodeRef(2, 1, 11));
        assertThat(next.code()).isEqualTo("S2 · B1");
        assertThat(next.label()).isEqualTo("2. sezon, 1. bölüm");
        assertThat(map.last()).isEqualTo(new EpisodeRef(1, 10, 10));
        assertThat(map.totalEpisodes()).isEqualTo(28);
    }

    @Test
    @DisplayName("Bitmiş dizide sıradaki bölüm yoktur; hiç izlenmemişte son bölüm yoktur")
    void finishedAndUnstarted() {
        EpisodeMap finished = new EpisodeMap(List.of(3, 2), 5);
        assertThat(finished.isFinished()).isTrue();
        assertThat(finished.next()).isNull();
        assertThat(finished.last()).isEqualTo(new EpisodeRef(2, 2, 5));

        EpisodeMap fresh = new EpisodeMap(List.of(3, 2), -4);
        assertThat(fresh.watched()).isZero();
        assertThat(fresh.last()).isNull();
        assertThat(fresh.next()).isEqualTo(new EpisodeRef(1, 1, 1));
    }

    @Test
    @DisplayName("Harita bilinmiyorsa hiçbir bölüm hesaplanmaz")
    void unknownMap() {
        EpisodeMap unknown = new EpisodeMap(null, 7);
        assertThat(unknown.isKnown()).isFalse();
        assertThat(unknown.next()).isNull();
        assertThat(unknown.last()).isNull();
        assertThat(unknown.rows()).isEmpty();
        assertThat(new EpisodeMap(List.of(2), 0).locate(3)).isNull();
    }

    @Test
    @DisplayName("Sezon satırları izlenen sayısını ve genel sıra kaydırmasını taşır")
    void rows() {
        List<SeasonRow> rows = new EpisodeMap(List.of(4, 3), 5).rows();
        assertThat(rows).containsExactly(new SeasonRow(1, 4, 4, 0), new SeasonRow(2, 3, 1, 4));
        assertThat(rows.get(0).isComplete()).isTrue();
        assertThat(rows.get(1).isStarted()).isTrue();
        assertThat(rows.get(1).isComplete()).isFalse();
        assertThat(rows.get(1).episodeNumbers()).containsExactly(1, 2, 3);
    }
}
