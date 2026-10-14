package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.IntegrationTest;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.WatchStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@DisplayName("Sayfalar — işleme, form akışları, hata sayfaları")
class PagesIT extends IntegrationTest {

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "/", "/media", "/media?view=LIST", "/media?status=IZLENDI&sort=PUAN", "/media?q=kis&type=FILM&fav=true",
            "/media?page=2", "/media?status=GECERSIZ", "/media/films", "/media/series", "/media/new", "/media/new?type=DIZI",
            "/categories", "/categories/new", "/stats"})
    @DisplayName("Her sayfa eksiksiz işlenir (şablon hatası yok)")
    void rendersPage(String url) throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/html"))
                .andExpect(content().string(allOf(containsString("<main id=\"main\""), endsWith("</html>\n"))));
    }

    @Test
    @DisplayName("Dizi sayfası sezon haritasını ve sıradaki bölümü gösterir")
    void seriesDetail() throws Exception {
        Media m = newSeries("Harita Dizisi");
        mediaService.setProgress(m.getId(), 5);
        mvc.perform(get("/media/" + m.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(allOf(
                        containsString("Harita Dizisi"),
                        containsString("2. sezon, 2. bölüm"),
                        containsString("S2 · B2"),
                        containsString("id=\"season-map\""))));
        mvc.perform(get("/media/edit/" + m.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("value=\"4,3\"")));
    }

    @Test
    @DisplayName("Olmayan yapım ve adres Türkçe hata sayfası ile 404 döner")
    void notFound() throws Exception {
        mvc.perform(get("/media/999999"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("Sayfa bulunamadı")));
        mvc.perform(get("/media/abc")).andExpect(status().isNotFound());
    }

    @Nested
    @DisplayName("Yapım formu")
    class MediaFormFlow {

        @Test
        @DisplayName("Geçerli form kaydedilir ve yapım sayfasına yönlendirilir")
        void savesValidForm() throws Exception {
            mvc.perform(post("/media/save")
                            .param("title", "Ahlat Ağacı")
                            .param("type", "FILM")
                            .param("categoryId", String.valueOf(anyCategoryId()))
                            .param("platform", "MUBI")
                            .param("watchStatus", "IZLENDI")
                            .param("rating", "9")
                            .param("releaseYear", "2018"))
                    .andExpect(redirectedUrlPattern("/media/*"))
                    .andExpect(flash().attribute("notice", containsString("Ahlat Ağacı")));
        }

        @Test
        @DisplayName("Geçersiz form hatalarla yeniden gösterilir; girilenler kaybolmaz")
        void redisplaysInvalidForm() throws Exception {
            mvc.perform(post("/media/save")
                            .param("title", " ")
                            .param("type", "DIZI")
                            .param("platform", "NETFLIX")
                            .param("watchStatus", "IZLENIYOR")
                            .param("episodesTotal", "5")
                            .param("episodesWatched", "9")
                            .param("posterUrl", "http://guvensiz.example/p.jpg")
                            .param("seasonEpisodes", "10;10")
                            .param("notes", "Korunmalı"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("media-form"))
                    .andExpect(model().attributeHasFieldErrors("form",
                            "title", "categoryId", "posterUrl", "seasonEpisodes", "episodeProgressValid"))
                    .andExpect(content().string(allOf(
                            containsString("id=\"form-errors\""),
                            containsString("Korunmalı"),
                            containsString("aria-invalid=\"true\""))));
        }

        @Test
        @DisplayName("Form açıkken yapım değiştiyse kayıt reddedilir (iyimser kilit)")
        void rejectsStaleForm() throws Exception {
            Media m = newFilm("Eş zamanlı", WatchStatus.IZLENECEK);
            long staleVersion = m.getVersion();
            mediaService.setRating(m.getId(), 5);
            mvc.perform(post("/media/save")
                            .param("id", String.valueOf(m.getId()))
                            .param("version", String.valueOf(staleVersion))
                            .param("title", "Eş zamanlı (düzenlendi)")
                            .param("type", "FILM")
                            .param("categoryId", String.valueOf(anyCategoryId()))
                            .param("platform", "DIGER")
                            .param("watchStatus", "IZLENECEK"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("media-form"))
                    .andExpect(model().attributeHasErrors("form"));
        }
    }

    @Nested
    @DisplayName("Silme ve geri alma (JavaScript olmadan)")
    class DeleteFlow {

        @Test
        @Transactional(propagation = Propagation.NOT_SUPPORTED)
        @DisplayName("Silme kütüphaneye 'Geri al' formuyla döner; geri alma yapımı geri getirir")
        void deleteThenUndo() throws Exception {
            Media m = newFilm("Geri Getirilecek", WatchStatus.IZLENECEK);
            mvc.perform(post("/media/" + m.getId() + "/delete"))
                    .andExpect(redirectedUrl("/media"))
                    .andExpect(flash().attribute("undoMediaId", m.getId()));
            mvc.perform(get("/media/" + m.getId())).andExpect(status().isNotFound());
            mvc.perform(post("/media/" + m.getId() + "/undelete"))
                    .andExpect(redirectedUrl("/media/" + m.getId()));
            mvc.perform(get("/media/" + m.getId())).andExpect(status().isOk());
        }

        @Test
        @DisplayName("GET ile silme yapılamaz (405)")
        void deleteRequiresPost() throws Exception {
            Media m = newFilm("GET ile silinmez", WatchStatus.IZLENECEK);
            mvc.perform(get("/media/" + m.getId() + "/delete")).andExpect(status().isMethodNotAllowed());
        }
    }

    @Nested
    @DisplayName("Türler")
    class Categories {

        @Test
        @DisplayName("Yeni tür eklenir; aynı ad ikinci kez eklenemez")
        void createAndDuplicate() throws Exception {
            mvc.perform(post("/categories/save").param("name", "Belgesel").param("description", "Gerçek hikâyeler"))
                    .andExpect(redirectedUrl("/categories"));
            mvc.perform(post("/categories/save").param("name", "belgesel"))
                    .andExpect(status().isOk())
                    .andExpect(model().attributeHasFieldErrors("category", "name"));
            mvc.perform(post("/categories/save").param("name", "X"))
                    .andExpect(model().attributeHasFieldErrors("category", "name"));
        }

        @Test
        @DisplayName("İçinde yapım olan tür silinemez; boş tür silinir ve geri eklenebilir")
        void deleteRules() throws Exception {
            mvc.perform(post("/categories/" + anyCategoryId() + "/delete"))
                    .andExpect(redirectedUrl("/categories"))
                    .andExpect(flash().attributeExists("alert"));

            Long empty = categoryService.save(newCategory("Silinecek Tür")).getId();
            mvc.perform(get("/categories/edit/" + empty)).andExpect(status().isOk());
            mvc.perform(post("/categories/" + empty + "/delete"))
                    .andExpect(flash().attributeExists("undoCategory"))
                    .andExpect(flash().attribute("notice", containsString("Silinecek Tür")));
            mvc.perform(post("/categories/restore").param("name", "Silinecek Tür"))
                    .andExpect(flash().attribute("notice", containsString("geri eklendi")));
            mvc.perform(get("/categories")).andExpect(content().string(containsString("Silinecek Tür")));
        }

        private com.efeocakli.filmtakip.dto.CategoryForm newCategory(String name) {
            var form = new com.efeocakli.filmtakip.dto.CategoryForm();
            form.setName(name);
            return form;
        }
    }

    @Test
    @DisplayName("Sayfalar satır içi betik ve stil içermez (katı CSP ile uyumlu)")
    void noInlineCode() throws Exception {
        for (String url : new String[]{"/", "/media", "/stats", "/categories", "/media/new"}) {
            mvc.perform(get(url))
                    .andExpect(content().string(allOf(
                            not(containsString("style=\"")),
                            not(containsString(" onclick=")),
                            not(containsString("<script>")))));
        }
    }
}
