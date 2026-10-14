package com.efeocakli.filmtakip.api;

import com.efeocakli.filmtakip.domain.MediaRules;
import com.efeocakli.filmtakip.dto.DeletedMedia;
import com.efeocakli.filmtakip.dto.MediaState;
import com.efeocakli.filmtakip.dto.SearchHit;
import com.efeocakli.filmtakip.dto.StateChange;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.service.MediaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * Sayfadaki betiğin kullandığı JSON uç noktaları: hızlı eylemler, "Geri al", çöp kutusu, arama paleti, rastgele öneri.
 * <ul>
 *   <li>Her değiştirici eylem {@link StateChange} döner: önceki ve sonraki durum. İstemci "Geri al" için öncekini
 *       ve sonrakinin sürümünü saklar; {@code POST /api/media/{id}/restore} bu sürüm hâlâ geçerliyse uygulanır.</li>
 *   <li>Değiştirici istekler yalnızca {@code application/json} kabul eder: başka sitelerin form gönderimi
 *       (basit istek) bu uçlara ulaşamaz (ayrıca bkz. {@code WebSecurityFilter}).</li>
 *   <li>Hatalar RFC 9457 Problem Details biçimindedir (bkz. {@link ApiExceptionHandler}).</li>
 * </ul>
 */
@RestController
@RequestMapping(path = "/api", produces = APPLICATION_JSON_VALUE)
@Validated
@Tag(name = "Yapımlar", description = "Hızlı eylemler, geri alma, arama ve öneri")
public class MediaApiController {

    private static final int SEARCH_DEFAULT_LIMIT = 8;
    private static final int SEARCH_MAX_LIMIT = 20;

    private final MediaService mediaService;

    public MediaApiController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    // ───────────────────────── İstek gövdeleri ─────────────────────────

    public record StatusRequest(@NotNull(message = "Durum belirtilmeli.") WatchStatus status) {
    }

    public record FavoriteRequest(@NotNull(message = "Favori değeri belirtilmeli.") Boolean favorite) {
    }

    /** {@code rating} null ise puan temizlenir. */
    public record RatingRequest(@Min(value = MediaRules.RATING_MIN, message = "Puan 1 ile 10 arasında olmalı.")
                                @Max(value = MediaRules.RATING_MAX, message = "Puan 1 ile 10 arasında olmalı.")
                                Integer rating) {
    }

    public record NotesRequest(@Size(max = MediaRules.NOTES_MAX, message = "Not en fazla 2000 karakter olabilir.")
                               String notes) {
    }

    /** İzlenen bölüm sayısı (mutlak): aynı istek iki kez gelse de sonuç aynıdır. */
    public record ProgressRequest(@NotNull(message = "İzlenen bölüm sayısı belirtilmeli.")
                                  @Min(value = 0, message = "İzlenen bölüm sayısı negatif olamaz.")
                                  @Max(value = MediaRules.EPISODES_MAX, message = "Bölüm sayısı çok büyük.")
                                  Integer episodesWatched) {
    }

    /** {@code date} null ise bugün yazılır. */
    public record WatchedOnRequest(LocalDate date) {
    }

    /** "Geri al": hedef durum ve eylemden sonra dönen sürüm (arada başka değişiklik olduysa 409). */
    public record RestoreRequest(@NotNull(message = "Geri yüklenecek durum belirtilmeli.") @Valid MediaState target,
                                 @NotNull(message = "Sürüm belirtilmeli.") Long expectedVersion) {
    }

    // ───────────────────────── Hızlı eylemler ─────────────────────────

    @Operation(summary = "Durumu ayarla", description = "Bağlı alanlar (bölüm ilerlemesi, izleme tarihi) kurallara göre düzenlenir.")
    @PostMapping(path = "/media/{id}/status", consumes = APPLICATION_JSON_VALUE)
    public StateChange status(@PathVariable Long id, @Valid @RequestBody StatusRequest body) {
        return mediaService.setStatus(id, body.status());
    }

    @Operation(summary = "Durumu bir adım ilerlet", description = "İzlenecek → İzleniyor → İzlendi → İzlenecek. Gövde: {}")
    @PostMapping(path = "/media/{id}/cycle", consumes = APPLICATION_JSON_VALUE)
    public StateChange cycle(@PathVariable Long id) {
        return mediaService.cycleStatus(id);
    }

