package db.migration;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * v1.0.0 veritabanından güncel şemaya yükseltme: kullanıcı verisi korunur, eski değerler dönüştürülür,
 * yeni kısıtlar geçersiz veri girişini engeller. Spring bağlamı olmadan, doğrudan Flyway ile çalışır.
 */
@DisplayName("Flyway — v1.0.0 → güncel şema yükseltmesi")
class SchemaUpgradeIT {

    /*
     * Tek, kapanmayan bağlantı: uygulamadaki bağlantı havuzunun davranışı. H2 2.4, CHECK kısıtlarını oluşturan
     * oturuma bağlı tutar; her işlem için yeni bağlantı açılırsa (havuzsuz) kısıt değerlendirmesi "database closed"
     * hatası verir. Uygulama Hikari havuzu kullandığı için bu durum üretimde oluşmaz.
     */
    private SingleConnectionDataSource dataSource;

    @BeforeEach
    void setUp() {
        dataSource = new SingleConnectionDataSource(
                "jdbc:h2:mem:upgrade-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "", true);
    }

    @AfterEach
    void tearDown() {
        dataSource.destroy();
    }

    private Flyway flyway(String target) {
        var config = Flyway.configure().dataSource(dataSource).locations("classpath:db/migration");
        if (target != null) {
            config.target(target);
        }
        return config.load();
    }

    private void exec(String... sql) throws SQLException {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement()) {
            for (String statement : sql) {
                s.execute(statement);
            }
        }
    }

    private String query(String sql) throws SQLException {
        try (Connection c = dataSource.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    @Test
    @DisplayName("v1 verisi korunur ve yeni şemaya dönüştürülür")
    void upgradesV1Data() throws SQLException {
        flyway("1").migrate();
        exec("INSERT INTO categories (id, name, description, color_class, icon) VALUES (1, 'Dram', 'Açıklama', 'c', 'i')",
                "INSERT INTO media (id, title, favorite, platform, poster_url, rating, media_type, watch_status, category_id, description)"
                        + " VALUES (1, 'Kış Uykusu', TRUE, 'BLUTV', 'http://ornek.org/a.jpg', 9, 'FILM', 'IZLENDI', 1,"
                        + " 'Orgun mÃ¼ziÄŸi')",
                "INSERT INTO media (id, title, favorite, platform, poster_url, rating, media_type, watch_status, category_id)"
                        + " VALUES (2, 'Dizi', FALSE, 'AMAZON_PRIME', 'ftp://x', NULL, 'DIZI', 'IZLENECEK', 1)");

        var result = flyway(null).migrate();

        assertThat(result.success).isTrue();
        assertThat(query("SELECT platform FROM media WHERE id = 1")).isEqualTo("HBO_MAX");
        assertThat(query("SELECT platform FROM media WHERE id = 2")).isEqualTo("PRIME_VIDEO");
        assertThat(query("SELECT poster_url FROM media WHERE id = 1")).isEqualTo("https://ornek.org/a.jpg");
        assertThat(query("SELECT poster_url FROM media WHERE id = 2")).isNull();
        assertThat(query("SELECT search_text FROM media WHERE id = 1")).isEqualTo("kis uykusu");
        assertThat(query("SELECT description FROM media WHERE id = 1")).isEqualTo("Orgun müziği");
        assertThat(query("SELECT rating FROM media WHERE id = 1")).isEqualTo("9");
        assertThat(query("SELECT name FROM categories WHERE id = 1")).isEqualTo("Dram");
        assertThat(query("SELECT COUNT(*) FROM media WHERE created_at IS NULL OR updated_at IS NULL")).isEqualTo("0");
    }

    /** Uygulamanın yaptığı gibi parametreli ekleme: başlık, biçim, durum ve tek bir ek sütun. */
    private void insertMedia(String type, String status, String column, Object value) throws SQLException {
        String sql = "INSERT INTO media (title, favorite, platform, media_type, watch_status, category_id, created_at, updated_at"
                + (column == null ? "" : ", " + column) + ") VALUES (?, FALSE, 'NETFLIX', ?, ?, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP"
                + (column == null ? "" : ", ?") + ")";
        try (Connection c = dataSource.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "Kayıt");
            ps.setString(2, type);
            ps.setString(3, status);
            if (column != null) {
                ps.setObject(4, value);
            }
            ps.executeUpdate();
        }
    }

    @Test
    @DisplayName("Yeni kısıtlar tutarsız veriyi veritabanı düzeyinde reddeder")
    void constraintsGuardInvariants() throws SQLException {
        flyway(null).migrate();
        exec("INSERT INTO categories (id, name) VALUES (1, 'Dram')");

        // Aynı sütunlarla geçerli satırlar kabul edilir: aşağıdaki retler gerçekten kısıttan kaynaklanır.
        insertMedia("FILM", "IZLENDI", "rating", 10);
        insertMedia("DIZI", "IZLENIYOR", "episodes_total", 10);
        insertMedia("FILM", "IZLENDI", "watched_on", java.sql.Date.valueOf("2026-01-01"));

        assertThatThrownBy(() -> insertMedia("FILM", "IZLENDI", "rating", 11)).isInstanceOf(SQLException.class);
        assertThatThrownBy(() -> insertMedia("FILM", "IZLENECEK", "poster_url", "http://x")).isInstanceOf(SQLException.class);
        assertThatThrownBy(() -> insertMedia("FILM", "IZLENECEK", "watched_on", java.sql.Date.valueOf("2026-01-01")))
                .isInstanceOf(SQLException.class);
        assertThatThrownBy(() -> insertMedia("FILM", "IZLENECEK", "episodes_total", 10)).isInstanceOf(SQLException.class);
        assertThatThrownBy(() -> insertMedia("KITAP", "IZLENECEK", null, null)).isInstanceOf(SQLException.class);
    }
}
