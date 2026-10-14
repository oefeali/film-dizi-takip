package com.efeocakli.filmtakip;

import com.efeocakli.filmtakip.dto.MediaForm;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.service.CategoryService;
import com.efeocakli.filmtakip.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Entegrasyon testlerinin ortak tabanı: gerçek uygulama bağlamı, bellek içi H2 (Flyway ile kurulmuş, örnek veri
 * yüklü) ve MockMvc. Her test bir işlem içinde çalışır ve sonunda geri alınır; testler birbirini etkilemez.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class IntegrationTest {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected MediaService mediaService;

    @Autowired
    protected CategoryService categoryService;

    protected Long anyCategoryId() {
        return categoryService.findAll().get(0).getId();
    }

    /** 2 sezonluk (4 + 3 bölüm), henüz izlenmemiş bir test dizisi. */
    protected Media newSeries(String title) {
        MediaForm form = new MediaForm();
        form.setTitle(title);
        form.setType(MediaType.DIZI);
        form.setCategoryId(anyCategoryId());
        form.setPlatform(Platform.NETFLIX);
        form.setWatchStatus(WatchStatus.IZLENECEK);
        form.setSeasonEpisodes("4,3");
        form.setReleaseYear(2020);
        form.setRuntimeMinutes(50);
        return mediaService.save(form);
    }

    protected Media newFilm(String title, WatchStatus status) {
        MediaForm form = new MediaForm();
        form.setTitle(title);
        form.setType(MediaType.FILM);
        form.setCategoryId(anyCategoryId());
        form.setWatchStatus(status);
        form.setRuntimeMinutes(95);
        form.setDirector("Nuri Bilge Ceylan");
        return mediaService.save(form);
    }
}
