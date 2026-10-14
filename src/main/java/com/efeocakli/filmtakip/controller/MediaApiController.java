package com.efeocakli.filmtakip.controller;

import com.efeocakli.filmtakip.dto.MediaSnapshot;
import com.efeocakli.filmtakip.dto.MediaState;
import com.efeocakli.filmtakip.dto.SearchHit;
import com.efeocakli.filmtakip.dto.StateChange;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.service.MediaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 * Sayfadaki betiğin kullandığı JSON uç noktaları (hızlı eylemler, arama paleti, rastgele öneri).
 * <p>
 * Her değiştirici eylem {@link StateChange} döner: değişiklikten önceki ve sonraki durum.
 * İstemci "Geri al" için önceki durumu saklar ve {@code POST /api/media/{id}/restore} ile geri yükler.
 * Yalnızca {@code application/json} kabul edilir (basit bir CSRF savunması; ayrıca bkz. WebSecurityFilter).
 */
@RestController
@RequestMapping("/api")
public class MediaApiController {

    private final MediaService mediaService;

    public MediaApiController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    // ───────────────────────── Hızlı eylemler ─────────────────────────

    public record StatusRequest(@NotNull(message = "Durum belirtilmeli.") WatchStatus status) {
    }

    public record FavoriteRequest(boolean favorite) {
    }

    /** {@code rating} null ise puan temizlenir. */
    public record RatingRequest(@Min(1) @Max(10) Integer rating) {
    }

    public record NotesRequest(String notes) {
    }

    public record EpisodeRequest(@Min(-100) @Max(100) int delta) {
    }

    public record WatchedOnRequest(LocalDate date) {
    }

    @PostMapping("/media/{id}/status")
    public StateChange status(@PathVariable Long id, @Valid @RequestBody StatusRequest body) {
        return mediaService.setStatus(id, body.status());
    }

    /** İzlenecek → izleniyor → izlendi → izlenecek döngüsünde bir adım. */
    @PostMapping("/media/{id}/cycle")
    public StateChange cycle(@PathVariable Long id) {
        return mediaService.cycleStatus(id);
    }

    @PostMapping("/media/{id}/favorite")
    public StateChange favorite(@PathVariable Long id, @RequestBody FavoriteRequest body) {
        return mediaService.setFavorite(id, body.favorite());
    }

    @PostMapping("/media/{id}/rating")
    public StateChange rating(@PathVariable Long id, @Valid @RequestBody RatingRequest body) {
        return mediaService.setRating(id, body.rating());
    }

    @PutMapping("/media/{id}/notes")
    public StateChange notes(@PathVariable Long id, @RequestBody NotesRequest body) {
        return mediaService.setNotes(id, body.notes());
    }

    @PostMapping("/media/{id}/episode")
    public StateChange episode(@PathVariable Long id, @Valid @RequestBody EpisodeRequest body) {
        return mediaService.advanceEpisode(id, body.delta());
    }

    /** "Geri al": önceki durumu olduğu gibi geri yükler. */
    @PostMapping("/media/{id}/restore")
    public StateChange restore(@PathVariable Long id, @RequestBody MediaState body) {
        return mediaService.restore(id, body);
    }

    /** {@code date} null ise izleme tarihi temizlenir. */
    @PostMapping("/media/{id}/watched-on")
    public StateChange watchedOn(@PathVariable Long id, @RequestBody WatchedOnRequest body) {
        return mediaService.setWatchedOn(id, body.date());
    }

    /** Siler ve silinen kaydın anlık görüntüsünü döner; istemci "Geri al" için bunu saklar. */
    @DeleteMapping("/media/{id}")
    public MediaSnapshot delete(@PathVariable Long id) {
        return mediaService.deleteWithSnapshot(id);
    }

    /** "Geri al" (silme): anlık görüntüden kaydı yeniden oluşturur; yeni kayıt özeti döner. */
    @PostMapping("/media/restore-deleted")
    @ResponseStatus(HttpStatus.CREATED)
    public SearchHit restoreDeleted(@RequestBody MediaSnapshot body) {
        return SearchHit.of(mediaService.restoreDeleted(body));
    }

    // ───────────────────────── Arama paleti ve rastgele öneri ─────────────────────────

    @GetMapping("/search")
    public List<SearchHit> search(@RequestParam(name = "q", defaultValue = "") String q,
                                  @RequestParam(name = "limit", defaultValue = "8") int limit) {
        return mediaService.quickSearch(q, Math.min(Math.max(limit, 1), 20));
    }

    /** İzleme listesinden rastgele öneri; liste boşsa 204. */
    @GetMapping("/random")
    public ResponseEntity<SearchHit> random(@RequestParam(name = "type", required = false) String type,
                                            @RequestParam(name = "maxMinutes", required = false) Integer maxMinutes,
                                            @RequestParam(name = "exclude", required = false) Long exclude) {
        return mediaService.pickRandom(MediaType.parse(type), maxMinutes, exclude)
                .map(m -> ResponseEntity.ok(SearchHit.of(m)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
