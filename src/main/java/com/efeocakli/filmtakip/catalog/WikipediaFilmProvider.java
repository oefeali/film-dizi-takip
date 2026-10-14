package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Filmler için Wikipedia + Wikidata — anahtarsız.
 * <ul>
 *   <li>Arama: İngilizce Wikipedia'da "&lt;sorgu&gt; film" araması; yalnızca açıklaması film olan sayfalar.</li>
 *   <li>Ayrıntı: Wikidata öğesinden yönetmen (P57), oyuncular (P161), süre (P2047), yayın tarihi (P577), türler (P136);
 *       afiş İngilizce Wikipedia'dan; özet varsa <b>Türkçe</b> Wikipedia'dan, yoksa İngilizce.</li>
 * </ul>
 * Afişler çoğunlukla "adil kullanım" kapsamındaki düşük çözünürlüklü görsellerdir; uygulama onları yalnızca
 * kişisel kütüphanede bağlantıyla gösterir (kopyalamaz) ve kaynağı alt bilgide belirtir.
 */
public class WikipediaFilmProvider implements CatalogProvider {

    public static final String DEFAULT_WIKIPEDIA_URL = "https://en.wikipedia.org";
    public static final String DEFAULT_TR_WIKIPEDIA_URL = "https://tr.wikipedia.org";
    public static final String DEFAULT_WIKIDATA_URL = "https://www.wikidata.org";

    private static final Pattern YEAR = Pattern.compile("\\b(18[89]\\d|19\\d\\d|20\\d\\d)\\b");
    private static final Pattern DIRECTOR = Pattern.compile("film (?:directed )?by (.+)$");
    private static final String MINUTE = "Q7727";
    private static final String HOUR = "Q25235";

    private final RestClient http;
    private final String wikipediaUrl;
    private final String trWikipediaUrl;
    private final String wikidataUrl;

    public WikipediaFilmProvider(RestClient http, String wikipediaUrl, String trWikipediaUrl, String wikidataUrl) {
        this.http = http;
        this.wikipediaUrl = wikipediaUrl;
        this.trWikipediaUrl = trWikipediaUrl;
        this.wikidataUrl = wikidataUrl;
    }

    @Override
    public MediaType type() {
        return MediaType.FILM;
    }

    @Override
    public String prefix() {
        return "wikidata";
    }

    @Override
    public List<CatalogHit> search(String query, int limit) {
        String url = wikipediaUrl + "/w/api.php?action=query&format=json&formatversion=2&generator=search"
                + "&gsrnamespace=0&gsrlimit=15&gsrsearch=" + encode(query + " film")
                + "&prop=pageimages%7Cdescription%7Cpageprops&piprop=thumbnail&pithumbsize=300&pilicense=any"
                + "&ppprop=wikibase_item";
        JsonNode pages = http.get().uri(java.net.URI.create(url)).retrieve().body(JsonNode.class)
                .path("query").path("pages");

        List<JsonNode> sorted = new ArrayList<>();
        pages.forEach(sorted::add);
        sorted.sort(java.util.Comparator.comparingInt(p -> p.path("index").asInt(Integer.MAX_VALUE)));

        List<CatalogHit> hits = new ArrayList<>();
        for (JsonNode page : sorted) {
            String description = page.path("description").asString("");
            String qid = page.path("pageprops").path("wikibase_item").asString("");
            if (qid.isBlank() || !isFilm(description)) {
                continue;
            }
            hits.add(new CatalogHit(
                    prefix() + ":" + qid,
                    MediaType.FILM,
                    CatalogText.filmTitle(page.path("title").asString("")),
                    year(description),
                    subtitle(description),
                    CatalogText.cleanUrl(page.path("thumbnail").path("source").asString(null))));
            if (hits.size() >= limit) {
                break;
            }
        }
        return hits;
    }

