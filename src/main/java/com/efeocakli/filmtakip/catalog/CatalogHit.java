package com.efeocakli.filmtakip.catalog;

import com.efeocakli.filmtakip.enums.MediaType;

/**
 * Katalog aramasında bir sonuç satırı.
 *
 * @param ref      katalog kimliği ("tvmaze:169", "wikidata:Q25188"); ayrıntı istemek için kullanılır
 * @param subtitle sonucu ayırt etmeye yarayan kısa bilgi ("AMC", "Christopher Nolan filmi")
 */
public record CatalogHit(String ref, MediaType type, String title, Integer year, String subtitle, String posterUrl) {
}
