package com.efeocakli.filmtakip.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Bir dizinin sezon/bölüm haritası ve izleme konumu (değer nesnesi, veritabanına yazılmaz).
 * <p>
 * Seans dizileri <b>doğrusal</b> izlendiğini varsayar: "izlenen bölüm sayısı = 23" demek, sezonlar sırasıyla
 * dizildiğinde ilk 23 bölümün izlendiği demektir. Böylece tek bir sayıdan "sıradaki: 3. sezon 4. bölüm" ve
 * sezon şeridindeki her karenin durumu hesaplanır (bkz. docs/adr/0006).
 *
 * @param seasonCounts sezon başına bölüm sayıları (1. sezondan başlayarak); bilinmiyorsa boş
 * @param watched      izlenen bölüm sayısı (0 ve üzeri)
 */
public record EpisodeMap(List<Integer> seasonCounts, int watched) {

    /** Haritada gösterilebilecek en fazla sezon/bölüm (bozuk veriye karşı üst sınır). */
    private static final int MAX_SEASONS = 100;
    private static final int MAX_EPISODES_PER_SEASON = 500;

    public EpisodeMap {
        seasonCounts = seasonCounts == null ? List.of() : List.copyOf(seasonCounts);
        watched = Math.max(0, watched);
    }

    /** "10,10,8" → [10, 10, 8]. Geçersiz, sıfır ya da negatif parçalar haritayı bilinmez (boş) yapar. */
    public static List<Integer> parse(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        String[] parts = csv.split(",");
        if (parts.length > MAX_SEASONS) {
            return List.of();
        }
        List<Integer> counts = new ArrayList<>(parts.length);
        for (String part : parts) {
            try {
                int n = Integer.parseInt(part.strip());
                if (n <= 0 || n > MAX_EPISODES_PER_SEASON) {
                    return List.of();
                }
                counts.add(n);
            } catch (NumberFormatException ex) {
                return List.of();
            }
        }
        return Collections.unmodifiableList(counts);
    }

    /** [10, 10, 8] → "10,10,8"; boş liste → null. */
    public static String format(List<Integer> counts) {
        if (counts == null || counts.isEmpty()) {
            return null;
        }
        return String.join(",", counts.stream().map(String::valueOf).toList());
    }

    public boolean isKnown() {
        return !seasonCounts.isEmpty();
    }

    public int totalEpisodes() {
        return seasonCounts.stream().mapToInt(Integer::intValue).sum();
    }

    public boolean isFinished() {
        return isKnown() && watched >= totalEpisodes();
    }

    /** Sıradaki bölüm; harita bilinmiyorsa ya da dizi bittiyse {@code null}. */
    public EpisodeRef next() {
        return isKnown() && !isFinished() ? locate(watched + 1) : null;
    }

    /** En son izlenen bölüm; hiç izlenmediyse ya da harita bilinmiyorsa {@code null}. */
    public EpisodeRef last() {
        return isKnown() && watched > 0 ? locate(Math.min(watched, totalEpisodes())) : null;
    }

    /** 1'den başlayan genel sıra numarasındaki bölümün sezon/bölüm karşılığı. */
    public EpisodeRef locate(int absolute) {
        int remaining = absolute;
        for (int s = 0; s < seasonCounts.size(); s++) {
            int count = seasonCounts.get(s);
            if (remaining <= count) {
                return new EpisodeRef(s + 1, remaining, absolute);
            }
            remaining -= count;
        }
        return null;
    }

    /** Sezon şeridi için satırlar: her sezonun bölüm kareleri ve durumları. */
    public List<SeasonRow> rows() {
        List<SeasonRow> rows = new ArrayList<>(seasonCounts.size());
        int offset = 0;
        for (int s = 0; s < seasonCounts.size(); s++) {
            int count = seasonCounts.get(s);
            int watchedHere = Math.max(0, Math.min(count, watched - offset));
            rows.add(new SeasonRow(s + 1, count, watchedHere, offset));
            offset += count;
        }
        return rows;
    }

    /** Sezon içindeki bir bölümün konumu. {@code absolute}: tüm dizide 1'den başlayan sıra. */
    public record EpisodeRef(int season, int episode, int absolute) {

        /** "S3 · B4" */
        public String code() {
            return "S" + season + " · B" + episode;
        }

        /** "3. sezon, 4. bölüm" */
        public String label() {
            return season + ". sezon, " + episode + ". bölüm";
        }
    }

    /**
     * Bir sezon satırı.
     *
     * @param offset bu sezondan önceki toplam bölüm sayısı (karenin genel sıra numarası = offset + bölüm)
     */
    public record SeasonRow(int number, int episodes, int watched, int offset) {

        public boolean isComplete() {
            return watched >= episodes;
        }

        public boolean isStarted() {
            return watched > 0;
        }

        /** 1..episodes — şablonda kareleri dizmek için. */
        public List<Integer> episodeNumbers() {
            List<Integer> numbers = new ArrayList<>(episodes);
            for (int e = 1; e <= episodes; e++) {
                numbers.add(e);
            }
            return numbers;
        }
    }
}
