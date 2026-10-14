package com.efeocakli.filmtakip.dto;

import com.efeocakli.filmtakip.enums.MediaType;
import com.efeocakli.filmtakip.enums.Platform;
import com.efeocakli.filmtakip.enums.WatchStatus;
import com.efeocakli.filmtakip.util.TextFolding;

/**
 * Kütüphane sayfasının süzgeç, sıralama, görünüm ve sayfa durumu. Adres çubuğundaki parametrelerden bağlanır:
 * {@code /media?type=DIZI&status=IZLENIYOR&category=3&platform=NETFLIX&fav=true&q=dark&sort=PUAN&view=LIST&page=2}.
 * Geçersiz değerler sessizce yok sayılır (enum'lar büyük/küçük harf duyarsız çevrilir, bkz. WebConfig).
 */
public class LibraryFilter {

    private MediaType type;
    private WatchStatus status;
    private Long category;
    private Platform platform;
    private boolean fav;
    private String q;
    private LibrarySort sort = LibrarySort.YENI;
    private LibraryView view = LibraryView.GRID;
    private int page = 1;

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

    /** Yalnızca noktalamadan oluşan arama ("!!!") aranacak bir şey içermez: süzgeç yok sayılır. */
    public void setQ(String q) {
        this.q = q == null || TextFolding.fold(q).isEmpty() ? null : q.strip();
    }

    public LibrarySort getSort() { return sort; }
    public void setSort(LibrarySort sort) { this.sort = sort == null ? LibrarySort.YENI : sort; }

    public LibraryView getView() { return view; }
    public void setView(LibraryView view) { this.view = view == null ? LibraryView.GRID : view; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = Math.max(1, page); }

    /** Süzgeçlerden en az biri (sıralama, görünüm ve sayfa hariç) etkin mi? "Temizle" bağlantısı için. */
    public boolean isActive() {
        return type != null || status != null || category != null || platform != null || fav || q != null;
    }

    /** Biçim ve durum dışındaki süzgeçler etkin mi? Boş sonuç mesajını seçmek için. */
    public boolean hasRefinements() {
        return category != null || platform != null || fav || q != null;
    }

    /** Biçim ve durum dışındaki etkin süzgeç sayısı ("Süzgeçler (2)" düğmesi için). */
    public int refinementCount() {
        return (category != null ? 1 : 0) + (platform != null ? 1 : 0) + (fav ? 1 : 0);
    }
}
