package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;

import java.util.List;
import java.util.Map;

/**
 * Kütüphane sorgusunun sonucu: görüntülenecek yapımlar + sekmelerdeki sayılar.
 * Durum sayıları "durum hariç tüm süzgeçler" için, tür sayıları "tür hariç tüm süzgeçler" için hesaplanır;
 * böylece bir sekmeye tıklamadan önce içinde kaç yapım olduğu bilinir.
 */
public record LibraryResult(List<Media> items,
                            Map<WatchStatus, Long> statusCounts,
                            Map<MediaType, Long> typeCounts,
                            long scopeTotal) {

    public long statusCount(WatchStatus status) {
        return statusCounts.getOrDefault(status, 0L);
    }

    public long typeCount(MediaType type) {
        return typeCounts.getOrDefault(type, 0L);
    }

    /** "Tümü" sekmesindeki sayı: tür süzgeci olmadan toplam. */
    public long typeTotal() {
        return typeCounts.values().stream().mapToLong(Long::longValue).sum();
    }

    /** "Tümü" durum sekmesindeki sayı: durum süzgeci olmadan toplam. */
    public long statusTotal() {
        return statusCounts.values().stream().mapToLong(Long::longValue).sum();
    }
}
