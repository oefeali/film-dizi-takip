package com.efeocakli.filmtakip.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Sayfa (HTML) denetleyicileri için merkezi hata yönetimi.
 * Kullanıcıya ham iz (stack trace) yerine ne olduğunu, nedenini ve ne yapabileceğini söyleyen bir sayfa gösterilir.
 * JSON uç noktaları için bkz. {@link ApiExceptionHandler}.
 */
@ControllerAdvice(annotations = Controller.class)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class,
            MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, Model model) {
        model.addAttribute("errorStatus", 404);
        model.addAttribute("errorTitle", "Sayfa bulunamadı");
        model.addAttribute("errorMessage", ex instanceof ResourceNotFoundException
                ? ex.getMessage()
                : "Aradığın adres mevcut değil. Silinmiş ya da yanlış yazılmış olabilir.");
        return "error";
    }

    @ExceptionHandler(BusinessRuleException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleBusinessRule(BusinessRuleException ex, Model model) {
        model.addAttribute("errorStatus", 409);
        model.addAttribute("errorTitle", "İşlem yapılamadı");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleMethodNotAllowed(Model model) {
        model.addAttribute("errorStatus", 405);
        model.addAttribute("errorTitle", "Bu adres bu şekilde açılamaz");
        model.addAttribute("errorMessage", "Sayfayı adres çubuğundan açmak yerine uygulamadaki bağlantıları kullan.");
        return "error";
    }

    /** Yukarıdakilerin dışındaki beklenmeyen tüm hatalar: ayrıntı günlüğe yazılır, kullanıcıya genel mesaj gösterilir. */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, Model model) {
        log.error("Beklenmeyen hata", ex);
        model.addAttribute("errorStatus", 500);
        model.addAttribute("errorTitle", "Beklenmeyen bir hata oluştu");
        model.addAttribute("errorMessage", "İşlem tamamlanamadı. Sayfayı yenile; sorun sürerse uygulamayı yeniden başlat.");
        return "error";
    }
}
