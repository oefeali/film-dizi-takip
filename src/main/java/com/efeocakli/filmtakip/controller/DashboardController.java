package com.efeocakli.filmtakip.controller;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.service.CategoryService;
import com.efeocakli.filmtakip.service.MediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Ana sayfa (Dashboard) controller'i.
 * Anasayfadaki kartlarda gosterilecek toplam kategori ve toplam film/dizi
 * sayilarini servis katmanindan dinamik olarak hesaplayip view'a gonderir.
 */
@Controller
public class DashboardController {

    private final CategoryService categoryService;
    private final MediaService mediaService;

    @Autowired
    public DashboardController(CategoryService categoryService, MediaService mediaService) {
        this.categoryService = categoryService;
        this.mediaService = mediaService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("categoryCount", categoryService.count());
        model.addAttribute("filmCount",   mediaService.findByType(MediaType.FILM, null, null, null, false, "id").size());
        model.addAttribute("seriesCount", mediaService.findByType(MediaType.DIZI, null, null, null, false, "id").size());
        return "index";
    }
}
