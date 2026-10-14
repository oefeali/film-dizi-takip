package com.efeocakli.filmtakip.controller;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.service.CategoryService;
import com.efeocakli.filmtakip.service.MediaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Film/Diziler icin tam CRUD controller'i.
 * Filmleme, arama, favori ve durum degistirme islemlerini yonetir.
 */
@Controller
@RequestMapping("/media")
public class MediaController {

    private final MediaService mediaService;
    private final CategoryService categoryService;

    @Autowired
    public MediaController(MediaService mediaService, CategoryService categoryService) {
        this.mediaService = mediaService;
        this.categoryService = categoryService;
    }

    // READ - Tum medyalar
    @GetMapping
    public String list(Model model) {
        model.addAttribute("mediaList", mediaService.findAll());
        return "media";
    }

    // READ - Sadece FILMLER (filtre + arama + siralama)
    @GetMapping("/films")
    public String films(@RequestParam(value = "categoryId", required = false) Long categoryId,
                        @RequestParam(value = "q", required = false) String keyword,
                        @RequestParam(value = "status", required = false) String statusStr,
                        @RequestParam(value = "fav", defaultValue = "false") boolean favOnly,
                        @RequestParam(value = "sort", defaultValue = "id") String sortBy,
                        Model model) {
        model.addAttribute("mediaList",
                mediaService.findByType(MediaType.FILM, categoryId, keyword, statusStr, favOnly, sortBy));
        addListAttributes(model, categoryId, keyword, statusStr, favOnly, sortBy);
        return "films";
    }

    // READ - Sadece DIZILER (filtre + arama + siralama)
    @GetMapping("/series")
    public String series(@RequestParam(value = "categoryId", required = false) Long categoryId,
                         @RequestParam(value = "q", required = false) String keyword,
                         @RequestParam(value = "status", required = false) String statusStr,
                         @RequestParam(value = "fav", defaultValue = "false") boolean favOnly,
                         @RequestParam(value = "sort", defaultValue = "id") String sortBy,
                         Model model) {
        model.addAttribute("mediaList",
                mediaService.findByType(MediaType.DIZI, categoryId, keyword, statusStr, favOnly, sortBy));
        addListAttributes(model, categoryId, keyword, statusStr, favOnly, sortBy);
        return "series";
    }

    // UPDATE - Hizli durum degistirme (IZLENECEK -> IZLENIYOR -> IZLENDI -> ...)
    @GetMapping("/toggle-status/{id}")
    public String toggleStatus(@PathVariable Long id,
                               @RequestParam(value = "from", defaultValue = "films") String from) {
        mediaService.toggleStatus(id);
        return "redirect:/media/" + from;
    }

    // UPDATE - Favori ekleme/kaldirma
    @GetMapping("/toggle-favorite/{id}")
    public String toggleFavorite(@PathVariable Long id,
                                 @RequestParam(value = "from", defaultValue = "films") String from) {
        mediaService.toggleFavorite(id);
        return "redirect:/media/" + from;
    }

    // CREATE - Yeni kayit formu
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("media", new Media());
        addFormAttributes(model);
        return "media-form";
    }

    // UPDATE - Duzenleme formu
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("media", mediaService.findById(id));
        addFormAttributes(model);
        return "media-form";
    }

    // CREATE / UPDATE - Kaydetme
    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("media") Media media,
                       BindingResult result,
                       @RequestParam(value = "categoryId", required = false) Long categoryId,
                       Model model) {
        boolean categoryMissing = (categoryId == null);
        if (categoryMissing) {
            model.addAttribute("categoryError", "Lutfen bir kategori seciniz.");
        }
        if (result.hasErrors() || categoryMissing) {
            addFormAttributes(model);
            return "media-form";
        }
        media.setCategory(categoryService.findById(categoryId));
        mediaService.save(media);
        return "redirect:/media/films";
    }

    // DELETE - Silme
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestParam(value = "from", defaultValue = "films") String from) {
        mediaService.deleteById(id);
        return "redirect:/media/" + from;
    }

    /** Listeleme sayfalarinin ortak model attribute'lari. */
    private void addListAttributes(Model model, Long categoryId, String keyword,
                                    String statusStr, boolean favOnly, String sortBy) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("watchStatuses", WatchStatus.values());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedStatus", statusStr);
        model.addAttribute("favOnly", favOnly);
        model.addAttribute("sortBy", sortBy);
    }

    /** Form sayfasinin ihtiyac duydugu acilir liste verilerini modele ekler. */
    private void addFormAttributes(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("mediaTypes", MediaType.values());
        model.addAttribute("platforms", Platform.values());
        model.addAttribute("watchStatuses", WatchStatus.values());
    }
}
