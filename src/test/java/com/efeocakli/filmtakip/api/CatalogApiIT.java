package com.efeocakli.filmtakip.api;

import com.efeocakli.filmtakip.IntegrationTest;
import com.efeocakli.filmtakip.catalog.CatalogDetails;
import com.efeocakli.filmtakip.catalog.CatalogHit;
import com.efeocakli.filmtakip.catalog.CatalogService;
import com.efeocakli.filmtakip.catalog.CatalogUnavailableException;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.exception.InvalidInputException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Katalog uç noktaları: dış servis yerine sahte {@link CatalogService} (ağsız, belirlenimci). */
@TestPropertySource(properties = "seans.catalog.enabled=true")
@DisplayName("Katalog API'si — arama, ayrıntı, kaynak erişilemezken davranış")
class CatalogApiIT extends IntegrationTest {

    @MockitoBean
    private CatalogService catalogService;

    @Test
    @DisplayName("Arama sonuçları JSON olarak döner")
    void search() throws Exception {
        when(catalogService.search(eq("Severance"), eq(MediaType.DIZI), anyInt())).thenReturn(List.of(
                new CatalogHit("tvmaze:44933", MediaType.DIZI, "Severance", 2022, "Apple TV+", null)));
        mvc.perform(get("/api/catalog/search").param("q", "Severance").param("type", "DIZI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ref").value("tvmaze:44933"))
                .andExpect(jsonPath("$[0].year").value(2022));
    }

    @Test
    @DisplayName("Ayrıntı formu dolduracak alanları ve tür önerisini taşır")
    void details() throws Exception {
        when(catalogService.details("tvmaze:44933")).thenReturn(new CatalogDetails("tvmaze:44933", MediaType.DIZI,
                "Severance", 2022, 49, "Dan Erickson", "Adam Scott", "Özet", null, null, 2, 19, "9,10",
                Platform.APPLE_TV, List.of("Drama"), "Drama", "TVmaze"));
        mvc.perform(get("/api/catalog/details").param("ref", "tvmaze:44933"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seasonEpisodes").value("9,10"))
                .andExpect(jsonPath("$.platform").value("APPLE_TV"))
                .andExpect(jsonPath("$.categoryHint").value("Drama"));
    }

    @Test
    @DisplayName("Kaynak yanıt vermiyorsa 503 CATALOG_UNAVAILABLE; geçersiz kimlik 422")
    void errors() throws Exception {
        when(catalogService.search(anyString(), eq(MediaType.FILM), anyInt()))
                .thenThrow(new CatalogUnavailableException("Katalog şu an yanıt vermiyor."));
        mvc.perform(get("/api/catalog/search").param("q", "Inception").param("type", "FILM"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("CATALOG_UNAVAILABLE"));

        when(catalogService.details("x")).thenThrow(new InvalidInputException("Katalog kimliği geçersiz."));
        mvc.perform(get("/api/catalog/details").param("ref", "x"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("INVALID_INPUT"));
    }
}
