package com.efeocakli.filmtakip.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Aranan kayit (kategori / medya) bulunamadiginda firlatilan ozel istisna.
 * @ResponseStatus sayesinde HTTP 404 (Not Found) durum kodu doner.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
