package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("TvmazeProvider — TVmaze yanıtlarının eşlenmesi (ağsız, sahte sunucu)")
class TvmazeProviderTest {

    private static final String BASE = "https://api.tvmaze.com";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-10-14T12:00:00Z"), ZoneId.of("Europe/Istanbul"));

    private MockRestServiceServer server;
    private TvmazeProvider provider;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        server = MockRestServiceServer.bindTo(builder).build();
        provider = new TvmazeProvider(builder.build(), CLOCK);
    }

    @Test
    @DisplayName("Arama sonuçları dizi olarak, https afişle ve yayın kanalıyla döner")
    void search() {
        server.expect(requestTo(startsWith(BASE + "/search/shows?q=Severance")))
                .andRespond(withSuccess("""
                        [
                          {"score": 0.9, "show": {"id": 44933, "name": "Severance", "premiered": "2022-02-18",
                            "webChannel": {"name": "Apple TV+"},
                            "image": {"medium": "http://static.tvmaze.com/m.jpg"}}},
                          {"score": 0.1, "show": {"name": "kimliksiz"}},
                          {"score": 0.1, "show": {"id": 2, "name": "İkinci", "network": {"name": "HBO"}}}
                        ]""", APPLICATION_JSON));

        List<CatalogHit> hits = provider.search("Severance", 5);

        assertThat(hits).hasSize(2);
        assertThat(hits.get(0)).isEqualTo(new CatalogHit("tvmaze:44933", MediaType.DIZI, "Severance", 2022,
                "Apple TV+", "https://static.tvmaze.com/m.jpg"));
        assertThat(hits.get(1).year()).isNull();
        server.verify();
    }

    @Test
    @DisplayName("Ayrıntı: yalnızca yayınlanmış normal bölümlerden sezon haritası, künye ve ana arka plan")
    void details() {
        server.expect(requestTo(startsWith(BASE + "/shows/44933?embed")))
                .andRespond(withSuccess("""
                        {"id": 44933, "name": "Severance", "premiered": "2022-02-18", "averageRuntime": 49,
                         "genres": ["Drama", "Science-Fiction"],
                         "summary": "<p>Mark leads a team.</p>",
                         "webChannel": {"name": "Apple TV+"},
                         "image": {"original": "https://static.tvmaze.com/o.jpg"},
                         "_embedded": {
                           "episodes": [
                             {"season": 1, "airdate": "2022-02-18", "type": "regular"},
                             {"season": 1, "airdate": "2022-02-25", "type": "regular"},
                             {"season": 1, "airdate": "2022-03-01", "type": "significant_special"},
                             {"season": 2, "airdate": "2025-01-17", "type": "regular"},
                             {"season": 2, "airdate": "2027-01-01", "type": "regular"},
                             {"season": 0, "airdate": "2022-01-01", "type": "regular"}
                           ],
                           "cast": [{"person": {"name": "Adam Scott"}}, {"person": {"name": "Adam Scott"}},
                                    {"person": {"name": "Britt Lower"}}],
                           "crew": [{"type": "Creator", "person": {"name": "Dan Erickson"}},
                                    {"type": "Producer", "person": {"name": "Ben Stiller"}}]
                         }}""", APPLICATION_JSON));
        server.expect(requestTo(BASE + "/shows/44933/images"))
                .andRespond(withSuccess("""
                        [{"type": "poster", "main": true, "resolutions": {"original": {"url": "https://x/p.jpg"}}},
                         {"type": "background", "main": false, "resolutions": {"original": {"url": "https://x/b1.jpg"}}},
                         {"type": "background", "main": true, "resolutions": {"original": {"url": "https://x/b2.jpg"}}}]""",
                        APPLICATION_JSON));

        CatalogDetails d = provider.details("44933");

        assertThat(d.ref()).isEqualTo("tvmaze:44933");
        assertThat(d.seasonEpisodes()).isEqualTo("2,1");
        assertThat(d.seasons()).isEqualTo(2);
        assertThat(d.episodesTotal()).isEqualTo(3);
        assertThat(d.runtimeMinutes()).isEqualTo(49);
        assertThat(d.director()).isEqualTo("Dan Erickson");
        assertThat(d.castMembers()).isEqualTo("Adam Scott, Britt Lower");
        assertThat(d.description()).isEqualTo("Mark leads a team.");
        assertThat(d.backdropUrl()).isEqualTo("https://x/b2.jpg");
        assertThat(d.platform()).isEqualTo(Platform.APPLE_TV);
        assertThat(d.genres()).containsExactly("Drama", "Science-Fiction");
        server.verify();
    }

    @Test
    @DisplayName("Arka plan isteği başarısız olsa da ayrıntı döner")
    void backdropFailureIsTolerated() {
        server.expect(requestTo(startsWith(BASE + "/shows/1?embed")))
                .andRespond(withSuccess("{\"id\": 1, \"name\": \"X\", \"runtime\": 30, \"_embedded\": {}}", APPLICATION_JSON));
        server.expect(requestTo(BASE + "/shows/1/images")).andRespond(withStatus(HttpStatus.INTERNAL_SERVER_ERROR));

        CatalogDetails d = provider.details("1");

        assertThat(d.backdropUrl()).isNull();
        assertThat(d.runtimeMinutes()).isEqualTo(30);
        assertThat(d.seasonEpisodes()).isNull();
        assertThat(d.platform()).isEqualTo(Platform.DIGER);
    }

    @Test
    @DisplayName("Yayın kanalından Türkiye platformu tahmini")
    void platformGuess() {
        assertThat(TvmazeProvider.platform("Netflix")).isEqualTo(Platform.NETFLIX);
        assertThat(TvmazeProvider.platform("HBO")).isEqualTo(Platform.HBO_MAX);
        assertThat(TvmazeProvider.platform("FX")).isEqualTo(Platform.DISNEY_PLUS);
        assertThat(TvmazeProvider.platform("Prime Video")).isEqualTo(Platform.PRIME_VIDEO);
        assertThat(TvmazeProvider.platform("Exxen")).isEqualTo(Platform.EXXEN);
        assertThat(TvmazeProvider.platform("BBC One")).isEqualTo(Platform.DIGER);
        assertThat(TvmazeProvider.platform(null)).isEqualTo(Platform.DIGER);
    }
}
