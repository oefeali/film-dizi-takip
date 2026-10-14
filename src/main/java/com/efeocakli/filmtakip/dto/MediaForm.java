package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.domain.MediaRules;
import com.efeocakli.filmtakip.entity.Media;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Ekle/düzenle formunun bağlandığı nesne. Varlığa doğrudan bağlanmak yerine yalnızca düzenlenebilir alanları taşır
 * (istenmeyen alanların formdan ezilmesini önler). {@code version} gizli alandır: form açıkken yapım başka bir
 * sekmede değişirse kayıt reddedilir ve kullanıcı uyarılır.
 */
public class MediaForm {

    private static final String HTTPS_URL = "^$|^https://\\S+$";

    private Long id;

    private Long version;

    @NotBlank(message = "Başlığı yaz.")
    @Size(max = MediaRules.TITLE_MAX, message = "Başlık en fazla 150 karakter olabilir.")
    private String title;

    @NotNull(message = "Film mi dizi mi olduğunu seç.")
    private MediaType type = MediaType.FILM;

    @Min(value = MediaRules.YEAR_MIN, message = "Yıl 1888'den küçük olamaz.")
    @Max(value = MediaRules.YEAR_MAX, message = "Yıl 2100'den büyük olamaz.")
    private Integer releaseYear;

    @Min(value = 1, message = "Süre en az 1 dakika olmalı.")
    @Max(value = MediaRules.RUNTIME_MAX, message = "Süre en fazla 1500 dakika olabilir.")
    private Integer runtimeMinutes;

    @Size(max = 150, message = "Bu alan en fazla 150 karakter olabilir.")
    private String director;

    @Size(max = 300, message = "Oyuncu listesi en fazla 300 karakter olabilir.")
    private String castMembers;

    @Min(value = 1, message = "Sezon sayısı en az 1 olmalı.")
    @Max(value = 200, message = "Sezon sayısı en fazla 200 olabilir.")
    private Integer seasons;

    @Min(value = 1, message = "Bölüm sayısı en az 1 olmalı.")
    @Max(value = MediaRules.EPISODES_MAX, message = "Bölüm sayısı en fazla 10000 olabilir.")
    private Integer episodesTotal;

    @Min(value = 0, message = "İzlenen bölüm sayısı negatif olamaz.")
    @Max(value = MediaRules.EPISODES_MAX, message = "İzlenen bölüm sayısı en fazla 10000 olabilir.")
    private Integer episodesWatched;

    /** Sezon başına bölüm sayıları: "10,10,8". Katalogdan seçilince dolar; elle de yazılabilir. */
    @Size(max = 400, message = "Sezon listesi çok uzun.")
    @Pattern(regexp = "^$|^\\d{1,3}(,\\d{1,3})*$", message = "Sezonları virgülle ayrılmış bölüm sayıları olarak yaz: 10,10,8")
    private String seasonEpisodes;

    @NotNull(message = "Platform seç.")
    private Platform platform = Platform.DIGER;

    @NotNull(message = "İzlenme durumunu seç.")
    private WatchStatus watchStatus = WatchStatus.IZLENECEK;

