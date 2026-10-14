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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Medya varligi (Ornek: Matrix filmi, Breaking Bad dizisi).
 * Her medya TEK bir kategoriye aittir -> Many-To-One iliskisi.
 * Tur, platform ve izlenme durumu Enum olarak saklanir (tip guvenligi).
 */
@Entity
@Table(name = "media")
public class Media {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Baslik bos olamaz")
    @Size(max = 150, message = "Baslik en fazla 150 karakter olabilir")
    @Column(nullable = false)
    private String title;

    @NotNull(message = "Tur secilmelidir")
    @Enumerated(EnumType.STRING)
    @Column(name = "media_type", length = 20)
    private MediaType type;

    @NotNull(message = "Platform secilmelidir")
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Platform platform;

    @NotNull(message = "Izlenme durumu secilmelidir")
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private WatchStatus watchStatus;

    @Min(value = 1, message = "Puan en az 1 olabilir")
    @Max(value = 10, message = "Puan en fazla 10 olabilir")
    private Integer rating; // 1 - 10 arasi puan (opsiyonel)

    // Afis (poster) gorsel adresi - opsiyonel.
    @Column(length = 500)
    private String posterUrl;

    // Kisa aciklama - detay modal penceresinde gosterilir.
    @Column(length = 1000)
    private String description;

    // Favorilere eklenip eklenmedigini belirtir.
    @Column(nullable = false)
    private boolean favorite = false;

    /**
     * Medyanin bagli oldugu kategori.
     * Iliskinin sahibi bu taraftir; category_id yabanci anahtar sutununu olusturur.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    public Media() {
    }

    public Media(String title, MediaType type, Platform platform, WatchStatus watchStatus,
                 Integer rating, Category category) {
        this.title = title;
        this.type = type;
        this.platform = platform;
        this.watchStatus = watchStatus;
        this.rating = rating;
        this.category = category;
    }

    public Media(String title, MediaType type, Platform platform, WatchStatus watchStatus,
                 Integer rating, Category category, String posterUrl) {
        this(title, type, platform, watchStatus, rating, category);
        this.posterUrl = posterUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public MediaType getType() {
        return type;
    }

    public void setType(MediaType type) {
        this.type = type;
    }

    public Platform getPlatform() {
        return platform;
    }

    public void setPlatform(Platform platform) {
        this.platform = platform;
    }

    public WatchStatus getWatchStatus() {
        return watchStatus;
    }

    public void setWatchStatus(WatchStatus watchStatus) {
        this.watchStatus = watchStatus;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isFavorite() { return favorite; }
    public void setFavorite(boolean favorite) { this.favorite = favorite; }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
