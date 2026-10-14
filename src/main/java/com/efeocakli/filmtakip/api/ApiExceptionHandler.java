package com.efeocakli.filmtakip.api;

import com.efeocakli.filmtakip.exception.BusinessRuleException;
import com.efeocakli.filmtakip.exception.InvalidInputException;
import com.efeocakli.filmtakip.exception.ResourceNotFoundException;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * JSON uç noktaları ({@code api} paketi) için hata yönetimi. Yanıtlar RFC 9457 "Problem Details" biçimindedir:
 * {@code {"title": "...", "detail": "...", "status": 422, "code": "INVALID_INPUT"}}. İstemci betiği {@code detail}
 * alanını kullanıcıya gösterir, {@code code} ile dallanır.
 * <p>
 * Spring MVC'nin standart istisnaları (415, 405, 400 …) {@link ResponseEntityExceptionHandler} ile doğru koda eşlenir.
 */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail notFound(ResourceNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Bulunamadı", ex.getMessage(), "NOT_FOUND");
    }

    @ExceptionHandler(InvalidInputException.class)
    public ProblemDetail invalid(InvalidInputException ex) {
        log.debug("Geçersiz değer: {}", ex.getMessage());
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "Değer geçersiz", ex.getMessage(), "INVALID_INPUT");
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail rule(BusinessRuleException ex) {
        return problem(HttpStatus.CONFLICT, "İşlem yapılamadı", ex.getMessage(), ex.getCode());
    }

    /** Aynı yapım aynı anda iki istekle değiştirildi: ikincisi reddedilir, istemci yenileyip tekrar dener. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail stale(OptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "İşlem yapılamadı",
                "Yapım aynı anda başka bir yerde değişti. Sayfayı yenileyip tekrar dene.", "STALE_STATE");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail unexpected(Exception ex) {
        log.error("API hatası", ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "Beklenmeyen hata",
                "İşlem tamamlanamadı. Daha sonra tekrar dene.", "UNEXPECTED");
    }

    /** {@code @Valid @RequestBody} ihlalleri: 400 + alan bazında mesajlar. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fe.getField(), String.valueOf(fe.getDefaultMessage()));
        }
        String detail = errors.isEmpty() ? "Gönderilen değerler kurallara uymuyor." : String.join(" ", errors.values());
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Geçersiz istek", detail, "VALIDATION");
        pd.setProperty("errors", errors);
        return ResponseEntity.badRequest().body(pd);
    }

    /** Yol/sorgu parametresi doğrulaması ({@code @Min} vb.): 400. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers, HttpStatusCode status,
                                                                            WebRequest request) {
        return ResponseEntity.badRequest().body(problem(HttpStatus.BAD_REQUEST, "Geçersiz istek",
                "Gönderilen değerler kurallara uymuyor.", "VALIDATION"));
    }

    /** Diğer standart MVC hatalarına Türkçe başlık ve makine-okunur kod eklenir; gövde her zaman Problem Details'tır. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, @Nullable Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        HttpStatus status = HttpStatus.resolve(statusCode.value());
        String detail = switch (statusCode.value()) {
            case 400 -> "İstek içeriği okunamadı. Gönderilen değerleri kontrol et.";
            case 404 -> "İstenen adres bulunamadı.";
            case 405 -> "Bu adres bu yöntemle kullanılamaz.";
            case 406 -> "İstenen yanıt biçimi desteklenmiyor.";
            case 415 -> "İstek gövdesi JSON (application/json) olmalı.";
            default -> "İstek işlenemedi.";
        };
        ProblemDetail pd = problem(status == null ? HttpStatus.BAD_REQUEST : status,
                "Geçersiz istek", detail, "HTTP_" + statusCode.value());
        return super.handleExceptionInternal(ex, pd, headers, statusCode, request);
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail, String code) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setProperty("code", code);
        return pd;
    }
}
