package com.efeocakli.filmtakip.api;

import com.efeocakli.filmtakip.catalog.CatalogDetails;
import com.efeocakli.filmtakip.catalog.CatalogHit;
import com.efeocakli.filmtakip.catalog.CatalogService;
import com.efeocakli.filmtakip.catalog.CatalogUnavailableException;
import com.efeocakli.filmtakip.enums.MediaType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * "Katalogdan ekle" uç noktaları: diziler TVmaze'de, filmler Wikipedia/Wikidata'da aranır.
 * Katalog kapalıysa ({@code seans.catalog.enabled=false}) bu denetleyici hiç yüklenmez (404).
 */
@RestController
@RequestMapping(path = "/api/catalog", produces = APPLICATION_JSON_VALUE)
@ConditionalOnProperty(name = "seans.catalog.enabled", havingValue = "true", matchIfMissing = true)
@Tag(name = "Katalog", description = "Harici kaynaklarda arama ve formu önceden doldurma")
public class CatalogApiController {

    private static final int LIMIT = 8;

    private final CatalogService catalogService;

    public CatalogApiController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Operation(summary = "Katalogda ara", description = "type=DIZI → TVmaze, type=FILM → Wikipedia. En az 2 karakter.")
    @GetMapping("/search")
    public List<CatalogHit> search(@RequestParam("q") String q,
                                   @RequestParam(name = "type", defaultValue = "DIZI") MediaType type) {
        return catalogService.search(q, type, LIMIT);
    }

    @Operation(summary = "Katalog ayrıntısı", description = "ref: tvmaze:169 ya da wikidata:Q25188")
    @GetMapping("/details")
    public CatalogDetails details(@RequestParam("ref") String ref) {
        return catalogService.details(ref);
    }

    @ExceptionHandler(CatalogUnavailableException.class)
    public ProblemDetail unavailable(CatalogUnavailableException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        pd.setTitle("Katalog kullanılamıyor");
        pd.setProperty("code", "CATALOG_UNAVAILABLE");
        return pd;
    }
}
