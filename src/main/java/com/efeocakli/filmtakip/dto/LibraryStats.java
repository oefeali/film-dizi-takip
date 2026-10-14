package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Kütüphanenin istatistik özeti (İstatistikler sayfası ve ana sayfa özeti).
 * Tüm sayılar gerçek veriden hesaplanır; örnek/uydurma rakam yoktur.
 *
 * @param ratingHistogram 10 elemanlı dizi: indeks 0 → puan 1, indeks 9 → puan 10
 * @param months          son 12 ay, eskiden yeniye: o ay bitirilen yapım sayısı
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
                           long watchedThisYear,
                           List<MonthBucket> months) {

    /** Bir dağılım satırı: etiket, toplam ve bunlardan izlenenler. */
    public record Bucket(String label, long count, long watched) {

        /** Toplamın, en büyük toplama göre yüzdesi (çubuğun iz uzunluğu). */
        public int percentOf(long max) {
            return max <= 0 ? 0 : (int) Math.round(100.0 * count / max);
        }

        /** İzlenenin, en büyük toplama göre yüzdesi (çubuğun dolu kısmı). */
        public int watchedPercentOf(long max) {
            return max <= 0 ? 0 : (int) Math.round(100.0 * watched / max);
        }

        /** Bu satırın, tüm toplam içindeki payı (yığılmış şerit için). */
        public double shareOf(long sum) {
            return sum <= 0 ? 0 : 100.0 * count / sum;
        }

        /** {@link #shareOf} yuvarlanmış hali (0–100); şablonda data-p için. */
        public int sharePercent(long sum) {
            return (int) Math.round(shareOf(sum));
        }
    }

    /** Aylık etkinlik: "Eki", "Kas"… kısa ay adı, yıl ve o ay bitirilen yapım sayısı. */
    public record MonthBucket(String label, String longLabel, int year, long count) {

        public int percentOf(long max) {
            return max <= 0 ? 0 : (int) Math.round(100.0 * count / max);
        }
    }

    public static long maxCount(List<Bucket> buckets) {
        return buckets.stream().mapToLong(Bucket::count).max().orElse(0);
    }

    public static long sumCount(List<Bucket> buckets) {
        return buckets.stream().mapToLong(Bucket::count).sum();
    }

    public long categoryMax() {
        return maxCount(byCategory);
    }

    public long decadeMax() {
        return maxCount(byDecade);
    }

    public long platformSum() {
        return sumCount(byPlatform);
    }

    public long monthsMax() {
        return months.stream().mapToLong(MonthBucket::count).max().orElse(0);
    }

    public long monthsTotal() {
        return months.stream().mapToLong(MonthBucket::count).sum();
    }

    public int histogramMax() {
        return Arrays.stream(ratingHistogram).max().orElse(0);
    }

    /** Puan çubuğunun yüksekliği için yüzde (0–100). */
    public int histogramPercent(int rating) {
        int max = histogramMax();
        return max == 0 ? 0 : (int) Math.round(100.0 * ratingHistogram[rating - 1] / max);
    }

    /**
     * Histogramda gösterilecek puanlar: verilen en düşük puandan 10'a kadar, ama en az 6–10 arası.
     * Hiç kullanılmamış 1–5 sütunları ekranın yarısını boş bırakmasın diye gizlenir.
     */
    public List<Integer> histogramRange() {
        int first = 6;
        for (int i = 0; i < ratingHistogram.length; i++) {
            if (ratingHistogram[i] > 0) {
                first = Math.min(i + 1, 6);
                break;
            }
        }
        return java.util.stream.IntStream.rangeClosed(first, 10).boxed().toList();
    }

    /** Ekran okuyucu için puan dağılımının metni: "1 puan: 0, 2 puan: 0, …". */
    public String histogramSummary() {
        return java.util.stream.IntStream.range(0, ratingHistogram.length)
                .mapToObj(i -> (i + 1) + " puan: " + ratingHistogram[i])
                .collect(Collectors.joining(", "));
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