    @Override
    public CatalogDetails details(String qid) {
        if (!qid.matches("Q\\d+")) {
            throw new CatalogUnavailableException("Geçersiz Wikidata kimliği: " + qid);
        }
        JsonNode entity = http.get()
                .uri(java.net.URI.create(wikidataUrl + "/w/api.php?action=wbgetentities&format=json&ids=" + qid
                        + "&props=claims%7Csitelinks%7Clabels&languages=en%7Ctr&sitefilter=enwiki%7Ctrwiki"))
                .retrieve().body(JsonNode.class)
                .path("entities").path(qid);
        if (entity.isMissingNode() || entity.has("missing")) {
            throw new CatalogUnavailableException("Wikidata öğesi bulunamadı: " + qid);
        }
        JsonNode claims = entity.path("claims");

        List<String> directorIds = itemIds(claims.path("P57"), 2);
        List<String> castIds = itemIds(claims.path("P161"), 4);
        List<String> genreIds = itemIds(claims.path("P136"), 12);
        Set<String> all = new LinkedHashSet<>();
        all.addAll(directorIds);
        all.addAll(castIds);
        all.addAll(genreIds);
        Map<String, String> labels = labels(all);

        String enTitle = entity.path("sitelinks").path("enwiki").path("title").asString(null);
        String trTitle = entity.path("sitelinks").path("trwiki").path("title").asString(null);
        String title = enTitle != null ? CatalogText.filmTitle(enTitle)
                : entity.path("labels").path("en").path("value").asString(qid);

        List<String> genres = genreIds.stream().map(labels::get).filter(java.util.Objects::nonNull).toList();
        String description = summary(trTitle, trWikipediaUrl);
        if (description == null) {
            description = summary(enTitle, wikipediaUrl);
        }

        return new CatalogDetails(
                prefix() + ":" + qid,
                MediaType.FILM,
                title,
                earliestYear(claims.path("P577")),
                runtime(claims.path("P2047")),
                join(directorIds, labels),
                join(castIds, labels),
                description,
                poster(enTitle),
                null,
                null, null, null,
                Platform.DIGER,
                genres,
                null,
                "Wikipedia · Wikidata");
    }

    // ───────────────────────── Wikidata yardımcıları ─────────────────────────

    private static List<String> itemIds(JsonNode statements, int limit) {
        List<String> ids = new ArrayList<>();
        for (JsonNode statement : statements) {
            if ("deprecated".equals(statement.path("rank").asString(""))) {
                continue;
            }
            String id = statement.path("mainsnak").path("datavalue").path("value").path("id").asString(null);
            if (id != null && !ids.contains(id)) {
                ids.add(id);
            }
            if (ids.size() >= limit) {
                break;
            }
        }
        return ids;
    }

    /** Öğe etiketleri: önce Türkçe, yoksa İngilizce. Tek istekte en fazla 50 öğe. */
    private Map<String, String> labels(Set<String> ids) {
        Map<String, String> result = new LinkedHashMap<>();
        if (ids.isEmpty()) {
            return result;
        }
        String joined = String.join("%7C", ids.stream().limit(50).toList());
        JsonNode entities = http.get()
                .uri(java.net.URI.create(wikidataUrl + "/w/api.php?action=wbgetentities&format=json&ids=" + joined
                        + "&props=labels&languages=tr%7Cen"))
                .retrieve().body(JsonNode.class)
                .path("entities");
        for (String id : ids) {
            JsonNode l = entities.path(id).path("labels");
            String label = l.path("tr").path("value").asString(null);
            if (label == null) {
                label = l.path("en").path("value").asString(null);
            }
            if (label != null) {
                result.put(id, label);
            }
        }
        return result;
    }

    private static Integer earliestYear(JsonNode statements) {
        Integer earliest = null;
        for (JsonNode statement : statements) {
            String time = statement.path("mainsnak").path("datavalue").path("value").path("time").asString("");
            if (time.length() >= 5) {
                try {
                    int y = Integer.parseInt(time.substring(1, 5));
                    earliest = earliest == null ? y : Math.min(earliest, y);
                } catch (NumberFormatException ignored) {
                    // biçimsiz tarih: atlanır
                }
            }
        }
        return earliest;
    }

