package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.domain.MediaRules;
import com.efeocakli.filmtakip.dto.LibraryStats;
import com.efeocakli.filmtakip.dto.LibraryStats.Bucket;
import com.efeocakli.filmtakip.dto.LibraryStats.MonthBucket;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.repository.MediaRepository;
import com.efeocakli.filmtakip.util.TurkishOrdering;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * İstatistik hesapları. Kişisel kütüphane küçük (yüzlerce–birkaç bin kayıt) olduğundan hesaplar tek sorgu sonrası
 * bellekte yapılır; bu, sorguları basit tutar ve hesapları birim testiyle doğrulanabilir kılar.
 */
@Service
@Transactional(readOnly = true)
public class StatsService {

    private static final String UNCATEGORIZED = "Türsüz";

    private final MediaRepository mediaRepository;
    private final Clock clock;

    public StatsService(MediaRepository mediaRepository, Clock clock) {
        this.mediaRepository = mediaRepository;
        this.clock = clock;
    }

    public LibraryStats compute() {
        return compute(mediaRepository.findAll());
    }

    /** Test edilebilirlik için: verilen listeden hesaplar. */
    LibraryStats compute(List<Media> all) {
        long films = all.stream().filter(m -> m.getType() == MediaType.FILM).count();
        long series = all.stream().filter(m -> m.getType() == MediaType.DIZI).count();
        long watched = countStatus(all, WatchStatus.IZLENDI);
        long watching = countStatus(all, WatchStatus.IZLENIYOR);
        long toWatch = countStatus(all, WatchStatus.IZLENECEK);
        long minutes = all.stream().mapToLong(Media::getWatchedMinutes).sum();

        List<Media> rated = all.stream().filter(m -> m.getRating() != null && MediaRules.isValidRating(m.getRating())).toList();
        Double average = rated.isEmpty() ? null : rated.stream().mapToInt(Media::getRating).average().orElse(0);
        int[] histogram = new int[MediaRules.RATING_MAX];
        rated.forEach(m -> histogram[m.getRating() - 1]++);

        LocalDate today = LocalDate.now(clock);
        long watchedThisYear = all.stream()
                .filter(m -> m.getWatchStatus() == WatchStatus.IZLENDI && m.getWatchedOn() != null
                        && m.getWatchedOn().getYear() == today.getYear())
                .count();

        List<Media> topRated = all.stream()
                .filter(m -> m.getRating() != null && m.getWatchStatus() != WatchStatus.IZLENECEK)
                .sorted(Comparator.comparing(Media::getRating, Comparator.reverseOrder())
                        .thenComparing(Media::getWatchedOn, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(TurkishOrdering.by(Media::getTitle)))
                .limit(6)
                .toList();

        List<Bucket> byPlatform = new ArrayList<>(buckets(all, m -> m.getPlatform() == null
                ? Platform.DIGER.getLabel() : m.getPlatform().getLabel()));
        // "Diğer" belirsiz bir değerdir: büyüklüğü ne olursa olsun en sonda gösterilir.
        byPlatform.sort(Comparator.comparing((Bucket b) -> b.label().equals(Platform.DIGER.getLabel()) ? 1 : 0));

        return new LibraryStats(all.size(), films, series, watched, watching, toWatch, minutes,
                average, rated.size(), histogram,
                buckets(all, m -> m.getCategory() == null ? UNCATEGORIZED : m.getCategory().getName()),
                List.copyOf(byPlatform),
                decadeBuckets(all),
                topRated, watchedThisYear,
                months(all, today));
    }

    private static long countStatus(List<Media> all, WatchStatus status) {
        return all.stream().filter(m -> m.getWatchStatus() == status).count();
    }

    /** Etikete göre gruplar; çoktan aza (eşitlikte Türk alfabesiyle) sıralar. */
    private static List<Bucket> buckets(List<Media> all, Function<Media, String> label) {
        Map<String, long[]> map = new LinkedHashMap<>();
        for (Media m : all) {
            long[] c = map.computeIfAbsent(label.apply(m), k -> new long[2]);
            c[0]++;
            if (m.getWatchStatus() == WatchStatus.IZLENDI) {
                c[1]++;
            }
        }
        return map.entrySet().stream()
                .map(e -> new Bucket(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong(Bucket::count).reversed().thenComparing(TurkishOrdering.by(Bucket::label)))
                .toList();
    }

    /** On yıllara göre dağılım ("1990’lar", "2010’lar"); eskiden yeniye sıralı. Yılı olmayanlar sayılmaz. */
    private static List<Bucket> decadeBuckets(List<Media> all) {
        Map<Integer, long[]> map = new LinkedHashMap<>();
        for (Media m : all) {
            if (m.getReleaseYear() == null) {
                continue;
            }
            long[] c = map.computeIfAbsent((m.getReleaseYear() / 10) * 10, k -> new long[2]);
            c[0]++;
            if (m.getWatchStatus() == WatchStatus.IZLENDI) {
                c[1]++;
            }
        }
        return map.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new Bucket(decadeLabel(e.getKey()), e.getValue()[0], e.getValue()[1]))
                .toList();
    }

    /** Son 12 ay (bu ay dahil), eskiden yeniye: o ay izleme tarihi olan (bitirilen) yapım sayısı. */
    static List<MonthBucket> months(List<Media> all, LocalDate today) {
        YearMonth current = YearMonth.from(today);
        Map<YearMonth, Long> counts = new LinkedHashMap<>();
        for (int i = 11; i >= 0; i--) {
            counts.put(current.minusMonths(i), 0L);
        }
        for (Media m : all) {
            if (m.getWatchStatus() == WatchStatus.IZLENDI && m.getWatchedOn() != null) {
                counts.computeIfPresent(YearMonth.from(m.getWatchedOn()), (k, v) -> v + 1);
            }
        }
        return counts.entrySet().stream()
                .map(e -> new MonthBucket(
                        e.getKey().getMonth().getDisplayName(TextStyle.SHORT, TurkishOrdering.TR),
                        e.getKey().getMonth().getDisplayName(TextStyle.FULL, TurkishOrdering.TR) + " " + e.getKey().getYear(),
                        e.getKey().getYear(), e.getValue()))
                .toList();
    }

    /**
     * On yıl etiketi, Türkçe ünlü uyumuna göre: 1960’lar, 1970’ler, 1980’ler, 1990’lar, 2000’ler, 2010’lar, 2020’ler.
     * Ek, sayının son sözcüğüne bağlıdır (altmış → lar, yetmiş → ler, doksan → lar, bin → ler, on → lar, yirmi → ler).
     */
    static String decadeLabel(int decade) {
        String suffix = switch (decade % 100) {
            case 10, 30, 40, 60, 90 -> "lar";
            default -> "ler";                       // 0 (yüz/bin), 20, 50, 70, 80
        };
        return decade + "’" + suffix;
    }
}
