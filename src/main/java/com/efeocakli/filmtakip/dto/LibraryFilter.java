package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;

/**
 * Kütüphane sayfasının filtre/sıralama durumu. Adres çubuğundaki parametrelerden bağlanır:
 * {@code /media?type=DIZI&status=IZLENIYOR&category=3&platform=NETFLIX&fav=true&q=dark&sort=PUAN}.
 * Geçersiz değerler sessizce yok sayılır (null kalır).
 */
public class LibraryFilter {

    private MediaType type;
    private WatchStatus status;
    private Long category;
    private Platform platform;
    private boolean fav;
    private String q;
    private LibrarySort sort = LibrarySort.YENI;

    public MediaType getType() { return type; }
    public void setType(MediaType type) { this.type = type; }

    public WatchStatus getStatus() { return status; }
    public void setStatus(WatchStatus status) { this.status = status; }

    public Long getCategory() { return category; }
    public void setCategory(Long category) { this.category = category; }

    public Platform getPlatform() { return platform; }
    public void setPlatform(Platform platform) { this.platform = platform; }

    public boolean isFav() { return fav; }
    public void setFav(boolean fav) { this.fav = fav; }

    public String getQ() { return q; }
    public void setQ(String q) { this.q = q == null || q.isBlank() ? null : q.trim(); }

    public LibrarySort getSort() { return sort; }
    public void setSort(LibrarySort sort) { this.sort = sort == null ? LibrarySort.YENI : sort; }

    /** Süzgeçlerden en az biri (sıralama hariç) etkin mi? "Temizle" bağlantısını göstermek için. */
    public boolean isActive() {
        return type != null || status != null || category != null || platform != null || fav || q != null;
    }

    /** Tür ve durum dışındaki süzgeçler etkin mi? Boş sonuç mesajını seçmek için. */
    public boolean hasRefinements() {
        return category != null || platform != null || fav || q != null;
    }
}
