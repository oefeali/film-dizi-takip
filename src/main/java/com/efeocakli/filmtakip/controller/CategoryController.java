package com.efeocakli.filmtakip.controller;

import com.efeocakli.filmtakip.dto.CategorySummary;
import com.efeocakli.filmtakip.entity.Category;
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

/**
 * Türler sayfası: listele, ekle, düzenle, sil.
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
        var summaries = categoryService.summaries();
        model.addAttribute("summaries", summaries);
        model.addAttribute("mediaTotal", summaries.stream().mapToLong(CategorySummary::totalCount).sum());
        return "categories";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("category", new Category());
        return "category-form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("category", categoryService.findById(id));
        model.addAttribute("mediaCount", categoryService.mediaCount(id));
        return "category-form";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("category") Category category, BindingResult result, Model model) {
        if (!result.hasErrors()) {
            try {
                categoryService.save(category);
                return "redirect:/categories";
            } catch (BusinessRuleException ex) {
                result.rejectValue("name", "duplicate", ex.getMessage());
            }
        }
        if (category.getId() != null) {
            model.addAttribute("mediaCount", categoryService.mediaCount(category.getId()));
        }
        return "category-form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            String name = categoryService.findById(id).getName();
            categoryService.delete(id);
            redirect.addFlashAttribute("notice", "“" + name + "” türü silindi.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("alert", ex.getMessage());
        }
        return "redirect:/categories";
    }
}
