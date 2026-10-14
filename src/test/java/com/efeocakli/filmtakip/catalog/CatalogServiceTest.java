package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.exception.InvalidInputException;
import com.efeocakli.filmtakip.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("CatalogService — kaynak seçimi, tür önerisi ve hata çevirisi")
class CatalogServiceTest {

    private final CatalogProvider series = mock(CatalogProvider.class);
    private final CatalogProvider films = mock(CatalogProvider.class);
    private final CategoryService categories = mock(CategoryService.class);
    private CatalogService service;

    @BeforeEach
    void setUp() {
        when(series.type()).thenReturn(MediaType.DIZI);
        when(series.prefix()).thenReturn("tvmaze");
        when(films.type()).thenReturn(MediaType.FILM);
        when(films.prefix()).thenReturn("wikidata");
        when(categories.findAll()).thenReturn(List.of(
                new Category("Bilim Kurgu", null), new Category("Suç", null), new Category("Drama", null)));
        service = new CatalogService(List.of(series, films), categories);
    }

    private static CatalogDetails details(List<String> genres) {
        return new CatalogDetails("tvmaze:1", MediaType.DIZI, "X", null, null, null, null, null, null, null,
                null, null, null, null, genres, null, "TVmaze");
    }

    @Test
    @DisplayName("Biçime göre doğru kaynak sorgulanır; kısa sorgu hiç gönderilmez")
    void routesByType() {
        CatalogHit hit = new CatalogHit("wikidata:Q1", MediaType.FILM, "Inception", 2010, null, null);
        when(films.search("Inception", 8)).thenReturn(List.of(hit));

        assertThat(service.search("  Inception ", MediaType.FILM, 8)).containsExactly(hit);
        assertThat(service.search("I", MediaType.DIZI, 8)).isEmpty();
        verify(series, never()).search(anyString(), anyInt());
    }

    @Test
    @DisplayName("Çok uzun sorgu ve geçersiz katalog kimliği reddedilir")
    void validatesInput() {
        assertThatThrownBy(() -> service.search("x".repeat(101), MediaType.FILM, 8)).isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> service.details("tvmaze")).isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> service.details("tvmaze:")).isInstanceOf(InvalidInputException.class);
        assertThatThrownBy(() -> service.details("imdb:tt1")).isInstanceOf(InvalidInputException.class);
    }

    @Test
    @DisplayName("Ağ hatası 'katalog kullanılamıyor' olarak çevrilir")
    void translatesNetworkErrors() {
        when(series.search(anyString(), anyInt())).thenThrow(new ResourceAccessException("zaman aşımı"));
        when(series.details(anyString())).thenThrow(new ResourceAccessException("zaman aşımı"));

        assertThatThrownBy(() -> service.search("Dark", MediaType.DIZI, 8)).isInstanceOf(CatalogUnavailableException.class);
        assertThatThrownBy(() -> service.details("tvmaze:1")).isInstanceOf(CatalogUnavailableException.class);
    }

    @Test
    @DisplayName("Kaynaktaki türden kütüphanedeki tür önerilir (İngilizce ya da Türkçe)")
    void suggestsCategory() {
        when(series.details("1")).thenReturn(details(List.of("Mystery", "Science-Fiction")));
        assertThat(service.details("tvmaze:1").categoryHint()).isEqualTo("Bilim Kurgu");

        assertThat(service.categoryHint(List.of("Crime"))).contains("Suç");
        assertThat(service.categoryHint(List.of("dram filmi"))).contains("Drama");
        assertThat(service.categoryHint(List.of("Western"))).isEmpty();
    }
}
