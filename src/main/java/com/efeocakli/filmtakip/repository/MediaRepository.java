package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Yapımlar için veri erişim katmanı.
 * Tür (category) ilişkisi LAZY olduğu için, görünümde kullanılacak her sorguda EntityGraph ile birlikte yüklenir
 * ("open-in-view" kapalı; şablonda gizli sorgu çalışmaz).
 */
@Repository
public interface MediaRepository extends JpaRepository<Media, Long>, JpaSpecificationExecutor<Media> {

    /** Süzgeç (Specification) + tür bilgisiyle birlikte yükleme. */
    @Override
    @EntityGraph(attributePaths = "category")
    List<Media> findAll(Specification<Media> spec, Sort sort);

    @Override
    @EntityGraph(attributePaths = "category")
    List<Media> findAll();

    /** Tek yapımı türüyle birlikte getirir (detay ve düzenleme sayfaları). */
    @EntityGraph(attributePaths = "category")
    Optional<Media> findWithCategoryById(Long id);

    /** Bir türdeki yapım sayısı (türü silmeden önce kontrol için). */
    long countByCategoryId(Long categoryId);

    /** Başlık + tür çifti ile kayıt arar (örnek verinin mevcut veritabanını zenginleştirmesi için). */
    Optional<Media> findFirstByTitleIgnoreCaseAndType(String title, MediaType type);
}
