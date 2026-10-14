package com.efeocakli.filmtakip.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("WebSecurityFilter — güvenlik başlıkları ve çapraz köken koruması")
class WebSecurityFilterTest {

    private final WebSecurityFilter filter = new WebSecurityFilter();

    private MockHttpServletResponse run(MockHttpServletRequest request) throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, new MockFilterChain());
        return response;
    }

    private static MockHttpServletRequest post(String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", uri);
        request.setServerName("127.0.0.1");
        request.setServerPort(8080);
        return request;
    }

    @Test
    @DisplayName("Her yanıtta katı CSP ve koruyucu başlıklar bulunur")
    void securityHeaders() throws Exception {
        MockHttpServletResponse response = run(new MockHttpServletRequest("GET", "/"));
        assertThat(response.getHeader("Content-Security-Policy"))
                .contains("script-src 'self'", "style-src 'self'", "frame-ancestors 'none'")
                .doesNotContain("unsafe-inline", "unsafe-eval");
        assertThat(response.getHeader("X-Frame-Options")).isEqualTo("DENY");
        assertThat(response.getHeader("X-Content-Type-Options")).isEqualTo("nosniff");
        assertThat(response.getHeader("Referrer-Policy")).isEqualTo("same-origin");
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("Başka siteden gelen değiştirici istek 403 ile reddedilir")
    void rejectsCrossSiteWrites() throws Exception {
        MockHttpServletRequest request = post("/media/1/delete");
        request.addHeader("Sec-Fetch-Site", "cross-site");
        assertThat(run(request).getStatus()).isEqualTo(403);

        MockHttpServletRequest legacy = post("/media/1/delete");
        legacy.addHeader("Origin", "https://evil.example");
        assertThat(run(legacy).getStatus()).isEqualTo(403);
    }

    @Test
    @DisplayName("Aynı kökenden ya da doğrudan gelen değiştirici istek geçer")
    void allowsSameOriginWrites() throws Exception {
        MockHttpServletRequest fetchMeta = post("/media/1/delete");
        fetchMeta.addHeader("Sec-Fetch-Site", "same-origin");
        assertThat(run(fetchMeta).getStatus()).isEqualTo(200);

        MockHttpServletRequest origin = post("/media/1/delete");
        origin.addHeader("Origin", "http://127.0.0.1:8080");
        assertThat(run(origin).getStatus()).isEqualTo(200);

        assertThat(run(post("/media/1/delete")).getStatus()).isEqualTo(200);   // curl gibi başlıksız istemci
    }

    @Test
    @DisplayName("H2 konsolu CSP'den muaftır ama aynı köken çerçevesine izin verir")
    void h2Console() throws Exception {
        MockHttpServletResponse response = run(new MockHttpServletRequest("GET", "/h2-console/login.jsp"));
        assertThat(response.getHeader("Content-Security-Policy")).isNull();
        assertThat(response.getHeader("X-Frame-Options")).isEqualTo("SAMEORIGIN");
    }
}
