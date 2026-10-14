package com.efeocakli.filmtakip.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * Kategori varligi (Ornek: Aksiyon, Bilim Kurgu, Drama).
 * Bir kategorinin BIRDEN FAZLA medyasi olabilir -> One-To-Many iliskisi.
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Kategori adi bos olamaz")
    @Size(min = 2, max = 50, message = "Kategori adi 2-50 karakter arasinda olmalidir")
    @Column(nullable = false)
    private String name;

    @Size(max = 500, message = "Aciklama en fazla 500 karakter olabilir")
    @Column(length = 500)
    private String description;

    // Poster kartlarinda kullanilan gradyan CSS sinifi (orn. "cat-aksiyon").
    @Column(length = 40)
    private String colorClass = "cat-default";

    // Poster kartlarinda gosterilen Bootstrap ikon sinifi (orn. "bi-lightning-charge-fill").
    @Column(length = 40)
    private String icon = "bi-film";

    /**
     * Bir kategoriye bagli film/diziler.
     * mappedBy = "category": iliskinin sahibi Media tarafindaki 'category' alanidir.
     * cascade = ALL: kategori silinince bagli medyalar da otomatik silinir.
     */
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    private List<Media> mediaList = new ArrayList<>();

    public Category() {
    }

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public Category(String name, String description, String colorClass, String icon) {
        this.name = name;
        this.description = description;
        this.colorClass = colorClass;
        this.icon = icon;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColorClass() { return colorClass; }
    public void setColorClass(String colorClass) { this.colorClass = colorClass; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public List<Media> getMediaList() {
        return mediaList;
    }

    public void setMediaList(List<Media> mediaList) {
        this.mediaList = mediaList;
    }
}
