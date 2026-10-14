package com.efeocakli.filmtakip.service;

import com.efeocakli.filmtakip.config.SeansProperties;
import com.efeocakli.filmtakip.repository.MediaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/**
 * Çöp kutusu temizliği: {@code seans.trash.retention} süresinden (varsayılan 7 gün) önce silinmiş yapımları
 * kalıcı olarak siler. Kişisel uygulama her gece açık olmayabileceği için açılışta da bir kez çalışır.
 */
@Component
public class TrashPurger {

    private static final Logger log = LoggerFactory.getLogger(TrashPurger.class);

    private final MediaRepository mediaRepository;
    private final SeansProperties properties;
    private final Clock clock;

    public TrashPurger(MediaRepository mediaRepository, SeansProperties properties, Clock clock) {
        this.mediaRepository = mediaRepository;
        this.properties = properties;
        this.clock = clock;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void onStartup() {
        purge();
    }

    @Scheduled(cron = "${seans.trash.purge-cron:0 30 3 * * *}")
    @Transactional
    public int purge() {
        Instant cutoff = Instant.now(clock).minus(properties.trash().retention());
        int removed = mediaRepository.purgeDeletedBefore(cutoff);
        if (removed > 0) {
            log.info("Çöp kutusu temizlendi: {} yapım kalıcı olarak silindi.", removed);
        }
        return removed;
    }
}
