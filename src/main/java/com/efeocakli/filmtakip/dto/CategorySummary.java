package com.efeocakli.filmtakip.dto;

import java.util.List;

/**
 * Türler sayfasındaki bir satır: tür bilgisi, içindeki yapım sayıları ve satırda gösterilecek birkaç afiş.
 * Sayılar JPQL yapıcı ifadesiyle doldurulur (bkz. CategoryRepository); afişler serviste eklenir.
 */
public record CategorySummary(Long id, String name, String description, Long total, Long watched,
                              List<String> posters) {

    /** JPQL yapıcı ifadesi için (afişsiz). */
    public CategorySummary(Long id, String name, String description, Long total, Long watched) {
        this(id, name, description, total, watched, List.of());
    }

    public CategorySummary {
        posters = posters == null ? List.of() : List.copyOf(posters);
    }

    public CategorySummary withPosters(List<String> urls) {
        return new CategorySummary(id, name, description, total, watched, urls);
    }

    public long totalCount() {
        return total == null ? 0 : total;
    }

    public long watchedCount() {
        return watched == null ? 0 : watched;
    }

    /** İzlenen oranı, 0–100. */
    public int watchedPercent() {
        long t = totalCount();
        return t == 0 ? 0 : (int) Math.round(100.0 * watchedCount() / t);
    }

    public boolean isEmpty() {
        return totalCount() == 0;
    }
}
