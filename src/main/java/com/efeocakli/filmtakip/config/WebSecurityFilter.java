package com.efeocakli.filmtakip.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

/**
 * Web güvenliği için hafif bir filtre (tek kullanıcılı, girişsiz uygulamada Spring Security gerektirmez):
 * <ol>
 *   <li><b>Güvenlik başlıkları</b> (her yanıtta, reddedilenler dahil): katı Content-Security-Policy (satır içi betik ve
 *       stil yok, yazı tipleri yerel), çerçeveye alınmayı engelleme, MIME koklamayı kapatma, Referrer-Policy.</li>
 *   <li><b>Çapraz köken istek koruması (CSRF):</b> değiştirici istekler (POST/PUT/PATCH/DELETE) yalnızca uygulamanın
 *       kendi sayfalarından kabul edilir. Tarayıcının {@code Sec-Fetch-Site} başlığı varsa yalnızca {@code same-origin}
 *       ve {@code none} kabul edilir ({@code same-site} reddedilir: aynı bilgisayarda başka porttaki bir sayfa da
 *       "aynı site"dir). Başlık yoksa (eski tarayıcı) {@code Origin} kendi kökenimizle karşılaştırılır. İkisi de yoksa
 *       istek tarayıcıdan gelmiyordur (ör. curl) ve kabul edilir; tarayıcı dışı istemci zaten bu bilgisayardadır
 *       (uygulama varsayılan olarak yalnızca 127.0.0.1'i dinler).</li>
 * </ol>
 * H2 konsolu ({@code /h2-console}, yalnızca dev profilinde) kendi satır içi betiklerini kullandığı için CSP'den muaftır;
 * CSRF denetiminden muaf değildir.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class WebSecurityFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(WebSecurityFilter.class);

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");
    private static final Set<String> TRUSTED_FETCH_SITES = Set.of("same-origin", "none");

    static final String CSP = String.join("; ",
            "default-src 'self'",
            "script-src 'self'",
            "style-src 'self'",
            "font-src 'self'",
            "img-src 'self' data: https:",
            "connect-src 'self'",
            "object-src 'none'",
            "base-uri 'self'",
            "form-action 'self'",
            "frame-ancestors 'none'");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        boolean h2Console = request.getRequestURI().startsWith("/h2-console");
        if (!h2Console) {
            response.setHeader("Content-Security-Policy", CSP);
            response.setHeader("X-Frame-Options", "DENY");
        } else {
            response.setHeader("X-Frame-Options", "SAMEORIGIN");
        }
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("Referrer-Policy", "same-origin");
        response.setHeader("Permissions-Policy", "camera=(), microphone=(), geolocation=(), payment=()");
        response.setHeader("Cross-Origin-Opener-Policy", "same-origin");

        if (!SAFE_METHODS.contains(request.getMethod()) && !isTrustedWrite(request)) {
            log.warn("Çapraz köken değiştirici istek reddedildi: {} {} (Sec-Fetch-Site={}, Origin={})",
                    request.getMethod(), request.getRequestURI(),
                    request.getHeader("Sec-Fetch-Site"), request.getHeader("Origin"));
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Başka bir siteden gelen değiştirici istek reddedildi.");
            return;
        }
        chain.doFilter(request, response);
    }

    static boolean isTrustedWrite(HttpServletRequest request) {
        String site = request.getHeader("Sec-Fetch-Site");
        if (site != null) {
            return TRUSTED_FETCH_SITES.contains(site.toLowerCase(Locale.ROOT));
        }
        String origin = request.getHeader("Origin");
        if (origin == null) {
            return true;
        }
        return origin.equalsIgnoreCase(ownOrigin(request));
    }

    private static String ownOrigin(HttpServletRequest request) {
        int port = request.getServerPort();
        boolean defaultPort = ("http".equalsIgnoreCase(request.getScheme()) && port == 80)
                || ("https".equalsIgnoreCase(request.getScheme()) && port == 443);
        return request.getScheme() + "://" + request.getServerName() + (defaultPort ? "" : ":" + port);
    }
}
