package db.migration;

import com.efeocakli.filmtakip.util.TextFolding;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * V2 ile eklenen {@code search_text} sütununu mevcut kayıtlar için doldurur.
 * <p>
 * Sütun, Türkçe-duyarlı katlama ({@link TextFolding}: aksansız, küçük harf, ı/İ → i) gerektirdiği için SQL ile
 * hesaplanamaz; yeni ve güncellenen kayıtlarda varlık ({@code Media}) kendisi hesaplar. Bu göç yalnızca v1'den
 * gelen ve V2'den sonra hiç güncellenmemiş satırları tamamlar; bir kez çalışır ve tekrar çalıştırılması zararsızdır.
 */
public class V3__arama_metnini_doldur extends BaseJavaMigration {

    private static final int MAX = 700;

    @Override
    public void migrate(Context context) throws SQLException {
        Connection connection = context.getConnection();
        try (PreparedStatement select = connection.prepareStatement(
                "SELECT id, title, director, cast_members FROM media WHERE search_text IS NULL");
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE media SET search_text = ? WHERE id = ?");
             ResultSet rows = select.executeQuery()) {
            while (rows.next()) {
                String folded = TextFolding.fold(String.join(" ",
                        nz(rows.getString("title")), nz(rows.getString("director")), nz(rows.getString("cast_members"))));
                update.setString(1, folded.length() > MAX ? folded.substring(0, MAX) : folded);
                update.setLong(2, rows.getLong("id"));
                update.addBatch();
            }
            update.executeBatch();
        }
    }

    private static String nz(String value) {
        return value == null ? "" : value;
    }
}
