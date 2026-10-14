package com.efeocakli.filmtakip.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Tür (kategori) varlığı. Örnek: Aksiyon, Bilim Kurgu, Drama.
 * Bir türün birden fazla yapımı olabilir; ilişki Media tarafındaki ManyToOne alanıyla kurulur.
 * Not: Önceki sürümdeki renk/ikon alanları yeni tasarımda (tek vurgu rengi) kullanılmadığı için kaldırıldı;
 * eski veritabanındaki sütunlar zararsızdır ve yok sayılır.
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tür adı boş olamaz.")
    @Size(min = 2, max = 50, message = "Tür adı 2–50 karakter arasında olmalı.")
    @Column(nullable = false)
    private String name;

    @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir.")
    @Column(length = 500)
    private String description;

    public Category() {
    }

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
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
}
