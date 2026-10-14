package com.efeocakli.filmtakip.api;

import com.efeocakli.filmtakip.IntegrationTest;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Yapım API'si — hızlı eylemler, geri alma, çöp kutusu, arama")
class MediaApiIT extends IntegrationTest {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Nested
    @DisplayName("Hızlı eylemler")
    class QuickActions {

        @Test
        @DisplayName("Durum döngüsü İzlenecek → İzleniyor → İzlendi; önceki ve sonraki durum döner")
        void cycle() throws Exception {
            Media m = newFilm("Döngü", WatchStatus.IZLENECEK);
            postJson("/api/media/" + m.getId() + "/cycle", "{}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.before.status").value("IZLENECEK"))
                    .andExpect(jsonPath("$.after.status").value("IZLENIYOR"));
            postJson("/api/media/" + m.getId() + "/cycle", "{}")
                    .andExpect(jsonPath("$.after.status").value("IZLENDI"))
                    .andExpect(jsonPath("$.after.watchedOn").isNotEmpty());
        }

        @Test
        @DisplayName("Dizide bölüm ilerlemesi sıradaki bölümü ve durumu günceller")
        void progress() throws Exception {
            Media m = newSeries("İlerleme");
            postJson("/api/media/" + m.getId() + "/progress", "{\"episodesWatched\": 5}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.after.status").value("IZLENIYOR"))
                    .andExpect(jsonPath("$.after.episodesWatched").value(5))
                    .andExpect(jsonPath("$.after.nextEpisode").value("S2 · B2"))
                    .andExpect(jsonPath("$.after.nextEpisodeLabel").value("2. sezon, 2. bölüm"));
            postJson("/api/media/" + m.getId() + "/progress", "{\"episodesWatched\": 7}")
                    .andExpect(jsonPath("$.after.status").value("IZLENDI"))
                    .andExpect(jsonPath("$.after.nextEpisode").value(nullValue()));
        }

        @Test
        @DisplayName("Favori, puan, not ve izleme tarihi kaydedilir")
        void personalRecord() throws Exception {
            Media m = newFilm("Kayıt", WatchStatus.IZLENDI);
            String base = "/api/media/" + m.getId();
            postJson(base + "/favorite", "{\"favorite\": true}").andExpect(jsonPath("$.after.favorite").value(true));
            postJson(base + "/rating", "{\"rating\": 9}").andExpect(jsonPath("$.after.rating").value(9));
            postJson(base + "/rating", "{\"rating\": null}").andExpect(jsonPath("$.after.rating").value(nullValue()));
            mvc.perform(put(base + "/notes").contentType(MediaType.APPLICATION_JSON).content("{\"notes\": \"İkinci kez\"}"))
                    .andExpect(jsonPath("$.after.notes").value("İkinci kez"));
            postJson(base + "/watched-on", "{\"date\": \"2026-01-02\"}").andExpect(jsonPath("$.after.watchedOn").value("2026-01-02"));
        }

        @Test
        @DisplayName("Durum ayarı ilerlemeyi silerse istemci bunu önceki durumdan görebilir")
        void statusResetsProgress() throws Exception {
            Media m = newSeries("Sıfırlama");
            mediaService.setProgress(m.getId(), 3);
            postJson("/api/media/" + m.getId() + "/status", "{\"status\": \"IZLENECEK\"}")
                    .andExpect(jsonPath("$.before.episodesWatched").value(3))
                    .andExpect(jsonPath("$.after.episodesWatched").value(0));
        }
    }

    @Nested
    @DisplayName("Geri al")
    class Undo {

        @Test
        @DisplayName("Önceki durum, sürüm değişmediyse geri yüklenir")
        void restores() throws Exception {
            Media m = newSeries("Geri al");
            String body = postJson("/api/media/" + m.getId() + "/progress", "{\"episodesWatched\": 6}")
                    .andReturn().getResponse().getContentAsString();
            Map<String, Object> before = JsonPath.read(body, "$.before");
            Number version = JsonPath.read(body, "$.after.version");

            postJson("/api/media/" + m.getId() + "/restore",
                    JSON.writeValueAsString(Map.of("target", before, "expectedVersion", version)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.after.status").value("IZLENECEK"))
                    .andExpect(jsonPath("$.after.episodesWatched").value(0));
        }

        @Test
        @DisplayName("Arada başka bir değişiklik olduysa 409 STALE_STATE döner")
        void rejectsStaleUndo() throws Exception {
            Media m = newFilm("Eski sürüm", WatchStatus.IZLENECEK);
            String body = postJson("/api/media/" + m.getId() + "/cycle", "{}").andReturn().getResponse().getContentAsString();
            Map<String, Object> before = JsonPath.read(body, "$.before");
            Number version = JsonPath.read(body, "$.after.version");
            postJson("/api/media/" + m.getId() + "/rating", "{\"rating\": 7}").andExpect(status().isOk());

            postJson("/api/media/" + m.getId() + "/restore",
                    JSON.writeValueAsString(Map.of("target", before, "expectedVersion", version)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("STALE_STATE"));
        }
    }

    @Nested
    @DisplayName("Çöp kutusu")
    class Trash {

        /* İşlemsiz: silme ve geri getirme ayrı işlemlerde, gerçek kullanımdaki gibi görülsün
           (aynı işlemde birinci düzey önbellek silinen varlığı hâlâ döndürürdü). */
        @Test
        @Transactional(propagation = Propagation.NOT_SUPPORTED)
        @DisplayName("Silinen yapım görünmez; aynı kimlikle geri gelir")
        void deleteAndUndelete() throws Exception {
            Media m = newFilm("Silinecek", WatchStatus.IZLENECEK);
            mvc.perform(delete("/api/media/" + m.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.title").value("Silinecek"));
            mvc.perform(get("/media/" + m.getId())).andExpect(status().isNotFound());
            mvc.perform(get("/api/search").param("q", "Silinecek")).andExpect(jsonPath("$", hasSize(0)));

            postJson("/api/media/" + m.getId() + "/undelete", "{}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(m.getId()))
                    .andExpect(jsonPath("$.url").value("/media/" + m.getId()));
            mvc.perform(get("/media/" + m.getId())).andExpect(status().isOk());
        }
    }

    @Nested
    @DisplayName("Arama ve öneri")
    class Search {

        @Test
        @DisplayName("Arama Türkçe karakter ve büyük/küçük harf duyarsızdır; yönetmen adında da arar")
        void foldedSearch() throws Exception {
            newFilm("Kış Uykusu Test", WatchStatus.IZLENECEK);
            mvc.perform(get("/api/search").param("q", "KIS UYKUSU test"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].title").value("Kış Uykusu Test"));
            mvc.perform(get("/api/search").param("q", "bilge ceylan").param("limit", "50"))
                    .andExpect(jsonPath("$[?(@.title == 'Kış Uykusu Test')]").exists());
        }

        @Test
        @DisplayName("Rastgele öneri izleme listesinden gelir; uyan yoksa 204")
        void random() throws Exception {
            String body = mvc.perform(get("/api/random")).andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            assertThat(JsonPath.<String>read(body, "$.status")).isEqualTo("IZLENECEK");
            mvc.perform(get("/api/random").param("maxMinutes", "1")).andExpect(status().isNoContent());
        }
    }

    @Nested
    @DisplayName("Hatalar (RFC 9457 Problem Details)")
    class Errors {

        @Test
        @DisplayName("Olmayan yapım 404 NOT_FOUND")
        void notFound() throws Exception {
            postJson("/api/media/999999/cycle", "{}")
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                    .andExpect(jsonPath("$.detail").isNotEmpty());
        }

        @Test
        @DisplayName("Kurala uymayan gövde 400 VALIDATION")
        void validation() throws Exception {
            Media m = newFilm("Doğrulama", WatchStatus.IZLENDI);
            postJson("/api/media/" + m.getId() + "/rating", "{\"rating\": 11}")
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION"));
            postJson("/api/media/" + m.getId() + "/status", "{\"status\": \"BILINMIYOR\"}")
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("JSON olmayan değiştirici istek 415 ile reddedilir (form tabanlı CSRF'e karşı)")
        void requiresJson() throws Exception {
            Media m = newFilm("Biçim", WatchStatus.IZLENECEK);
            mvc.perform(post("/api/media/" + m.getId() + "/status")
                            .contentType(MediaType.APPLICATION_FORM_URLENCODED).content("status=IZLENDI"))
                    .andExpect(status().isUnsupportedMediaType());
        }

        @Test
        @DisplayName("Gelecek izleme tarihi ve İzlendi olmayan yapıma tarih reddedilir")
        void watchedOnRules() throws Exception {
            Media watched = newFilm("Tarih", WatchStatus.IZLENDI);
            postJson("/api/media/" + watched.getId() + "/watched-on", "{\"date\": \"2999-01-01\"}")
                    .andExpect(status().is4xxClientError());
            Media pending = newFilm("Tarihsiz", WatchStatus.IZLENECEK);
            postJson("/api/media/" + pending.getId() + "/watched-on", "{\"date\": \"2026-01-01\"}")
                    .andExpect(status().is4xxClientError());
        }
    }
}
