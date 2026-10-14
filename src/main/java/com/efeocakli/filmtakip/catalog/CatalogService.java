package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.exception.InvalidInputException;
import com.efeocakli.filmtakip.service.CategoryService;
import com.efeocakli.filmtakip.util.TextFolding;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * "Katalogdan ekle": harici kaynaklarda arar, seçilen yapımın ayrıntılarını formu dolduracak biçimde döner.
 * Kaynak hataları {@link CatalogUnavailableException}'a çevrilir; arayüz bu durumda elle doldurmaya izin verir.
 */
public class CatalogService {

    private static final Logger log = LoggerFactory.getLogger(CatalogService.class);
    private static final int MIN_QUERY = 2;
    private static final int MAX_QUERY = 100;

    /** Kaynak tür adındaki anahtar sözcük → kütüphanedeki tür adı (katlanmış). İlk eşleşen kazanır. */
    private static final List<Map.Entry<String, String>> GENRE_KEYWORDS = List.of(
            Map.entry("science fiction", "bilim kurgu"),
            Map.entry("science-fiction", "bilim kurgu"),
            Map.entry("bilimkurgu", "bilim kurgu"),
            Map.entry("bilim kurgu", "bilim kurgu"),
            Map.entry("fantasy", "fantastik"),
            Map.entry("fantastik", "fantastik"),
            Map.entry("horror", "korku"),
            Map.entry("korku", "korku"),
            Map.entry("thriller", "gerilim"),
            Map.entry("gerilim", "gerilim"),
            Map.entry("crime", "suc"),
            Map.entry("suc", "suc"),
            Map.entry("action", "aksiyon"),
            Map.entry("aksiyon", "aksiyon"),
            Map.entry("comedy", "komedi"),
            Map.entry("komedi", "komedi"),
            Map.entry("drama", "drama"),
            Map.entry("dram", "drama"));

    private final List<CatalogProvider> providers;
    private final CategoryService categoryService;

    public CatalogService(List<CatalogProvider> providers, CategoryService categoryService) {
        this.providers = List.copyOf(providers);
        this.categoryService = categoryService;
    }

    public List<CatalogHit> search(String query, MediaType type, int limit) {
        String q = query == null ? "" : query.strip();
        if (q.length() < MIN_QUERY) {
            return List.of();
        }
        if (q.length() > MAX_QUERY) {
            throw new InvalidInputException("Arama en fazla 100 karakter olabilir.");
        }
        CatalogProvider provider = providerFor(type);
        try {
            return provider.search(q, limit);
        } catch (RestClientException | IllegalStateException ex) {
            log.warn("Katalog araması başarısız ({}): {}", provider.prefix(), ex.getMessage());
            throw new CatalogUnavailableException("Katalog şu an yanıt vermiyor. Bilgileri elle doldurabilirsin.", ex);
        }
    }

    /** @param ref "tvmaze:169" ya da "wikidata:Q25188" */
    public CatalogDetails details(String ref) {
        int colon = ref == null ? -1 : ref.indexOf(':');
        if (colon <= 0 || colon == ref.length() - 1) {
            throw new InvalidInputException("Katalog kimliği geçersiz.");
        }
        String prefix = ref.substring(0, colon);
        String id = ref.substring(colon + 1);
        CatalogProvider provider = providers.stream().filter(p -> p.prefix().equals(prefix)).findFirst()
                .orElseThrow(() -> new InvalidInputException("Bilinmeyen katalog: " + prefix));
        try {
            CatalogDetails details = provider.details(id);
            return details.withCategoryHint(categoryHint(details.genres()).orElse(null));
        } catch (RestClientException | IllegalStateException ex) {
            log.warn("Katalog ayrıntısı alınamadı ({}): {}", ref, ex.getMessage());
            throw new CatalogUnavailableException("Katalog şu an yanıt vermiyor. Bilgileri elle doldurabilirsin.", ex);
        }
    }

    /** Kaynaktaki türlerden kütüphanedeki en uygun türün adı. */
    Optional<String> categoryHint(List<String> genres) {
        List<Category> categories = categoryService.findAll();
        for (String genre : genres) {
            String g = TextFolding.fold(genre);
            for (Map.Entry<String, String> keyword : GENRE_KEYWORDS) {
                if (g.contains(keyword.getKey())) {
                    Optional<String> match = categories.stream()
                            .map(Category::getName)
                            .filter(name -> TextFolding.fold(name).equals(keyword.getValue()))
                            .findFirst();
                    if (match.isPresent()) {
                        return match;
                    }
                }
            }
            Optional<String> direct = categories.stream().map(Category::getName)
                    .filter(name -> !TextFolding.fold(name).isEmpty() && g.contains(TextFolding.fold(name)))
                    .findFirst();
            if (direct.isPresent()) {
                return direct;
            }
        }
        return Optional.empty();
    }

    private CatalogProvider providerFor(MediaType type) {
        MediaType wanted = type == null ? MediaType.DIZI : type;
        return providers.stream().filter(p -> p.type() == wanted).findFirst()
                .orElseThrow(() -> new InvalidInputException("Bu biçim için katalog yok."));
    }
}
