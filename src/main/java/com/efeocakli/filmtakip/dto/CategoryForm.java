package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Tür ekle/düzenle formu (varlık web katmanına doğrudan bağlanmaz). */
public class CategoryForm {

    private Long id;

    @NotBlank(message = "Tür adını yaz.")
    @Size(min = 2, max = 50, message = "Tür adı 2–50 karakter arasında olmalı.")
    private String name;

    @Size(max = 500, message = "Açıklama en fazla 500 karakter olabilir.")
    private String description;

    public static CategoryForm from(Category c) {
        CategoryForm f = new CategoryForm();
        f.id = c.getId();
        f.name = c.getName();
        f.description = c.getDescription();
        return f;
    }

    public boolean isNew() {
        return id == null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
