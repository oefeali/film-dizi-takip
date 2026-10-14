package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.util.TextFolding;
import org.springframework.data.jpa.domain.Specification;

/**
 * Kütüphane süzgeçleri (JPA Specification). Her yöntem, ilgili değer boşsa "süzgeç yok" döner;
 * böylece {@code Specification.allOf(...)} ile güvenle birleştirilir.
 * <p>
 * Metin araması, kayıt sırasında hesaplanan Türkçe-duyarlı {@code search_text} sütununda yapılır
 * ("Kış" araması "kis" olarak katlanır ve "Kış Uykusu"nu bulur).
 */
public final class MediaSpecs {

    private MediaSpecs() {
    }

    public static Specification<Media> ofType(MediaType type) {
        return (root, query, cb) -> type == null ? cb.conjunction() : cb.equal(root.get("type"), type);
    }

    public static Specification<Media> withStatus(WatchStatus status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("watchStatus"), status);
    }

    public static Specification<Media> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? cb.conjunction()
                : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Media> onPlatform(Platform platform) {
        return (root, query, cb) -> platform == null ? cb.conjunction() : cb.equal(root.get("platform"), platform);
    }

    public static Specification<Media> favoritesOnly(boolean on) {
        return (root, query, cb) -> on ? cb.isTrue(root.get("favorite")) : cb.conjunction();
    }

    /**
     * Metin araması. Katlanmış metinde yalnızca harf, rakam ve tek boşluk kalır; bu yüzden LIKE joker karakterleri
     * ({@code %}, {@code _}) aranan ifadeye hiç giremez ve kaçış gerekmez.
     */
    public static Specification<Media> matching(String query) {
        String needle = TextFolding.fold(query);
        return (root, q, cb) -> needle.isEmpty() ? cb.conjunction()
                : cb.like(root.get("searchText"), "%" + needle + "%");
    }
}
