package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.dto.CategoryForm;
import com.efeocakli.filmtakip.dto.CategorySummary;
import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Türler sayfası: listele, ekle, düzenle, sil (ve silmeyi geri al).
 * İçinde yapım olan tür silinemez; neden açık bir mesajla gösterilir.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String list(Model model) {
        List<CategorySummary> summaries = categoryService.summaries();
        model.addAttribute("summaries", summaries);
        model.addAttribute("mediaTotal", summaries.stream().mapToLong(CategorySummary::totalCount).sum());
        return "categories";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new CategoryForm());
        return "category-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", CategoryForm.from(categoryService.findById(id)));
        return "category-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") CategoryForm category, BindingResult result,
                       RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                var saved = categoryService.save(category);
                redirect.addFlashAttribute("notice", "“" + saved.getName() + "” türü kaydedildi.");
                return "redirect:/categories";
            } catch (BusinessRuleException ex) {
                result.rejectValue("name", "duplicate", ex.getMessage());
            }
        }
        return "category-form";
    }

    /** Siler; JavaScript olmadan da çalışan "Geri al" için silinen türün adı ve açıklaması flash ile taşınır. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            CategoryForm removed = categoryService.delete(id);
            redirect.addFlashAttribute("notice", "“" + removed.getName() + "” türü silindi.");
            redirect.addFlashAttribute("undoCategory", removed);
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("alert", ex.getMessage());
        }
        return "redirect:/categories";
    }

    /** Silinen türü geri ekler (türün ad ve açıklamadan başka verisi yoktur; yeni kimlikle oluşur). */
    @PostMapping("/restore")
    public String restore(@Valid @ModelAttribute("category") CategoryForm category, BindingResult result,
                          RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("alert", "Tür geri eklenemedi: bilgiler geçersiz.");
            return "redirect:/categories";
        }
        category.setId(null);
        try {
            categoryService.save(category);
            redirect.addFlashAttribute("notice", "“" + category.getName() + "” türü geri eklendi.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("alert", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
