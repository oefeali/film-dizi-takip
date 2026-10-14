package com.efeocakli.filmtakip.exception;

/**
 * İstek geçerli ama kaydın mevcut durumuyla çelişiyor (örneğin içinde yapım olan bir türü silmek,
 * arada değişmiş bir yapımda "Geri al"). Sayfalarda açıklayıcı mesaj, API'de <b>409 Conflict</b>.
 */
public class BusinessRuleException extends RuntimeException {

    private final String code;

    public BusinessRuleException(String message) {
        this("BUSINESS_RULE", message);
    }

    public BusinessRuleException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** İstemcinin dallanabileceği makine-okunur kod (ör. {@code STALE_STATE}). */
    public String getCode() {
        return code;
    }
}
