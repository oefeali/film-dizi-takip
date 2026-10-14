package com.efeocakli.filmtakip.entity;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Yapım varlığı (örnek: Matrix filmi, Breaking Bad dizisi).
 * Her yapım TEK bir türe aittir (Many-To-One). Tür, platform ve izlenme durumu Enum olarak saklanır.
 * <p>
 * Girdi doğrulaması form nesnesinde ({@code MediaForm}) yapılır; varlık yalnızca veriyi ve
 * küçük türetilmiş okuma yardımcılarını taşır. Yeni (v2) sütunlar boş bırakılabilir:
 * eski veritabanları kayıp olmadan güncellenir.
 */
@Entity
@Table(name = "media", indexes = {
        @Index(name = "idx_media_status", columnList = "watch_status"),
        @Index(name = "idx_media_type", columnList = "media_type"),
        @Index(name = "idx_media_category", columnList = "category_id")
})
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", length = 20)
    private MediaType type;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    @Column(name = "watch_status", length = 20)
    private WatchStatus watchStatus;

    /** 1–10 arası kişisel puan (isteğe bağlı). */
    private Integer rating;

    // ---- Künye (v2) ----

    @Column(name = "release_year")
    private Integer releaseYear;

    /** Film için toplam süre, dizi için bölüm başına ortalama süre (dakika). */
    @Column(name = "runtime_minutes")
    private Integer runtimeMinutes;

    /** Film: yönetmen · Dizi: yaratıcı. */
    @Column(length = 150)
    private String director;

    /** Başrol oyuncuları, virgülle ayrılmış. (CAST SQL'de ayrılmış sözcük olduğu için sütun adı farklı.) */
    @Column(name = "cast_members", length = 300)
    private String castMembers;

    // ---- Dizi ilerlemesi (v2) ----

    private Integer seasons;

    @Column(name = "episodes_total")
    private Integer episodesTotal;

    @Column(name = "episodes_watched")
    private Integer episodesWatched;

    // ---- Kişisel kayıt (v2) ----

    @Column(name = "watched_on")
    private LocalDate watchedOn;

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false)
    private boolean favorite = false;

    // ---- İçerik ----

    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    @Column(length = 1000)
    private String description;

    @Column(name = "created_at")
    private Instant createdAt;

    /** Son güncelleme; ana sayfadaki "Devam ediyorsun" sıralaması için. */
    @Column(name = "updated_at")
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    public Media() {
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    // ---- Türetilmiş okuma yardımcıları (veritabanına yazılmaz) ----

    @Transient
    public boolean isSeries() {
        return type != null && type.isSeries();
    }

    /** İzlenen bölüm sayısı; boş kayıtlar 0 sayılır. */
    @Transient
    public int getWatchedEpisodeCount() {
        return episodesWatched == null ? 0 : episodesWatched;
    }

    /** Dizi ilerlemesi 0–100 arası yüzde; toplam bölüm bilinmiyorsa 0. */
    @Transient
    public int getProgressPercent() {
        if (episodesTotal == null || episodesTotal <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round(100.0 * getWatchedEpisodeCount() / episodesTotal));
    }

    /**
     * Toplam izleme süresi (dakika): izlenen filmin süresi ya da dizide izlenen bölüm × bölüm süresi.
     * İzlenmemiş yapımlar 0 döner.
     */
    @Transient
    public long getWatchedMinutes() {
        if (runtimeMinutes == null || runtimeMinutes <= 0) {
            return 0;
        }
        if (isSeries()) {
            return (long) getWatchedEpisodeCount() * runtimeMinutes;
        }
        return watchStatus == WatchStatus.IZLENDI ? runtimeMinutes : 0;
    }

    // ---- Getter / Setter ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public MediaType getType() { return type; }
    public void setType(MediaType type) { this.type = type; }

    public Platform getPlatform() { return platform; }
    public void setPlatform(Platform platform) { this.platform = platform; }

    public WatchStatus getWatchStatus() { return watchStatus; }
    public void setWatchStatus(WatchStatus watchStatus) { this.watchStatus = watchStatus; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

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

    public LocalDate getWatchedOn() { return watchedOn; }
    public void setWatchedOn(LocalDate watchedOn) { this.watchedOn = watchedOn; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