    @Min(value = MediaRules.RATING_MIN, message = "Puan en az 1 olmalı.")
    @Max(value = MediaRules.RATING_MAX, message = "Puan en fazla 10 olabilir.")
    private Integer rating;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "İzleme tarihi gelecekte olamaz.")
    private LocalDate watchedOn;

    private boolean favorite;

    @Size(max = 500, message = "Afiş bağlantısı en fazla 500 karakter olabilir.")
    @Pattern(regexp = HTTPS_URL, message = "Afiş bağlantısı https:// ile başlamalı.")
    private String posterUrl;

    @Size(max = 500, message = "Sahne görseli bağlantısı en fazla 500 karakter olabilir.")
    @Pattern(regexp = HTTPS_URL, message = "Sahne görseli bağlantısı https:// ile başlamalı.")
    private String backdropUrl;

    @Size(max = MediaRules.DESCRIPTION_MAX, message = "Özet en fazla 1000 karakter olabilir.")
    private String description;

    @Size(max = MediaRules.NOTES_MAX, message = "Not en fazla 2000 karakter olabilir.")
    private String notes;

    @Size(max = 40)
    @Pattern(regexp = "^$|^(tvmaze|wikidata):[A-Za-z0-9]+$", message = "Katalog kimliği geçersiz.")
    private String externalId;

    @NotNull(message = "Bir tür seç.")
    private Long categoryId;

    /** Çapraz alan doğrulaması: izlenen bölüm toplamı aşamaz. */
    @AssertTrue(message = "İzlenen bölüm sayısı toplam bölüm sayısından fazla olamaz.")
    public boolean isEpisodeProgressValid() {
        return episodesTotal == null || episodesWatched == null || episodesWatched <= episodesTotal;
    }

    /** Mevcut bir yapımdan form oluşturur (düzenleme ekranı). */
    public static MediaForm from(Media m) {
        MediaForm f = new MediaForm();
        f.id = m.getId();
        f.version = m.getVersion();
        f.title = m.getTitle();
        f.type = m.getType();
        f.releaseYear = m.getReleaseYear();
        f.runtimeMinutes = m.getRuntimeMinutes();
        f.director = m.getDirector();
        f.castMembers = m.getCastMembers();
        f.seasons = m.getSeasons();
        f.episodesTotal = m.getEpisodesTotal();
        f.episodesWatched = m.getEpisodesWatched();
        f.seasonEpisodes = m.getSeasonEpisodes();
        f.platform = m.getPlatform();
        f.watchStatus = m.getWatchStatus();
        f.rating = m.getRating();
        f.watchedOn = m.getWatchedOn();
        f.favorite = m.isFavorite();
        f.posterUrl = m.getPosterUrl();
        f.backdropUrl = m.getBackdropUrl();
        f.description = m.getDescription();
        f.notes = m.getNotes();
        f.externalId = m.getExternalId();
        f.categoryId = m.getCategory() == null ? null : m.getCategory().getId();
        return f;
    }

    /** Form değerlerini varlığa yazar (tür ilişkisini ve tutarlılık kurallarını çağıran taraf uygular). */
    public void applyTo(Media m) {
        m.setTitle(title);
        m.setType(type);
        m.setReleaseYear(releaseYear);
        m.setRuntimeMinutes(runtimeMinutes);
        m.setDirector(director);
        m.setCastMembers(castMembers);
        m.setSeasons(seasons);
        m.setEpisodesTotal(episodesTotal);
        m.setEpisodesWatched(episodesWatched);
        m.setSeasonEpisodes(seasonEpisodes);
        m.setPlatform(platform);
        m.setWatchStatus(watchStatus);
        m.setRating(rating);
        m.setWatchedOn(watchedOn);
        m.setFavorite(favorite);
        m.setPosterUrl(posterUrl);
        m.setBackdropUrl(backdropUrl);
        m.setDescription(description);
        m.setNotes(notes);
        m.setExternalId(externalId);
    }

    public boolean isNew() {
        return id == null;
    }

    // ---- Getter / Setter ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public MediaType getType() { return type; }
    public void setType(MediaType type) { this.type = type; }

    public Integer getReleaseYear() { return releaseYear; }
    public void setReleaseYear(Integer releaseYear) { this.releaseYear = releaseYear; }

    public Integer getRuntimeMinutes() { return runtimeMinutes; }
    public void setRuntimeMinutes(Integer runtimeMinutes) { this.runtimeMinutes = runtimeMinutes; }

    public String getDirector() { return director; }
    public void setDirector(String director) { this.director = director; }

    public String getCastMembers() { return castMembers; }
    public void setCastMembers(String castMembers) { this.castMembers = castMembers; }

    public Integer getSeasons() { return seasons; }
    public void setSeasons(Integer seasons) { this.seasons = seasons; }

    public Integer getEpisodesTotal() { return episodesTotal; }
    public void setEpisodesTotal(Integer episodesTotal) { this.episodesTotal = episodesTotal; }

    public Integer getEpisodesWatched() { return episodesWatched; }
    public void setEpisodesWatched(Integer episodesWatched) { this.episodesWatched = episodesWatched; }

    public String getSeasonEpisodes() { return seasonEpisodes; }
    public void setSeasonEpisodes(String seasonEpisodes) { this.seasonEpisodes = seasonEpisodes; }

    public Platform getPlatform() { return platform; }
    public void setPlatform(Platform platform) { this.platform = platform; }

    public WatchStatus getWatchStatus() { return watchStatus; }
    public void setWatchStatus(WatchStatus watchStatus) { this.watchStatus = watchStatus; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public LocalDate getWatchedOn() { return watchedOn; }
    public void setWatchedOn(LocalDate watchedOn) { this.watchedOn = watchedOn; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getBackdropUrl() { return backdropUrl; }
    public void setBackdropUrl(String backdropUrl) { this.backdropUrl = backdropUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
}
