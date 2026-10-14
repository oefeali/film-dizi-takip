package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.dto.CategorySummary;
import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.repository.CategoryRepository;
import com.efeocakli.filmtakip.repository.MediaRepository;
import com.efeocakli.filmtakip.util.TextFolding;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Tür (kategori) iş mantığı katmanı.
 * Önceki sürümde bir türü silmek içindeki tüm yapımları da siliyordu; artık içinde yapım olan tür silinemez.
 */
@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final MediaRepository mediaRepository;

    public CategoryService(CategoryRepository categoryRepository, MediaRepository mediaRepository) {
        this.categoryRepository = categoryRepository;
        this.mediaRepository = mediaRepository;
    }

    /** Türkçe alfabe sırasıyla tüm türler (form açılır listeleri ve süzgeçler için). */
    public List<Category> findAll() {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("tr-TR"));
        collator.setStrength(Collator.SECONDARY);
        return categoryRepository.findAll().stream()
                .sorted(Comparator.comparing(Category::getName, collator::compare))
                .toList();
    }

    public List<CategorySummary> summaries() {
        return categoryRepository.findAllSummaries();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Numarası " + id + " olan bir tür bulunamadı. Silinmiş ya da adres yanlış olabilir."));
    }

    public long count() {
        return categoryRepository.count();
    }

    public long mediaCount(Long categoryId) {
        return mediaRepository.countByCategoryId(categoryId);
    }

    /** Yeni tür ekler ya da mevcut türü günceller; ad (büyük/küçük harf ve aksan farkı gözetilmeden) tekil olmalı. */
    @Transactional
    public Category save(Category input) {
        String folded = TextFolding.fold(input.getName());
        boolean duplicate = categoryRepository.findAll().stream()
                .anyMatch(c -> !Objects.equals(c.getId(), input.getId()) && TextFolding.fold(c.getName()).equals(folded));
        if (duplicate) {
            throw new BusinessRuleException("“" + input.getName().strip() + "” adında bir tür zaten var.");
        }
        Category target = input.getId() == null ? new Category() : findById(input.getId());
        target.setName(input.getName().strip());
        target.setDescription(input.getDescription() == null || input.getDescription().isBlank()
                ? null : input.getDescription().strip());
        return categoryRepository.save(target);
    }

    /** İçinde yapım olan tür silinemez; kullanıcıya açık bir mesajla bildirilir. */
    @Transactional
    public void delete(Long id) {
        Category category = findById(id);
        long used = mediaRepository.countByCategoryId(id);
        if (used > 0) {
            throw new BusinessRuleException("“" + category.getName() + "” türünde " + used
                    + " yapım var. Önce bu yapımları başka bir türe taşı ya da sil.");
        }
        categoryRepository.delete(category);
    }
}
