package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.dto.CategoryForm;
import com.efeocakli.filmtakip.dto.CategorySummary;
import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.repository.CategoryRepository;
import com.efeocakli.filmtakip.repository.MediaRepository;
import com.efeocakli.filmtakip.util.TextFolding;
import com.efeocakli.filmtakip.util.TurkishOrdering;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Tür (kategori) iş mantığı.
 * <ul>
 *   <li>Ad tekildir: büyük/küçük harf, Türkçe karakter ve noktalama farkı gözetilmez ("Bilim Kurgu" = "bilim-kurgu").</li>
 *   <li>İçinde yapım olan tür silinemez (v1'de tür silmek içindeki tüm yapımları da siliyordu).</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryService.class);
    private static final int POSTERS_PER_ROW = 5;

    private final CategoryRepository categoryRepository;
    private final MediaRepository mediaRepository;

    public CategoryService(CategoryRepository categoryRepository, MediaRepository mediaRepository) {
        this.categoryRepository = categoryRepository;
        this.mediaRepository = mediaRepository;
    }

    /** Türk alfabesi sırasıyla tüm türler (form açılır listeleri ve süzgeçler için). */
    public List<Category> findAll() {
        return categoryRepository.findAll().stream()
                .sorted(TurkishOrdering.by(Category::getName))
                .toList();
    }

    /** Türler sayfası: sayılar + her tür için en yüksek puanlı birkaç yapımın afişi; Türk alfabesi sırasıyla. */
    public List<CategorySummary> summaries() {
        Map<Long, List<String>> posters = mediaRepository.findAll().stream()
                .filter(m -> m.getCategory() != null && m.getPosterUrl() != null)
                .sorted(Comparator.comparing(Media::getRating, Comparator.nullsLast(Comparator.<Integer>reverseOrder()))
                        .thenComparing(Media::getId))
                .collect(Collectors.groupingBy(m -> m.getCategory().getId(),
                        Collectors.mapping(Media::getPosterUrl, Collectors.toList())));
        return categoryRepository.findAllSummaries().stream()
                .map(s -> s.withPosters(posters.getOrDefault(s.id(), List.of()).stream().limit(POSTERS_PER_ROW).toList()))
                .sorted(TurkishOrdering.by(CategorySummary::name))
                .toList();
    }

    public Category findById(Long id) {
        if (id == null) {
            throw new ResourceNotFoundException("Tür belirtilmedi.");
        }
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Numarası " + id + " olan bir tür bulunamadı. Silinmiş ya da adres yanlış olabilir."));
    }

    /** Yeni tür ekler ya da mevcut türü günceller. */
    @Transactional
    public Category save(CategoryForm form) {
        String name = form.getName() == null ? "" : form.getName().strip();
        String folded = TextFolding.fold(name);
        boolean duplicate = categoryRepository.findAll().stream()
                .anyMatch(c -> !Objects.equals(c.getId(), form.getId()) && TextFolding.fold(c.getName()).equals(folded));
        if (duplicate) {
            throw new BusinessRuleException("DUPLICATE_NAME", "“" + name + "” adında bir tür zaten var.");
        }
        Category target = form.isNew() ? new Category() : findById(form.getId());
        target.setName(name);
        target.setDescription(form.getDescription() == null || form.getDescription().isBlank()
                ? null : form.getDescription().strip());
        Category saved = categoryRepository.save(target);
        log.info("Tür kaydedildi: #{} “{}”", saved.getId(), saved.getName());
        return saved;
    }

    /**
     * Türü siler. İçinde (silinmemiş) yapım varsa reddedilir; çöp kutusunda bekleyen yapımları kalıcı olarak silinir.
     *
     * @return silinen türün adı ve açıklaması ("Geri al" için)
     */
    @Transactional
    public CategoryForm delete(Long id) {
        Category category = findById(id);
        long used = mediaRepository.countByCategoryId(id);
        if (used > 0) {
            throw new BusinessRuleException("CATEGORY_IN_USE", "“" + category.getName() + "” türünde " + used
                    + " yapım var. Önce bu yapımları başka bir türe taşı ya da sil.");
        }
        mediaRepository.purgeDeletedInCategory(id);
        CategoryForm removed = CategoryForm.from(category);
        removed.setId(null);
        categoryRepository.delete(category);
        log.info("Tür silindi: #{} “{}”", id, category.getName());
        return removed;
    }
}
