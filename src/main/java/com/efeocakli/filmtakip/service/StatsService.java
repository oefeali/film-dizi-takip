package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.dto.LibraryStats;
import com.efeocakli.filmtakip.dto.LibraryStats.Bucket;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.repository.MediaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * İstatistik hesapları. Kütüphane küçük (yüzlerce kayıt) olduğundan hesaplar bellekte yapılır;
 * bu, sorguları basit tutar ve testi kolaylaştırır.
 */
@Service
@Transactional(readOnly = true)
public class StatsService {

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

        List<Media> rated = all.stream().filter(m -> m.getRating() != null).toList();
        Double average = rated.isEmpty() ? null
                : rated.stream().mapToInt(Media::getRating).average().orElse(0);
        int[] histogram = new int[10];
        rated.forEach(m -> histogram[m.getRating() - 1]++);

        int thisYear = LocalDate.now(clock).getYear();
        long watchedThisYear = all.stream()
                .filter(m -> m.getWatchStatus() == WatchStatus.IZLENDI && m.getWatchedOn() != null
                        && m.getWatchedOn().getYear() == thisYear)
                .count();

        List<Media> topRated = all.stream()
                .filter(m -> m.getRating() != null && m.getWatchStatus() != WatchStatus.IZLENECEK)
                .sorted(Comparator.comparing(Media::getRating, Comparator.reverseOrder())
                        .thenComparing(Media::getWatchedOn, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Media::getTitle, String.CASE_INSENSITIVE_ORDER))
                .limit(5)
                .toList();

        return new LibraryStats(all.size(), films, series, watched, watching, toWatch, minutes,
                average, rated.size(), histogram,
                buckets(all, m -> m.getCategory() == null ? "Türsüz" : m.getCategory().getName()),
                buckets(all, m -> m.getPlatform() == null ? "Diğer" : m.getPlatform().getLabel()),
                decadeBuckets(all),
                topRated, watchedThisYear);
    }

    private static long countStatus(List<Media> all, WatchStatus status) {
        return all.stream().filter(m -> m.getWatchStatus() == status).count();
    }

    /** Etikete göre gruplar; çoktan aza (eşitlikte alfabetik) sıralar. */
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
                .sorted(Comparator.comparingLong(Bucket::count).reversed().thenComparing(Bucket::label))
                .toList();
    }

    /** On yıllara göre dağılım ("1990'lar", "2010'lar"); eskiden yeniye sıralı. Yılı olmayanlar sayılmaz. */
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
