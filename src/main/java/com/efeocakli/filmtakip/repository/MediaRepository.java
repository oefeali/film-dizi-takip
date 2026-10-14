package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Media icin veri erisim katmani.
 *
 * Not: Entity'deki alan adi 'type' oldugundan, istenen 'findByMediaType' /
 * 'findByMediaTypeAndCategoryId' metot adlarini korumak icin turetilmis sorgu
 * yerine acik JPQL (@Query) kullanildi. Boylece sablonlardaki *{type} baglantisi
 * bozulmadan, beklenen metot isimleri saglandi.
 */
@Repository
public interface MediaRepository extends JpaRepository<Media, Long> {

    /** Belirli bir kategoriye ait tum medyalar (turetilmis sorgu). */
    List<Media> findByCategoryId(Long categoryId);

    /** Ture (FILM / DIZI) gore filtreleme. */
    @Query("SELECT m FROM Media m WHERE m.type = :mediaType")
    List<Media> findByMediaType(@Param("mediaType") MediaType mediaType);

    /** Hem ture hem kategoriye gore birlesik filtreleme. */
    @Query("SELECT m FROM Media m WHERE m.type = :mediaType AND m.category.id = :categoryId")
    List<Media> findByMediaTypeAndCategoryId(@Param("mediaType") MediaType mediaType,
                                             @Param("categoryId") Long categoryId);

    /** Baslik arama (buyuk/kucuk harf duyarsiz) + tur filtresi. */
    List<Media> findByTitleContainingIgnoreCaseAndType(String title, MediaType type);

    /** Baslik arama + tur + kategori uclu filtre. */
    List<Media> findByTitleContainingIgnoreCaseAndTypeAndCategoryId(String title, MediaType type, Long categoryId);
}
