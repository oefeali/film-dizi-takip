package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;

import java.util.List;

/**
 * Kütüphanenin istatistik özeti (İstatistikler sayfası ve ana sayfa özet şeridi).
 * Tüm sayılar gerçek veriden hesaplanır; örnek/uydurma rakam yoktur.
 *
 * @param ratingHistogram 10 elemanlı dizi: indeks 0 → puan 1, indeks 9 → puan 10
 */
public record LibraryStats(long total,
                           long films,
                           long series,
                           long watched,
                           long watching,
                           long toWatch,
                           long watchedMinutes,
                           Double averageRating,
                           int ratedCount,
                           int[] ratingHistogram,
                           List<Bucket> byCategory,
                           List<Bucket> byPlatform,
                           List<Bucket> byDecade,
                           List<Media> topRated,
                           long watchedThisYear) {

    /** Bir dağılım satırı: etiket, toplam ve bunlardan izlenenler. */
    public record Bucket(String label, long count, long watched) {

        /** Çubuk uzunluğu için en büyük değere göre yüzde (0–100). */
        public int percentOf(long max) {
            return max <= 0 ? 0 : (int) Math.round(100.0 * count / max);
        }
    }

    public static long maxCount(List<Bucket> buckets) {
        return buckets.stream().mapToLong(Bucket::count).max().orElse(0);
    }

    public int histogramMax() {
        int max = 0;
        for (int v : ratingHistogram) {
            max = Math.max(max, v);
        }
        return max;
    }

    /** Ekran okuyucu için puan dağılımının metni: "3, 0, 1, …" (1'den 10'a). */
    public String histogramSummary() {
        return java.util.Arrays.stream(ratingHistogram).mapToObj(String::valueOf)
                .collect(java.util.stream.Collectors.joining(", "));
    }

    public long watchedHours() {
        return watchedMinutes / 60;
    }

    public long watchedDays() {
        return watchedMinutes / (60 * 24);
    }

    public boolean isEmpty() {
        return total == 0;
    }
}
