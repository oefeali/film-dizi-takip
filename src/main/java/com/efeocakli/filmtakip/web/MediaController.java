package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.dto.DeletedMedia;
import com.efeocakli.filmtakip.dto.LibraryFilter;
import com.efeocakli.filmtakip.dto.LibrarySort;
import com.efeocakli.filmtakip.dto.LibraryView;
import com.efeocakli.filmtakip.dto.MediaForm;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.service.CategoryService;
import com.efeocakli.filmtakip.service.MediaService;
import com.efeocakli.filmtakip.config.SeansProperties;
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
 * Yapım sayfaları: kütüphane (liste), yapım (detay), ekle/düzenle formu, silme ve silmeyi geri alma.
 * <ul>
 *   <li>{@code GET /media}, {@code /media/films}, {@code /media/series} — süzgeçli, sayfalı kütüphane</li>
 *   <li>{@code GET /media/{id}} — detay sayfası</li>
 *   <li>{@code GET /media/new}, {@code /media/edit/{id}}, {@code POST /media/save} — form akışı (JavaScript olmadan da çalışır)</li>
 *   <li>{@code POST /media/{id}/delete}, {@code POST /media/{id}/undelete} — çöp kutusu</li>
 * </ul>
 * Değiştiren tüm işlemler POST'tur; GET ile veri değişmez.
 */
@Controller
@RequestMapping("/media")
public class MediaController {

    private static final int SIMILAR_LIMIT = 8;

    private final MediaService mediaService;
    private final CategoryService categoryService;
    private final SeansProperties properties;
    private final Clock clock;

    public MediaController(MediaService mediaService, CategoryService categoryService,
                           SeansProperties properties, Clock clock) {
        this.mediaService = mediaService;
        this.categoryService = categoryService;
        this.properties = properties;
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

    /** Geçersiz süzgeç değerleri ({@code ?status=FOO}) bağlama hatası olarak yok sayılır; sayfa yine açılır. */
    private String renderLibrary(LibraryFilter filter, Model model) {
        model.addAttribute("result", mediaService.search(filter));
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("platforms", Platform.values());
        model.addAttribute("statuses", WatchStatus.values());
        model.addAttribute("types", MediaType.values());
        model.addAttribute("sorts", LibrarySort.values());
        model.addAttribute("views", LibraryView.values());
        return "library";
    }

    // ───────────────────────── Detay ─────────────────────────

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Media media = mediaService.get(id);
        model.addAttribute("media", media);
        model.addAttribute("episodes", media.getEpisodeMap());
        model.addAttribute("similar", mediaService.similarTo(media, SIMILAR_LIMIT));
        model.addAttribute("statuses", WatchStatus.values());
        model.addAttribute("today", LocalDate.now(clock));
        return "detail";
    }

    // ───────────────────────── Form ─────────────────────────

    @GetMapping("/new")
    public String createForm(@RequestParam(value = "type", required = false) MediaType type, Model model) {
        MediaForm form = new MediaForm();
        if (type != null) {
            form.setType(type);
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
    public String save(@Valid @ModelAttribute("form") MediaForm form, BindingResult result, Model model,
                       RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                Media saved = mediaService.save(form);
                redirect.addFlashAttribute("notice", form.isNew()
                        ? "“" + saved.getTitle() + "” kütüphaneye eklendi."
                        : "Değişiklikler kaydedildi.");
                return "redirect:/media/" + saved.getId();
            } catch (ResourceNotFoundException ex) {
                // Tür bu arada başka bir sekmede silinmiş olabilir: girilenler kaybolmasın.
                result.rejectValue("categoryId", "notFound", "Seçtiğin tür artık yok. Başka bir tür seç.");
            } catch (BusinessRuleException ex) {
                result.reject("stale", ex.getMessage());
            }
        }
        addFormAttributes(model);
        return "media-form";
    }

    private void addFormAttributes(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("types", MediaType.values());
        model.addAttribute("platforms", Platform.values());
        model.addAttribute("statuses", WatchStatus.values());
        model.addAttribute("today", LocalDate.now(clock));
        model.addAttribute("catalogEnabled", properties.catalog().enabled());
    }

    // ───────────────────────── Silme ─────────────────────────

    /** Çöp kutusuna taşır; kütüphanede "Geri al" düğmesiyle (JavaScript olmadan da) geri getirilebilir. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        DeletedMedia deleted = mediaService.delete(id);
        redirect.addFlashAttribute("notice", "“" + deleted.title() + "” silindi.");
        redirect.addFlashAttribute("undoMediaId", deleted.id());
        return "redirect:/media";
    }

    @PostMapping("/{id}/undelete")
    public String undelete(@PathVariable Long id, RedirectAttributes redirect) {
        Media media = mediaService.undelete(id);
        redirect.addFlashAttribute("notice", "“" + media.getTitle() + "” geri getirildi.");
        return "redirect:/media/" + media.getId();
    }
}
