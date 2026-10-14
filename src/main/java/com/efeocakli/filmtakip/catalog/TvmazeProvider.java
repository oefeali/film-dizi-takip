package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Diziler için TVmaze (https://www.tvmaze.com/api) — anahtarsız, CC BY-SA lisanslı.
 * <ul>
 *   <li>Arama: {@code GET /search/shows?q=}</li>
 *   <li>Ayrıntı: {@code GET /shows/{id}?embed[]=episodes&embed[]=cast&embed[]=crew} ve {@code GET /shows/{id}/images}</li>
 * </ul>
 * Sezon haritası yalnızca <b>yayınlanmış</b> normal bölümlerden çıkarılır (duyurulmuş ama yayınlanmamış sezonlar sayılmaz).
 */
public class TvmazeProvider implements CatalogProvider {

    public static final String DEFAULT_BASE_URL = "https://api.tvmaze.com";

    private final RestClient http;
    private final Clock clock;

    public TvmazeProvider(RestClient http, Clock clock) {
        this.http = http;
        this.clock = clock;
    }

    @Override
    public MediaType type() {
        return MediaType.DIZI;
    }

    @Override
    public String prefix() {
        return "tvmaze";
    }

    @Override
    public List<CatalogHit> search(String query, int limit) {
        JsonNode results = http.get()
                .uri(b -> b.path("/search/shows").queryParam("q", query).build())
                .retrieve()
                .body(JsonNode.class);
        List<CatalogHit> hits = new ArrayList<>();
        if (results == null) {
            return hits;
        }
        for (JsonNode result : results) {
            JsonNode show = result.path("show");
            if (!show.has("id")) {
                continue;
            }
            hits.add(new CatalogHit(
                    prefix() + ":" + show.path("id").asLong(),
                    MediaType.DIZI,
                    show.path("name").asString(""),
                    year(show.path("premiered").asString(null)),
                    channelName(show),
                    https(show.path("image").path("medium").asString(null))));
            if (hits.size() >= limit) {
                break;
            }
        }
        return hits;
    }

    @Override
    public CatalogDetails details(String id) {
        JsonNode show = http.get()
                .uri(b -> b.path("/shows/{id}")
                        .queryParam("embed[]", "episodes")
                        .queryParam("embed[]", "cast")
                        .queryParam("embed[]", "crew")
                        .build(id))
                .retrieve()
                .body(JsonNode.class);
        if (show == null || !show.has("id")) {
            throw new CatalogUnavailableException("TVmaze yanıtı okunamadı.");
        }
        JsonNode embedded = show.path("_embedded");

        List<Integer> seasons = seasonMap(embedded.path("episodes"), LocalDate.now(clock));
        int total = seasons.stream().mapToInt(Integer::intValue).sum();

        Integer runtime = positive(show.path("averageRuntime").asInt(0));
        if (runtime == null) {
            runtime = positive(show.path("runtime").asInt(0));
        }

        List<String> genres = new ArrayList<>();
        for (JsonNode g : show.path("genres")) {
            genres.add(g.asString(""));
        }

        return new CatalogDetails(
                prefix() + ":" + show.path("id").asLong(),
                MediaType.DIZI,
                show.path("name").asString(""),
                year(show.path("premiered").asString(null)),
                runtime,
                names(embedded.path("crew"), "Creator", 2),
                castNames(embedded.path("cast"), 4),
                CatalogText.plain(show.path("summary").asString(null), 1000),
                https(show.path("image").path("original").asString(null)),
                backdrop(id),
                seasons.isEmpty() ? null : seasons.size(),
                seasons.isEmpty() ? null : total,
                seasons.isEmpty() ? null : String.join(",", seasons.stream().map(String::valueOf).toList()),
                platform(channelName(show)),
                genres,
                null,
                "TVmaze");
    }

    /** Ana arka plan görseli (yoksa ilk arka plan); bulunamazsa {@code null}. Bu ek istek başarısız olsa da ayrıntı döner. */
    private String backdrop(String id) {
        try {
            JsonNode images = http.get().uri("/shows/{id}/images", id).retrieve().body(JsonNode.class);
            String fallback = null;
            if (images != null) {
                for (JsonNode image : images) {
                    if (!"background".equals(image.path("type").asString(""))) {
                        continue;
                    }
                    String url = https(image.path("resolutions").path("original").path("url").asString(null));
                    if (image.path("main").asBoolean(false)) {
                        return url;
                    }
                    if (fallback == null) {
                        fallback = url;
                    }
                }
            }
            return fallback;
        } catch (RuntimeException ex) {
            return null;
        }
    }

    /** Yayınlanmış normal bölümlerden sezon → bölüm sayısı haritası (1. sezondan başlayarak, boş sezonlar atlanır). */
    static List<Integer> seasonMap(JsonNode episodes, LocalDate today) {
        Map<Integer, Integer> counts = new TreeMap<>();
        for (JsonNode e : episodes) {
            int season = e.path("season").asInt(0);
            String airdate = e.path("airdate").asString("");
            boolean regular = "regular".equals(e.path("type").asString("regular"));
            if (season < 1 || !regular || airdate.isBlank() || LocalDate.parse(airdate).isAfter(today)) {
                continue;
            }
            counts.merge(season, 1, Integer::sum);
        }
        return new ArrayList<>(counts.values());
    }

    private static String channelName(JsonNode show) {
        String network = show.path("network").path("name").asString(null);
        return network != null ? network : show.path("webChannel").path("name").asString(null);
    }

    /** Yayın kanalından Türkiye'deki platform tahmini; emin olunamazsa "Diğer". */
    static Platform platform(String channel) {
        if (channel == null) {
            return Platform.DIGER;
        }
        String c = channel.toLowerCase(java.util.Locale.ROOT);
        if (c.contains("netflix")) {
            return Platform.NETFLIX;
        }
        if (c.contains("hbo") || c.equals("max") || c.contains("cinemax")) {
            return Platform.HBO_MAX;
        }
        if (c.contains("apple")) {
            return Platform.APPLE_TV;
        }
        if (c.contains("disney") || c.equals("fx") || c.equals("fxx") || c.contains("hulu") || c.equals("abc")
                || c.equals("star+")) {
            return Platform.DISNEY_PLUS;
        }
        if (c.contains("prime") || c.contains("amazon")) {
            return Platform.PRIME_VIDEO;
        }
        if (c.contains("exxen")) {
            return Platform.EXXEN;
        }
        if (c.contains("gain")) {
            return Platform.GAIN;
        }
        if (c.contains("tabii")) {
            return Platform.TABII;
        }
        return Platform.DIGER;
    }

    private static String names(JsonNode crew, String role, int limit) {
        List<String> names = new ArrayList<>();
        for (JsonNode member : crew) {
            if (role.equals(member.path("type").asString("")) && names.size() < limit) {
                names.add(member.path("person").path("name").asString(""));
            }
        }
        return names.isEmpty() ? null : String.join(", ", names);
    }

    private static String castNames(JsonNode cast, int limit) {
        List<String> names = new ArrayList<>();
        for (JsonNode member : cast) {
            String name = member.path("person").path("name").asString("");
            if (!name.isBlank() && !names.contains(name)) {
                names.add(name);
            }
            if (names.size() >= limit) {
                break;
            }
        }
        return names.isEmpty() ? null : String.join(", ", names);
    }

    private static Integer year(String date) {
        return date != null && date.length() >= 4 ? Integer.valueOf(date.substring(0, 4)) : null;
    }

    private static Integer positive(int value) {
        return value > 0 ? value : null;
    }

    private static String https(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.startsWith("http://") ? "https://" + url.substring(7) : url;
    }
}
