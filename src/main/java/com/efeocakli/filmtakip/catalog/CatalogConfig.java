package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.config.SeansProperties;
import com.efeocakli.filmtakip.service.CategoryService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.util.List;

/**
 * Katalog entegrasyonunun bileşenleri. {@code seans.catalog.enabled=false} ile tamamen kapatılır
 * (ör. E2E testlerinde ya da çevrimdışı kullanımda); bu durumda form yalnızca elle doldurulur.
 */
@Configuration
@ConditionalOnProperty(name = "seans.catalog.enabled", havingValue = "true", matchIfMissing = true)
public class CatalogConfig {

    /** Wikimedia, istemcinin kendini tanıtmasını ister: https://meta.wikimedia.org/wiki/User-Agent_policy */
    static final String USER_AGENT = "Seans/2.0 (kisisel film ve dizi takip uygulamasi; Spring RestClient)";

    @Bean
    RestClient catalogRestClient(SeansProperties properties) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(properties.catalog().connectTimeout());
        factory.setReadTimeout(properties.catalog().readTimeout());
        return RestClient.builder()
                .requestFactory(factory)
                .defaultHeader("User-Agent", USER_AGENT)
                .defaultHeader("Accept", "application/json")
                .build();
    }

    @Bean
    TvmazeProvider tvmazeProvider(RestClient catalogRestClient, Clock clock) {
        return new TvmazeProvider(catalogRestClient.mutate().baseUrl(TvmazeProvider.DEFAULT_BASE_URL).build(), clock);
    }

    @Bean
    WikipediaFilmProvider wikipediaFilmProvider(RestClient catalogRestClient) {
        return new WikipediaFilmProvider(catalogRestClient, WikipediaFilmProvider.DEFAULT_WIKIPEDIA_URL,
                WikipediaFilmProvider.DEFAULT_TR_WIKIPEDIA_URL, WikipediaFilmProvider.DEFAULT_WIKIDATA_URL);
    }

    @Bean
    CatalogService catalogService(List<CatalogProvider> providers, CategoryService categoryService) {
        return new CatalogService(providers, categoryService);
    }
}
