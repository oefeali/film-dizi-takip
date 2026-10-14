package com.efeocakli.filmtakip.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Web güvenliği için hafif bir filtre (Spring Security gerektirmez):
 * <ol>
 *   <li><b>Güvenlik başlıkları:</b> katı Content-Security-Policy (satır içi betik ve stil yok),
 *       çerçeveye alınmayı engelleme, MIME koklamayı kapatma, Referrer-Policy.</li>
 *   <li><b>Çapraz-site istek koruması:</b> tarayıcılar {@code Sec-Fetch-Site} başlığını gönderir; değiştirici
 *       istekler (POST/PUT/DELETE/PATCH) başka bir siteden geliyorsa reddedilir (CSRF'ye karşı Fetch Metadata politikası).</li>
 * </ol>
 * H2 konsolu ({@code /h2-console}, yalnızca dev profilinde) kendi satır içi betiklerini kullandığı için kapsam dışıdır.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class WebSecurityFilter extends OncePerRequestFilter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    static final String CSP = String.join("; ",
            "default-src 'self'",
            "script-src 'self'",
            "style-src 'self' https://fonts.googleapis.com",
            "font-src 'self' https://fonts.gstatic.com",
            "img-src 'self' data: https:",
            "connect-src 'self'",
            "object-src 'none'",
            "base-uri 'self'",
            "form-action 'self'",
            "frame-ancestors 'none'");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        if (request.getRequestURI().startsWith("/h2-console")) {
            chain.doFilter(request, response);
            return;
        }

        if (!SAFE_METHODS.contains(request.getMethod()) && "cross-site".equalsIgnoreCase(request.getHeader("Sec-Fetch-Site"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Başka bir siteden gelen değiştirici istek reddedildi.");
            return;
        }

        response.setHeader("Content-Security-Policy", CSP);
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "DENY");
        response.setHeader("Referrer-Policy", "no-referrer");
        response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=(), payment=()");
        response.setHeader("Cross-Origin-Opener-Policy", "same-origin");
        chain.doFilter(request, response);
    }
}
