package com.efeocakli.filmtakip.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * {@code app_meta} tablosu: uygulamanın tek seferlik işlerini kaydettiği küçük anahtar–değer deposu
 * (örneğin "örnek veri yüklendi"). Varlık sınıfı gerektirmeyecek kadar basit olduğu için JDBC ile erişilir.
 */
@Repository
public class AppMetaStore {

    public static final String SEED_DONE = "seed.done";
    /** Örnek verinin zenginleştirme sürümü: yeni bir doldurma kuralı eklendiğinde artırılır (yalnızca boş alanlar). */
    public static final String SEED_ENRICH_VERSION = "seed.enrich.version";

    private final JdbcClient jdbc;

    public AppMetaStore(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Optional<String> get(String key) {
        return jdbc.sql("SELECT meta_value FROM app_meta WHERE meta_key = ?")
                .param(key)
                .query(String.class)
                .optional();
    }

    public boolean has(String key) {
        return get(key).isPresent();
    }

    public void put(String key, String value) {
        int updated = jdbc.sql("UPDATE app_meta SET meta_value = ? WHERE meta_key = ?").params(value, key).update();
        if (updated == 0) {
            jdbc.sql("INSERT INTO app_meta (meta_key, meta_value) VALUES (?, ?)").params(key, value).update();
        }
    }
}
