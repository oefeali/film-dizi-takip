package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.service.MediaService;
import com.efeocakli.filmtakip.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Ana sayfa: "Bu akşam" sahnesi (en son devam edilen yapım) ve keşif rafları — devam ettiklerim, sıradakiler,
 * son izlenenler. Raflar gerçek veriden gelir; veri yoksa şablon boş durum gösterir.
 */
@Controller
public class DashboardController {

    private static final int CONTINUE_LIMIT = 9;
    private static final int SHELF_LIMIT = 14;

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
        List<Media> watching = mediaService.continueWatching(CONTINUE_LIMIT);
        model.addAttribute("today", LocalDate.now(clock));
        model.addAttribute("spotlight", watching.isEmpty() ? null : watching.get(0));
        model.addAttribute("continueWatching", watching.size() > 1 ? watching.subList(1, watching.size()) : List.of());
        model.addAttribute("upNext", mediaService.upNext(SHELF_LIMIT));
        model.addAttribute("recentlyWatched", mediaService.recentlyWatched(SHELF_LIMIT));
        model.addAttribute("stats", statsService.compute());
        return "index";
    }
}
