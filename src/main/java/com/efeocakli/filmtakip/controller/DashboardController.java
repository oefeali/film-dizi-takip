package com.efeocakli.filmtakip.controller;

import com.efeocakli.filmtakip.service.MediaService;
import com.efeocakli.filmtakip.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Ana sayfa. Birden fazla "keşif rafı" gösterir: devam ettiklerim, sıradakiler, son izlenenler.
 * Raflar gerçek veriden gelir; veri yoksa şablon boş durum gösterir.
 */
@Controller
public class DashboardController {

    private final MediaService mediaService;
    private final StatsService statsService;
    private final Clock clock;

    public DashboardController(MediaService mediaService, StatsService statsService, Clock clock) {
        this.mediaService = mediaService;
        this.statsService = statsService;
        this.clock = clock;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("today", LocalDate.now(clock));
        model.addAttribute("continueWatching", mediaService.continueWatching(6));
        model.addAttribute("upNext", mediaService.upNext(12));
        model.addAttribute("recentlyWatched", mediaService.recentlyWatched(12));
        model.addAttribute("stats", statsService.compute());
        return "index";
    }
}
