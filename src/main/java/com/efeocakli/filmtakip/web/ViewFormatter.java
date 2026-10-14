package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.domain.EpisodeMap.EpisodeRef;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.util.TextFolding;
import com.efeocakli.filmtakip.util.TurkishOrdering;
import org.springframework.stereotype.Component;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Şablonlarda {@code ${@fmt.runtime(m.runtimeMinutes)}} biçiminde kullanılan Türkçe biçimlendiriciler.
 * Biçimlendirme mantığını şablondan çıkarıp test edilebilir hale getirir. Tüm çıktılar Türkçe yerel ayarlıdır;
 * sayı ile birim arasında bölünmez boşluk (U+00A0) kullanılır ki "2 sa 28 dk" satır sonunda ayrılmasın.
 */
@Component("fmt")
public class ViewFormatter {

    private static final String NBSP = " ";
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy", TurkishOrdering.TR);
    private static final DateTimeFormatter DAY_MONTH = DateTimeFormatter.ofPattern("d MMMM", TurkishOrdering.TR);
    private static final DateTimeFormatter WEEKDAY_DATE = DateTimeFormatter.ofPattern("EEEE, d MMMM", TurkishOrdering.TR);
    private static final String TVMAZE_ORIGINAL = "https://static.tvmaze.com/uploads/images/original_untouched/";
    private static final String TVMAZE_MEDIUM = "https://static.tvmaze.com/uploads/images/medium_portrait/";
    /** TVmaze'in "medium_portrait" sürümünün genişliği (piksel). */
    private static final int TVMAZE_MEDIUM_WIDTH = 210;
    /** Özgün afişlerin tipik genişliği; srcset'te tarayıcıya yaklaşık bilgi verir. */
    private static final int ORIGINAL_WIDTH = 680;

    /** 148 → "2 sa 28 dk", 90 → "1 sa 30 dk", 45 → "45 dk", 120 → "2 sa". Boş/geçersiz → "". */
    public String runtime(Integer minutes) {
        if (minutes == null || minutes <= 0) {
            return "";
        }
        int h = minutes / 60;
        int m = minutes % 60;
        if (h == 0) {
            return minutes + NBSP + "dk";
        }
        if (m == 0) {
            return h + NBSP + "sa";
        }
        return h + NBSP + "sa" + NBSP + m + NBSP + "dk";
    }

    /** Uzun süre: 24724 dk → "17 gün 4 saat"; bir günden kısaysa "5 saat 20 dk". */
    public String span(long minutes) {
        if (minutes <= 0) {
            return "0" + NBSP + "dk";
        }
        long days = minutes / (60 * 24);
        long hours = (minutes % (60 * 24)) / 60;
        long mins = minutes % 60;
        if (days > 0) {
            return hours == 0 ? days + NBSP + "gün" : days + NBSP + "gün" + NBSP + hours + NBSP + "saat";
        }
        if (hours > 0) {
            return mins == 0 ? hours + NBSP + "saat" : hours + NBSP + "saat" + NBSP + mins + NBSP + "dk";
        }
        return mins + NBSP + "dk";
    }

    /** "6 Ekim 2026" */
    public String date(LocalDate date) {
        return date == null ? "" : LONG_DATE.format(date);
    }

    /** "6 Ekim" */
    public String dayMonth(LocalDate date) {
        return date == null ? "" : DAY_MONTH.format(date);
    }

    /** "Salı, 6 Ekim" */
    public String weekdayDate(LocalDate date) {
        return date == null ? "" : WEEKDAY_DATE.format(date);
    }

    /** Göreli tarih: "bugün", "dün", "3 gün önce", yoksa "6 Ekim" (bu yıl) ya da "6 Ekim 2025". */
    public String relative(LocalDate date, LocalDate today) {
        if (date == null || today == null) {
            return "";
        }
        long days = java.time.temporal.ChronoUnit.DAYS.between(date, today);
        if (days == 0) {
            return "bugün";
        }
        if (days == 1) {
            return "dün";
        }
        if (days > 1 && days < 7) {
            return days + NBSP + "gün önce";
        }
        return date.getYear() == today.getYear() ? dayMonth(date) : date(date);
    }

    /** Ondalık ayracı virgül: 8.4 → "8,4"; null → "—". */
    public String decimal(Double value) {
        return value == null ? "—" : String.format(TurkishOrdering.TR, "%.1f", value);
    }

    /** Binlik ayracı nokta: 1234 → "1.234". */
    public String number(long value) {
        return NumberFormat.getIntegerInstance(TurkishOrdering.TR).format(value);
    }

    /** "14/26 bölüm"; toplam bilinmiyorsa "14 bölüm". */
    public String episodes(Media media) {
        if (media == null || !media.isSeries()) {
            return "";
        }
        int watched = media.getWatchedEpisodeCount();
        return media.getEpisodesTotal() == null
                ? watched + NBSP + "bölüm"
                : watched + "/" + media.getEpisodesTotal() + NBSP + "bölüm";
    }

