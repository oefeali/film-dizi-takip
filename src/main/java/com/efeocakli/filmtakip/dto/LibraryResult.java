package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;

import java.util.List;
import java.util.Map;

/**
 * Kütüphane sorgusunun sonucu: bu sayfada görüntülenecek yapımlar, sayfalama bilgisi ve sekmelerdeki sayılar.
 * Durum sayıları "durum hariç tüm süzgeçler" için, biçim sayıları "biçim hariç tüm süzgeçler" için hesaplanır;
 * böylece bir sekmeye tıklamadan önce içinde kaç yapım olduğu bilinir.
 *
 * @param items      bu sayfadaki yapımlar
 * @param totalItems süzgeçlerin tamamına uyan yapım sayısı (tüm sayfalar)
 * @param page       1'den başlayan sayfa numarası (geçerli aralığa sıkıştırılmış)
 * @param pageSize   sayfa başına yapım
 */
public record LibraryResult(List<Media> items,
                            long totalItems,
                            int page,
                            int pageSize,
                            Map<WatchStatus, Long> statusCounts,
                            Map<MediaType, Long> typeCounts) {

    public long statusCount(WatchStatus status) {
        return statusCounts.getOrDefault(status, 0L);
    }

    public long typeCount(MediaType type) {
        return typeCounts.getOrDefault(type, 0L);
    }

    /** Biçim süzgeci olmadan toplam ("Tümü"). */
    public long typeTotal() {
        return typeCounts.values().stream().mapToLong(Long::longValue).sum();
    }

    /** Durum süzgeci olmadan toplam ("Tümü"). */
    public long statusTotal() {
        return statusCounts.values().stream().mapToLong(Long::longValue).sum();
    }

    public int totalPages() {
        return pageSize <= 0 ? 1 : (int) Math.max(1, (totalItems + pageSize - 1) / pageSize);
    }

    public boolean hasPrevious() {
        return page > 1;
    }

    public boolean hasNext() {
        return page < totalPages();
    }

    /** Bu sayfadaki ilk yapımın genel sırası (1'den başlar); boş sonuçta 0. */
    public long firstIndex() {
        return items.isEmpty() ? 0 : (long) (page - 1) * pageSize + 1;
    }

    public long lastIndex() {
        return items.isEmpty() ? 0 : firstIndex() + items.size() - 1;
    }
}
