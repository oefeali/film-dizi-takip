package com.efeocakli.filmtakip.entity;

import com.efeocakli.filmtakip.domain.EpisodeMap;
import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.util.TextFolding;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/**
 * Yapım varlığı (örnek: Matrix filmi, Breaking Bad dizisi).
 * <p>
 * Şema Flyway ile yönetilir ({@code db/migration}); Hibernate yalnızca doğrular ({@code ddl-auto=validate}).
 * Girdi doğrulaması form nesnesinde ({@code MediaForm}) yapılır; varlık veriyi, tutarlılık için gereken küçük
 * türetilmiş okuma yardımcılarını ve dizi ilerlemesinin sezon/bölüm hesabını taşır.
 * <p>
 * <b>Yumuşak silme:</b> silinen yapımın {@code deletedAt} alanı doldurulur; {@link SQLRestriction} sayesinde
 * silinmiş kayıtlar tüm sorgularda görünmez. "Geri al" alanı temizler; bir haftadan eski silinmişler kalıcı olarak
 * temizlenir (bkz. {@code TrashPurger}).
 */
@Entity
@Table(name = "media")
@SQLRestriction("deleted_at IS NULL")
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** İyimser kilit: aynı kaydın iki sekmeden eşzamanlı güncellenmesinde sonuncunun sessizce ezmesini önler. */
    @Version
    private long version;

    @Column(nullable = false, length = 150)
    private String title;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "media_type", nullable = false, length = 10)
    private MediaType type;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Platform platform = Platform.DIGER;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "watch_status", nullable = false, length = 12)
    private WatchStatus watchStatus = WatchStatus.IZLENECEK;

    /** 1–10 arası kişisel puan (isteğe bağlı). */
    private Integer rating;

    // ---- Künye ----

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

    // ---- Dizi ilerlemesi ----

    private Integer seasons;

    @Column(name = "episodes_total")
    private Integer episodesTotal;

    @Column(name = "episodes_watched")
    private Integer episodesWatched;

    /** Sezon başına bölüm sayıları, virgülle ayrılmış ("10,10,8"); bilinmiyorsa boş. */
    @Column(name = "season_episodes", length = 400)
    private String seasonEpisodes;

    // ---- Kişisel kayıt ----

    @Column(name = "watched_on")
    private LocalDate watchedOn;

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false)
    private boolean favorite = false;

    // ---- İçerik ----

    @Column(name = "poster_url", length = 500)
    private String posterUrl;

    /** Detay sayfasının sahne görseli (geniş kare); bilinmiyorsa boş. */
    @Column(name = "backdrop_url", length = 500)
    private String backdropUrl;

    @Column(length = 1000)
    private String description;

    /** Harici katalog kimliği ("tvmaze:169", "wikidata:Q25188"); elle eklenenlerde boş. */
    @Column(name = "external_id", length = 40)
    private String externalId;

    /** Türkçe-duyarlı arama anahtarı (başlık + yönetmen + oyuncular, katlanmış); her kayıtta yeniden hesaplanır. */
    @Column(name = "search_text", length = 700)
    private String searchText;

    // ---- Denetim ----

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    /** Son güncelleme; ana sayfadaki "Devam ediyorsun" sıralaması için. */
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    public Media() {
    }

    /**
     * Zaman damgaları servis katmanında enjekte edilen {@code Clock} ile yazılır (test edilebilirlik);
     * burada yalnızca boş kalmasınlar diye yedek değer verilir. Arama anahtarı her yazımda yeniden hesaplanır.
     */
    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        refreshSearchText();
    }

    @PreUpdate
    void onUpdate() {
        refreshSearchText();
    }

    private void refreshSearchText() {
        String folded = TextFolding.fold(String.join(" ",
                title == null ? "" : title,
                director == null ? "" : director,
                castMembers == null ? "" : castMembers));
        searchText = folded.length() > 700 ? folded.substring(0, 700) : folded;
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

    /** Sezon başına bölüm sayıları; bilinmiyorsa boş liste. */
    @Transient
    public List<Integer> getSeasonEpisodeCounts() {
        return EpisodeMap.parse(seasonEpisodes);
    }

    /** Sezon/bölüm haritası (bilinmiyorsa boş harita): izleme konumu ve "sıradaki bölüm" hesabı. */
    @Transient
    public EpisodeMap getEpisodeMap() {
        return new EpisodeMap(getSeasonEpisodeCounts(), getWatchedEpisodeCount());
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

    @Transient
    public boolean isDeleted() {
        return deletedAt != null;
    }

    // ---- Getter / Setter ----

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getVersion() { return version; }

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

    public String getSeasonEpisodes() { return seasonEpisodes; }
    public void setSeasonEpisodes(String seasonEpisodes) { this.seasonEpisodes = seasonEpisodes; }

    public LocalDate getWatchedOn() { return watchedOn; }
    public void setWatchedOn(LocalDate watchedOn) { this.watchedOn = watchedOn; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getBackdropUrl() { return backdropUrl; }
    public void setBackdropUrl(String backdropUrl) { this.backdropUrl = backdropUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getSearchText() { return searchText; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
}
