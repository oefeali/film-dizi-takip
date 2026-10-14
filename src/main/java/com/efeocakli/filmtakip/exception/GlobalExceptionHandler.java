package com.efeocakli.filmtakip.exception;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Merkezi (global) hata yonetimi.
 * @ControllerAdvice tum controller'lardan firlayan istisnalari tek noktada
 * yakalar; kullaniciya ham stack-trace yerine duzgun bir hata sayfasi gosterir.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Kayit bulunamadiginda (ResourceNotFoundException) calisir.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleNotFound(ResourceNotFoundException ex, Model model) {
        model.addAttribute("errorTitle", "Kayit Bulunamadi (404)");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }

    /**
     * Yukarida ele alinmayan diger tum beklenmeyen hatalar icin yedek yakalayici.
     */
    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception ex, Model model) {
        model.addAttribute("errorTitle", "Beklenmeyen Bir Hata Olustu");
        model.addAttribute("errorMessage", ex.getMessage());
        return "error";
    }
}
