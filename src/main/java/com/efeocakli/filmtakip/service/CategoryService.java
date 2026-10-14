package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.entity.Category;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import com.efeocakli.filmtakip.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Kategori is mantigi katmani.
 * Repository'yi CONSTRUCTOR INJECTION ile alir; @Autowired ile Spring
 * uygun CategoryRepository nesnesini otomatik olarak enjekte eder.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Autowired
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "ID degeri " + id + " olan kategori bulunamadi."));
    }

    /** Dashboard kartlari icin toplam kategori sayisi. */
    public long count() {
        return categoryRepository.count();
    }

    /**
     * Yeni kayit ekler veya mevcut kaydi gunceller.
     * Guncelleme sirasinda; formdan mediaList gelmedigi icin dogrudan kaydetmek
     * orphanRemoval nedeniyle bagli medyalari silerdi. Bu yuzden mevcut kaydi
     * yukleyip yalnizca duzenlenebilir alanlari kopyaliyoruz.
     */
    public Category save(Category category) {
        if (category.getId() != null) {
            Category existing = findById(category.getId());
            existing.setName(category.getName());
            existing.setDescription(category.getDescription());
            existing.setColorClass(category.getColorClass());
            existing.setIcon(category.getIcon());
            return categoryRepository.save(existing);
        }
        return categoryRepository.save(category);
    }

    public void deleteById(Long id) {
        categoryRepository.deleteById(id);
    }
}
