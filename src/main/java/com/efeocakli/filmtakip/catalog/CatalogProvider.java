package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.enums.MediaType;

import java.util.List;

/**
 * Harici bir meta veri kaynağı (port). Uygulamanın geri kalanı yalnızca bu arayüzü bilir; yeni bir kaynak
 * (ör. API anahtarı gerektiren TMDB) eklemek tek bir sınıf yazmak demektir.
 */
public interface CatalogProvider {

    /** Bu kaynağın hangi biçimi aradığı (diziler için TVmaze, filmler için Wikipedia). */
    MediaType type();

    /** Kimlik öneki ("tvmaze", "wikidata"). */
    String prefix();

    List<CatalogHit> search(String query, int limit);

    /** @param id önek olmadan kimlik ("169", "Q25188") */
    CatalogDetails details(String id);
}
