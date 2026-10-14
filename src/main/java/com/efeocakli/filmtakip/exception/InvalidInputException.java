package com.efeocakli.filmtakip.exception;

/**
 * Gönderilen değer kurallara uymuyor (örneğin 11 puan, gelecekteki izleme tarihi, filmde bölüm ilerlemesi).
 * API'de <b>422 Unprocessable Content</b>; sayfalarda form alanı hatası olarak gösterilir.
 */
public class InvalidInputException extends RuntimeException {

    public InvalidInputException(String message) {
        super(message);
    }
}