    @Operation(summary = "Favori işaretini ayarla")
    @PostMapping(path = "/media/{id}/favorite", consumes = APPLICATION_JSON_VALUE)
    public StateChange favorite(@PathVariable Long id, @Valid @RequestBody FavoriteRequest body) {
        return mediaService.setFavorite(id, body.favorite());
    }

    @Operation(summary = "Puanı ayarla", description = "1–10; null puanı temizler.")
    @PostMapping(path = "/media/{id}/rating", consumes = APPLICATION_JSON_VALUE)
    public StateChange rating(@PathVariable Long id, @Valid @RequestBody RatingRequest body) {
        return mediaService.setRating(id, body.rating());
    }

    @Operation(summary = "Kişisel notu kaydet")
    @PutMapping(path = "/media/{id}/notes", consumes = APPLICATION_JSON_VALUE)
    public StateChange notes(@PathVariable Long id, @Valid @RequestBody NotesRequest body) {
        return mediaService.setNotes(id, body.notes());
    }

    @Operation(summary = "Dizi ilerlemesini ayarla", description = "İzlenen bölüm sayısı (mutlak); durum ilerlemeye göre güncellenir.")
    @PostMapping(path = "/media/{id}/progress", consumes = APPLICATION_JSON_VALUE)
    public StateChange progress(@PathVariable Long id, @Valid @RequestBody ProgressRequest body) {
        return mediaService.setProgress(id, body.episodesWatched());
    }

    @Operation(summary = "İzleme tarihini ayarla", description = "Yalnızca İzlendi durumunda; gelecek tarih olamaz.")
    @PostMapping(path = "/media/{id}/watched-on", consumes = APPLICATION_JSON_VALUE)
    public StateChange watchedOn(@PathVariable Long id, @RequestBody WatchedOnRequest body) {
        return mediaService.setWatchedOn(id, body.date());
    }

    @Operation(summary = "Son hızlı eylemi geri al",
            description = "Yalnızca yapım o eylemden bu yana değişmediyse uygulanır; aksi halde 409 (code: STALE_STATE).")
    @PostMapping(path = "/media/{id}/restore", consumes = APPLICATION_JSON_VALUE)
    public StateChange restore(@PathVariable Long id, @Valid @RequestBody RestoreRequest body) {
        return mediaService.restore(id, body.target(), body.expectedVersion());
    }

    // ───────────────────────── Çöp kutusu ─────────────────────────

    @Operation(summary = "Yapımı sil (çöp kutusuna taşı)", description = "Belirli süre içinde undelete ile geri alınabilir.")
    @DeleteMapping("/media/{id}")
    public DeletedMedia delete(@PathVariable Long id) {
        return mediaService.delete(id);
    }

    @Operation(summary = "Silinen yapımı geri getir", description = "Aynı kimlikle geri gelir; tekrar çağrılması zararsızdır.")
    @PostMapping(path = "/media/{id}/undelete", consumes = APPLICATION_JSON_VALUE)
    public SearchHit undelete(@PathVariable Long id) {
        return SearchHit.of(mediaService.undelete(id));
    }

    // ───────────────────────── Arama paleti ve rastgele öneri ─────────────────────────

    @Operation(summary = "Kütüphanede ara", description = "Başlık, yönetmen ve oyunculara göre; Türkçe karakter duyarsız.")
    @GetMapping("/search")
    public List<SearchHit> search(@RequestParam(name = "q", defaultValue = "") String q,
                                  @RequestParam(name = "limit", defaultValue = "" + SEARCH_DEFAULT_LIMIT) int limit) {
        return mediaService.quickSearch(q, Math.min(Math.max(limit, 1), SEARCH_MAX_LIMIT));
    }

    @Operation(summary = "İzleme listesinden rastgele öneri", description = "Liste boşsa 204.")
    @GetMapping("/random")
    public ResponseEntity<SearchHit> random(@RequestParam(name = "type", required = false) MediaType type,
                                            @RequestParam(name = "maxMinutes", required = false)
                                            @Min(1) Integer maxMinutes,
                                            @RequestParam(name = "exclude", required = false) Long exclude) {
        return mediaService.pickRandom(type, maxMinutes, exclude)
                .map(m -> ResponseEntity.ok(SearchHit.of(m)))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
