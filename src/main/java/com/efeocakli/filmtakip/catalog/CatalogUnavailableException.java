package com.efeocakli.filmtakip.catalog;

/**
 * Harici katalog şu an yanıt vermiyor (ağ yok, zaman aşımı, kaynak hatası). API'de 503 döner; kullanıcı formu
 * elle doldurmaya devam edebilir.
 */
public class CatalogUnavailableException extends RuntimeException {

    public CatalogUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }

    public CatalogUnavailableException(String message) {
        super(message);
    }
}
