package com.efeocakli.filmtakip.web;

import com.efeocakli.filmtakip.service.StatsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** İstatistikler sayfası: toplam izleme süresi, aylık etkinlik ve dağılımlar. */
@Controller
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public String stats(Model model) {
        model.addAttribute("stats", statsService.compute());
        return "stats";
    }
}
