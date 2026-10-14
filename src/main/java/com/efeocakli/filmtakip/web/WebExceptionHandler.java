package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.InvalidInputException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Sayfa (HTML) denetleyicileri için merkezi hata yönetimi — kapsamı yalnızca {@code web} paketidir; JSON uç noktaları
 * {@code api} paketindeki {@code ApiExceptionHandler} ile yönetilir (iki yönetici hiçbir zaman çakışmaz).
 * Kullanıcıya ham iz (stack trace) yerine ne olduğunu, nedenini ve ne yapabileceğini söyleyen bir sayfa gösterilir.
 */
@ControllerAdvice(basePackageClasses = WebExceptionHandler.class)
@Order(Ordered.LOWEST_PRECEDENCE)
public class WebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(WebExceptionHandler.class);

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class,
            MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, Model model) {
        log.debug("Bulunamadı: {}", ex.getMessage());
        return error(model, 404, "Sayfa bulunamadı", ex instanceof ResourceNotFoundException
                ? ex.getMessage()
                : "Aradığın adres mevcut değil. Silinmiş ya da yanlış yazılmış olabilir.");
    }

    @ExceptionHandler(BusinessRuleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleBusinessRule(BusinessRuleException ex, Model model) {
        return error(model, 409, "İşlem yapılamadı", ex.getMessage());
    }

    @ExceptionHandler(InvalidInputException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public String handleInvalid(InvalidInputException ex, Model model) {
        return error(model, 422, "Değer geçersiz", ex.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleMethodNotAllowed(Model model) {
        return error(model, 405, "Bu adres bu şekilde açılamaz",
                "Sayfayı adres çubuğundan açmak yerine uygulamadaki bağlantıları kullan.");
    }

    /** Yukarıdakilerin dışındaki beklenmeyen tüm hatalar: ayrıntı günlüğe yazılır, kullanıcıya genel mesaj gösterilir. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, Model model) {
        log.error("Beklenmeyen hata", ex);
        return error(model, 500, "Beklenmeyen bir hata oluştu",
                "İşlem tamamlanamadı. Sayfayı yenile; sorun sürerse uygulamayı yeniden başlat.");
    }

    private static String error(Model model, int status, String title, String message) {
        model.addAttribute("errorStatus", status);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        return "error";
    }
}
