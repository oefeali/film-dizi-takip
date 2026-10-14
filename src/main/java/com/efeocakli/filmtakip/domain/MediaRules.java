package com.efeocakli.filmtakip.domain;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.WatchStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * Bir yapımın tutarlılık kuralları — <b>tek yerde</b>. Formdan kayıt, hızlı eylemler ve "Geri al"
 * aynı değişmezleri bu sınıf üzerinden uygular.
 *
 * <h2>Değişmezler</h2>
 * <ol>
 *   <li>Filmde sezon/bölüm alanları boştur.</li>
 *   <li>Dizide sezon haritası biliniyorsa toplam bölüm ve sezon sayısı haritadan türetilir.</li>
 *   <li>İzlenen bölüm 0 ile toplam arasındadır.</li>
 *   <li>Toplamı bilinen dizide: "İzlendi" ⇔ tüm bölümler izlendi; "İzleniyor" ⇒ en az bir bölüm kaldı.</li>
 *   <li>İzleme tarihi yalnızca "İzlendi" durumunda vardır; "İzlendi" olup tarihi olmayan yapıma bugün yazılır.</li>
 * </ol>
 */
public final class MediaRules {

    public static final int TITLE_MAX = 150;
    public static final int RATING_MIN = 1;
    public static final int RATING_MAX = 10;
    public static final int NOTES_MAX = 2000;
    public static final int DESCRIPTION_MAX = 1000;
    public static final int YEAR_MIN = 1888;
    public static final int YEAR_MAX = 2100;
    public static final int RUNTIME_MAX = 1500;
    public static final int EPISODES_MAX = 10_000;

    private MediaRules() {
    }

    public static boolean isValidRating(Integer rating) {
        return rating == null || (rating >= RATING_MIN && rating <= RATING_MAX);
    }

    /**
     * Durumu açıkça ayarlar (kullanıcı "İzlendi"ye bastı vb.) ve bağlı alanları buna göre düzenler.
     * <ul>
     *   <li>İzlendi: dizide tüm bölümler izlenmiş sayılır.</li>
     *   <li>İzlenecek: dizide ilerleme sıfırlanır.</li>
     *   <li>İzlendi → İzleniyor: dizide "yeniden izliyorum" anlamına gelir; ilerleme baştan başlar.</li>
     * </ul>
     */
    public static void changeStatus(Media m, WatchStatus target, LocalDate today) {
        WatchStatus previous = m.getWatchStatus();
        m.setWatchStatus(target);
        if (m.isSeries()) {
            Integer total = m.getEpisodesTotal();
            switch (target) {
                case IZLENDI -> {
                    if (total != null) {
                        m.setEpisodesWatched(total);
                    }
                }
                case IZLENECEK -> m.setEpisodesWatched(0);
                case IZLENIYOR -> {
                    if (previous == WatchStatus.IZLENDI && total != null && m.getWatchedEpisodeCount() >= total) {
                        m.setEpisodesWatched(0);
                    }
                }
            }
        }
        reconcile(m, today);
    }

    /**
     * Dizide izlenen bölüm sayısını mutlak olarak ayarlar; durum ilerlemeye göre güncellenir.
     * Toplamı bilinmeyen dizide "İzlendi" durumu ilerleme artışıyla kaybolmaz.
     */
    public static void changeProgress(Media m, int watched, LocalDate today) {
        Integer total = m.getEpisodesTotal();
        int value = Math.max(0, total == null ? watched : Math.min(watched, total));
        m.setEpisodesWatched(value);
        if (total != null && value >= total) {
            m.setWatchStatus(WatchStatus.IZLENDI);
        } else if (value > 0) {
            if (!(total == null && m.getWatchStatus() == WatchStatus.IZLENDI)) {
                m.setWatchStatus(WatchStatus.IZLENIYOR);
            }
        } else {
            m.setWatchStatus(WatchStatus.IZLENECEK);
        }
        reconcile(m, today);
    }

    /**
     * Formdan gelen (ya da geri yüklenen) kaydı değişmezlere uydurur. Form semantiği:
     * ilerlemesi olan "İzlenecek" dizi "İzleniyor" sayılır; son bölüme gelmiş "İzleniyor" dizi "İzlendi" olur.
     */
    public static void reconcile(Media m, LocalDate today) {
        if (!m.isSeries()) {
            m.setSeasons(null);
            m.setEpisodesTotal(null);
            m.setEpisodesWatched(null);
            m.setSeasonEpisodes(null);
        } else {
            reconcileSeries(m);
        }

        if (m.getWatchStatus() == WatchStatus.IZLENDI) {
            if (m.getWatchedOn() == null) {
                m.setWatchedOn(today);
            }
        } else {
            m.setWatchedOn(null);
        }
    }

    private static void reconcileSeries(Media m) {
        List<Integer> map = EpisodeMap.parse(m.getSeasonEpisodes());
        if (!map.isEmpty()) {
            m.setSeasonEpisodes(EpisodeMap.format(map));
            m.setSeasons(map.size());
            m.setEpisodesTotal(map.stream().mapToInt(Integer::intValue).sum());
        } else {
            m.setSeasonEpisodes(null);
        }

        Integer total = m.getEpisodesTotal();
        int watched = m.getWatchedEpisodeCount();
        if (total != null) {
            watched = Math.min(watched, total);
        }
        switch (m.getWatchStatus()) {
            case IZLENDI -> {
                if (total != null) {
                    watched = total;
                }
            }
            case IZLENECEK -> {
                if (watched > 0) {
                    m.setWatchStatus(WatchStatus.IZLENIYOR);   // ilerleme varsa artık izleniyordur
                }
            }
            case IZLENIYOR -> {
                if (total != null && watched >= total) {
                    m.setWatchStatus(WatchStatus.IZLENDI);     // son bölüme gelindi
                }
            }
        }
        m.setEpisodesWatched(watched);
    }
}
