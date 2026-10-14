package com.efeocakli.filmtakip.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

/**
 * Uygulamaya özgü ayarlar ({@code seans.*}); tür güvenli ve tek yerde belgelenmiş.
 *
 * <pre>
 * seans.seed.enabled=true          # boş veritabanına örnek veri yükle
 * seans.trash.retention=7d         # silinenler bu süre boyunca geri alınabilir
 * seans.catalog.enabled=true       # TVmaze / Wikipedia katalog araması
 * seans.catalog.connect-timeout=3s
 * seans.catalog.read-timeout=6s
 * </pre>
 */
@ConfigurationProperties(prefix = "seans")
public record SeansProperties(@DefaultValue Seed seed,
                              @DefaultValue Trash trash,
                              @DefaultValue Catalog catalog) {

    public record Seed(@DefaultValue("true") boolean enabled) {
    }

    public record Trash(@DefaultValue("7d") Duration retention) {
    }

    public record Catalog(@DefaultValue("true") boolean enabled,
                          @DefaultValue("3s") Duration connectTimeout,
                          @DefaultValue("6s") Duration readTimeout) {
    }
}