    /** Süre: birim dakika ya da saat; makul aralık dışındaysa {@code null}. */
    private static Integer runtime(JsonNode statements) {
        for (JsonNode statement : statements) {
            JsonNode value = statement.path("mainsnak").path("datavalue").path("value");
            String amount = value.path("amount").asString("");
            String unit = value.path("unit").asString("");
            try {
                double n = Double.parseDouble(amount.replace("+", ""));
                int minutes = (int) Math.round(unit.endsWith(HOUR) ? n * 60 : unit.endsWith(MINUTE) ? n : -1);
                if (minutes >= 1 && minutes <= 1500) {
                    return minutes;
                }
            } catch (NumberFormatException ignored) {
                // sayı değil: sonraki ifadeye bak
            }
        }
        return null;
    }

    private static String join(List<String> ids, Map<String, String> labels) {
        List<String> names = ids.stream().map(labels::get).filter(java.util.Objects::nonNull).toList();
        return names.isEmpty() ? null : String.join(", ", names);
    }

    // ───────────────────────── Wikipedia yardımcıları ─────────────────────────

    /** Sayfa özeti (ilk paragraf); sayfa yoksa ya da istek başarısızsa {@code null}. */
    private String summary(String pageTitle, String baseUrl) {
        if (pageTitle == null) {
            return null;
        }
        try {
            JsonNode page = http.get()
                    .uri(java.net.URI.create(baseUrl + "/api/rest_v1/page/summary/" + encodePath(pageTitle)))
                    .retrieve().body(JsonNode.class);
            return CatalogText.plain(page.path("extract").asString(null), 1000);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    /** İngilizce Wikipedia sayfasının ana görseli (film sayfalarında afiş); yoksa {@code null}. */
    private String poster(String enTitle) {
        if (enTitle == null) {
            return null;
        }
        try {
            JsonNode pages = http.get()
                    .uri(java.net.URI.create(wikipediaUrl + "/w/api.php?action=query&format=json&formatversion=2"
                            + "&prop=pageimages&piprop=original&pilicense=any&titles=" + encode(enTitle)))
                    .retrieve().body(JsonNode.class)
                    .path("query").path("pages");
            for (JsonNode page : pages) {
                String url = page.path("original").path("source").asString(null);
                if (url != null) {
                    return CatalogText.cleanUrl(url);
                }
            }
            return null;
        } catch (RuntimeException ex) {
            return null;
        }
    }

    /**
     * Film sayfası açıklamaları kalıplıdır: "2010 film by Christopher Nolan", "1999 American science fiction film",
     * "2006 Japanese anime film". Yıl ile başlayıp tekil "film" sözcüğünü içerenler kabul edilir; albüm, dizi,
     * seri, karakter ve kurum sayfaları ("Selection of films…") elenir.
     */
    static boolean isFilm(String description) {
        String d = CatalogText.lower(description).strip();
        return FILM_DESCRIPTION.matcher(d).find()
                && !d.contains("soundtrack") && !d.contains("album") && !d.contains("series")
                && !d.contains("franchise") && !d.contains("character") && !d.contains("festival");
    }

    private static final Pattern FILM_DESCRIPTION = Pattern.compile("^(?:\\d{4}|\\d{4}s)\\b.*\\bfilm\\b");

    private static Integer year(String description) {
        Matcher m = YEAR.matcher(description == null ? "" : description);
        return m.find() ? Integer.valueOf(m.group(1)) : null;
    }

    /** Sonuç satırının alt bilgisi Türkçe: "Yön. Christopher Nolan" ya da yalnızca "Film". */
    private static String subtitle(String description) {
        Matcher m = DIRECTOR.matcher(description == null ? "" : description);
        return m.find() ? "Yön. " + m.group(1).strip() : "Film";
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static String encodePath(String title) {
        return URLEncoder.encode(title.replace(' ', '_'), StandardCharsets.UTF_8).replace("+", "%20");
    }
}
