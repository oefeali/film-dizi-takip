package com.efeocakli.filmtakip.dto;

/**
 * Silme sonucu: kayıt çöp kutusuna taşındı ve {@code POST /api/media/{id}/undelete} ile geri alınabilir.
 *
 * @param undoUrl "Geri al" için çağrılacak adres
 */
public record DeletedMedia(Long id, String title, String undoUrl) {

    public static DeletedMedia of(Long id, String title) {
        return new DeletedMedia(id, title, "/api/media/" + id + "/undelete");
    }
}
