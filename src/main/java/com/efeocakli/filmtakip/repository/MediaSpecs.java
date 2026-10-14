package com.efeocakli.filmtakip.repository;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import org.springframework.data.jpa.domain.Specification;

/**
 * Kütüphane süzgeçleri (JPA Specification). Her yöntem, ilgili değer boşsa süzgeç uygulamaz (null döner);
 * böylece {@code Specification.where(a).and(b)} ile güvenle birleştirilir.
 * Metin araması Türkçe karakter sorunları nedeniyle veritabanında değil serviste yapılır (bkz. TextFolding).
 */
public final class MediaSpecs {

    private MediaSpecs() {
    }

    public static Specification<Media> ofType(MediaType type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Media> withStatus(WatchStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("watchStatus"), status);
    }

    public static Specification<Media> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Media> onPlatform(Platform platform) {
        return (root, query, cb) -> platform == null ? null : cb.equal(root.get("platform"), platform);
    }

    public static Specification<Media> favoritesOnly(boolean on) {
        return (root, query, cb) -> on ? cb.isTrue(root.get("favorite")) : null;
    }
}
