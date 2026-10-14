package com.efeocakli.filmtakip.controller;

import com.efeocakli.filmtakip.dto.LibraryFilter;
import com.efeocakli.filmtakip.dto.LibrarySort;
import com.efeocakli.filmtakip.dto.MediaForm;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.service.CategoryService;
import com.efeocakli.filmtakip.service.MediaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Yapım sayfaları: kütüphane (liste), yapım (detay), ekle/düzenle formu ve silme.
 * <ul>
 *   <li>{@code GET /media}, {@code /media/films}, {@code /media/series} — süzgeçli kütüphane (son ikisi türü önceden seçer)</li>
 *   <li>{@code GET /media/{id}} — detay sayfası</li>
 *   <li>{@code GET /media/new}, {@code /media/edit/{id}}, {@code POST /media/save} — form akışı (JavaScript olmadan da çalışır)</li>
 *   <li>{@code POST /media/{id}/delete} — silme (JavaScript açıkken "Geri al" ile ertelenmiş silme kullanılır)</li>
 * </ul>
 * Değiştiren tüm işlemler POST'tur; GET ile veri değişmez.
 */
@Controller
@RequestMapping("/media")
public class MediaController {

    private final MediaService mediaService;
    private final CategoryService categoryService;
    private final Clock clock;

    public MediaController(MediaService mediaService, CategoryService categoryService, Clock clock) {
        this.mediaService = mediaService;
        this.categoryService = categoryService;
        this.clock = clock;
    }

    // ───────────────────────── Kütüphane ─────────────────────────

    @GetMapping
    public String library(@ModelAttribute("filter") LibraryFilter filter, BindingResult ignored, Model model) {
        return renderLibrary(filter, model);
    }

    @GetMapping("/films")
    public String films(@ModelAttribute("filter") LibraryFilter filter, BindingResult ignored, Model model) {
        filter.setType(MediaType.FILM);
        return renderLibrary(filter, model);
    }

    @GetMapping("/series")
    public String series(@ModelAttribute("filter") LibraryFilter filter, BindingResult ignored, Model model) {
        filter.setType(MediaType.DIZI);
        return renderLibrary(filter, model);
    }

    private String renderLibrary(LibraryFilter filter, Model model) {
        model.addAttribute("result", mediaService.search(filter));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("platforms", Platform.values());
        model.addAttribute("statuses", WatchStatus.values());
        model.addAttribute("types", MediaType.values());
        model.addAttribute("sorts", LibrarySort.values());
        return "library";
    }

    // ───────────────────────── Detay ─────────────────────────

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Media media = mediaService.get(id);
        model.addAttribute("media", media);
        model.addAttribute("similar", mediaService.similarTo(media, 6));
        model.addAttribute("statuses", WatchStatus.values());
        model.addAttribute("today", LocalDate.now(clock));
        return "detail";
    }

    // ───────────────────────── Form ─────────────────────────

    @GetMapping("/new")
    public String createForm(@RequestParam(value = "type", required = false) String type, Model model) {
        MediaForm form = new MediaForm();
        MediaType preset = MediaType.parse(type);   // geçersiz değer sessizce yok sayılır
        if (preset != null) {
            form.setType(preset);
        }
        model.addAttribute("form", form);
        addFormAttributes(model);
        return "media-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", MediaForm.from(mediaService.get(id)));
        addFormAttributes(model);
        return "media-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("form") MediaForm form, BindingResult result, Model model) {
        if (result.hasErrors()) {
            addFormAttributes(model);
            return "media-form";
        }
        Media saved = mediaService.save(form);
        return "redirect:/media/" + saved.getId();
    }

    private void addFormAttributes(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("types", MediaType.values());
        model.addAttribute("platforms", Platform.values());
        model.addAttribute("statuses", WatchStatus.values());
        model.addAttribute("today", LocalDate.now(clock));
    }

    // ───────────────────────── Silme ─────────────────────────

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Media media = mediaService.get(id);
        mediaService.delete(id);
        redirect.addFlashAttribute("notice", "“" + media.getTitle() + "” kütüphaneden silindi.");
        return "redirect:/media";
    }
}
