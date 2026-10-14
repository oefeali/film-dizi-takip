package com.efeocakli.filmtakip.exception;

/**
 * İş kuralı ihlali (örneğin içinde yapım olan bir türü silmeye çalışmak).
 * Sayfalarda kullanıcıya açıklayıcı bir mesaj, API'de 409/422 yanıtı olarak gösterilir.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
