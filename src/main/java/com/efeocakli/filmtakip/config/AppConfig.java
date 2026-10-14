package com.efeocakli.filmtakip.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.validation.autoconfigure.ValidationConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Genel yapılandırma: saat kaynağı, uygulama ayarları ve zamanlanmış işler (çöp kutusu temizliği).
 */
@Configuration
@EnableScheduling
@EnableConfigurationProperties(SeansProperties.class)
public class AppConfig {

    /**
     * Tüm tarih hesaplarının tek saat kaynağı (testlerde sabit saat). Saat dilimi sunucunun ayarından bağımsızdır:
     * "bugün" Türkiye saatine göre hesaplanır ({@code seans.zone}).
     */
    @Bean
    public Clock clock(@Value("${seans.zone:Europe/Istanbul}") ZoneId zone) {
        return Clock.system(zone);
    }

    /** Bean Validation da ({@code @PastOrPresent} vb.) aynı saati kullansın. */
    @Bean
    public ValidationConfigurationCustomizer validationClock(Clock clock) {
        return configuration -> configuration.clockProvider(() -> clock);
    }
}
