package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Yapımlar için veri erişim katmanı.
 * <ul>
 *   <li>Tür (category) ilişkisi LAZY olduğu için görünümde kullanılacak her sorguda EntityGraph ile birlikte yüklenir
 *       ("open-in-view" kapalı; şablonda gizli sorgu çalışmaz).</li>
 *   <li>Yumuşak silinmiş kayıtlar {@code @SQLRestriction} ile JPQL/türetilmiş sorgularda görünmez; çöp kutusu
 *       işlemleri (geri al, kalıcı temizlik) bu yüzden yerel SQL ile yazılır.</li>
 * </ul>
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

    /** Ana sayfa rafları: bir durumdaki yapımlar, istenen sırada ve sayıda. */
    @EntityGraph(attributePaths = "category")
    List<Media> findByWatchStatus(WatchStatus status, Pageable pageable);

    /** Bir türdeki (silinmemiş) yapım sayısı (türü silmeden önce kontrol için). */
    long countByCategoryId(Long categoryId);

    /** Başlık + biçim çifti ile kayıt arar (örnek verinin v1 veritabanını zenginleştirmesi için). */
    Optional<Media> findFirstByTitleIgnoreCaseAndType(String title, MediaType type);

    // ───────────────────────── Çöp kutusu (yerel SQL) ─────────────────────────

    /** Silinmiş bir yapımı geri getirir; satır yoksa (hiç silinmemiş ya da kalıcı temizlenmiş) 0 döner. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE media SET deleted_at = NULL, updated_at = :now WHERE id = :id AND deleted_at IS NOT NULL",
            nativeQuery = true)
    int undelete(@Param("id") Long id, @Param("now") Instant now);

    /** Belirtilen andan önce silinmiş yapımları kalıcı olarak siler. */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "DELETE FROM media WHERE deleted_at IS NOT NULL AND deleted_at < :cutoff", nativeQuery = true)
    int purgeDeletedBefore(@Param("cutoff") Instant cutoff);

    /** Bir türün çöp kutusundaki yapımlarını kalıcı olarak siler (tür silinmeden hemen önce). */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "DELETE FROM media WHERE deleted_at IS NOT NULL AND category_id = :categoryId", nativeQuery = true)
    int purgeDeletedInCategory(@Param("categoryId") Long categoryId);
}
