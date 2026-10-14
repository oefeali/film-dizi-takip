package com.efeocakli.filmtakip.dto;

/**
 * Türler sayfasındaki bir satır: tür bilgisi + içindeki yapım sayıları.
 * JPQL yapıcı ifadesiyle doldurulur (bkz. CategoryRepository).
 */
public record CategorySummary(Long id, String name, String description, Long total, Long watched) {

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
