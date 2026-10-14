package com.efeocakli.filmtakip.exception;

/**
 * Aranan kayıt (yapım ya da tür) bulunamadı. Sayfalarda 404 hata sayfası, API'de 404 Problem Details olarak döner.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