    /** Sezon sayısı: 5 → "5 sezon". */
    public String seasons(Integer seasons) {
        return seasons == null || seasons <= 0 ? "" : seasons + NBSP + "sezon";
    }

    /** Sıradaki bölüm kodu ("S3 · B4") ya da boş. */
    public String next(Media media) {
        if (media == null || !media.isSeries()) {
            return "";
        }
        EpisodeRef next = media.getEpisodeMap().next();
        return next == null ? "" : next.code();
    }

    /**
     * Kartın tek satırlık künyesi: "2019 · Netflix". Belirsiz değerler (yıl yok, platform "Diğer") yazılmaz.
     * Dizide sezon sayısı da eklenebilir ({@code withSeasons}).
     */
    public String meta(Media media, boolean withSeasons) {
        if (media == null) {
            return "";
        }
        List<String> parts = new ArrayList<>(3);
        if (media.getReleaseYear() != null) {
            parts.add(String.valueOf(media.getReleaseYear()));
        }
        if (withSeasons && media.isSeries() && media.getSeasons() != null) {
            parts.add(seasons(media.getSeasons()));
        }
        if (media.getPlatform() != null && !media.getPlatform().isUnspecified()) {
            parts.add(media.getPlatform().getLabel());
        }
        return String.join(" · ", parts);
    }

    /**
     * Izgara kartları için küçük afiş sürümü (biliniyorsa). TVmaze afişlerinin "medium_portrait" sürümü
     * kart boyutu için yeterlidir ve yaklaşık 10 kat daha hafiftir; başka kaynaklarda adres değişmez.
     */
    public String thumb(String url) {
        if (url != null && url.startsWith(TVMAZE_ORIGINAL)) {
            return TVMAZE_MEDIUM + url.substring(TVMAZE_ORIGINAL.length());
        }
        return url;
    }

    /** Genişlik tanımlayıcılı srcset ("… 210w, … 680w"); küçük sürüm yoksa null (öznitelik yazılmaz). */
    public String srcset(String url) {
        String thumb = thumb(url);
        return thumb == null || thumb.equals(url) ? null
                : thumb + " " + TVMAZE_MEDIUM_WIDTH + "w, " + url + " " + ORIGINAL_WIDTH + "w";
    }

    /** Kart üzerindeki anlık süzme için aranabilir metin: başlık + yönetmen + oyuncular (aksansız, küçük harf). */
    public String searchText(Media media) {
        if (media == null) {
            return "";
        }
        return media.getSearchText() != null ? media.getSearchText()
                : TextFolding.fold(String.join(" ", nz(media.getTitle()), nz(media.getDirector()), nz(media.getCastMembers())));
    }

    private static String nz(String value) {
        return value == null ? "" : value;
    }

    /** Başlığın ilk harfi (afişsiz karolarda); vekil çiftleri (emoji vb.) bölünmez. */
    public String initial(String title) {
        if (title == null || title.isBlank()) {
            return "?";
        }
        String trimmed = title.strip();
        return new String(Character.toChars(trimmed.codePointAt(0))).toUpperCase(TurkishOrdering.TR);
    }

    /**
     * Kütüphane adresi: geçerli süzgeçler korunur, yalnızca dolu olanlar yazılır, sayfa değiştirilir
     * (sayfalama bağlantıları için). Varsayılan değerler (sıralama "Yeni eklenen", görünüm "Afişler", 1. sayfa) yazılmaz.
     */
    public String libraryUrl(com.efeocakli.filmtakip.dto.LibraryFilter f, int page) {
        org.springframework.web.util.UriComponentsBuilder b =
                org.springframework.web.util.UriComponentsBuilder.fromPath("/media");
        if (f.getType() != null) {
            b.queryParam("type", f.getType().name());
        }
        if (f.getStatus() != null) {
            b.queryParam("status", f.getStatus().name());
        }
        if (f.getCategory() != null) {
            b.queryParam("category", f.getCategory());
        }
        if (f.getPlatform() != null) {
            b.queryParam("platform", f.getPlatform().name());
        }
        if (f.isFav()) {
            b.queryParam("fav", "true");
        }
        if (f.getQ() != null) {
            b.queryParam("q", f.getQ());
        }
        if (f.getSort() != null && f.getSort() != com.efeocakli.filmtakip.dto.LibrarySort.YENI) {
            b.queryParam("sort", f.getSort().name());
        }
        if (f.getView() != null && f.getView() != com.efeocakli.filmtakip.dto.LibraryView.GRID) {
            b.queryParam("view", f.getView().name());
        }
        if (page > 1) {
            b.queryParam("page", page);
        }
        return b.encode().build().toUriString();
    }

    /** "Keanu Reeves, Michael Nyqvist" → liste (detay sayfasındaki oyuncu satırları). */
    public List<String> names(String csv) {
        if (csv == null || csv.isBlank()) {
            return List.of();
        }
        return java.util.Arrays.stream(csv.split(",")).map(String::strip).filter(s -> !s.isEmpty()).toList();
    }
}
