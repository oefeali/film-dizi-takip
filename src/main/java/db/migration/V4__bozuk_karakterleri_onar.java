package db.migration;

import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * v1 örnek verisindeki "çift kodlanmış" Türkçe metinleri onarır: UTF-8 baytları bir kez Windows-1252 olarak okunup
 * yeniden kaydedildiği için "müziği" → "mÃ¼ziÄŸi" biçiminde görünen notlar ve özetler.
 * <p>
 * Yalnızca bu bozulmanın imzasını taşıyan (Ã/Ä/Å + ardından Latin-1/genel noktalama karakteri) ve geri çözümü
 * kayıpsız olan değerler değiştirilir; doğru yazılmış metinlere dokunulmaz. Tekrar çalıştırılması zararsızdır.
 */
public class V4__bozuk_karakterleri_onar extends BaseJavaMigration {

    private static final Pattern MOJIBAKE = Pattern.compile("[ÃÄÅ][\\u0080-\\u02FF\\u2000-\\u20FF]");
    private static final Charset CP1252 = Charset.forName("windows-1252");
    private static final String[] COLUMNS = {"notes", "description", "title", "director", "cast_members"};

    @Override
    public void migrate(Context context) throws SQLException {
        Connection connection = context.getConnection();
        for (String column : COLUMNS) {
            repair(connection, column);
        }
    }

    private static void repair(Connection connection, String column) throws SQLException {
        try (PreparedStatement select = connection.prepareStatement(
                "SELECT id, " + column + " FROM media WHERE " + column + " IS NOT NULL");
             PreparedStatement update = connection.prepareStatement(
                     "UPDATE media SET " + column + " = ? WHERE id = ?");
             ResultSet rows = select.executeQuery()) {
            while (rows.next()) {
                String value = rows.getString(2);
                String fixed = fix(value);
                if (!fixed.equals(value)) {
                    update.setString(1, fixed);
                    update.setLong(2, rows.getLong(1));
                    update.addBatch();
                }
            }
            update.executeBatch();
        }
    }

    /** Bozulma imzası varsa ve geri çözüm hatasızsa onarılmış metni, değilse olduğu gibi döner. */
    static String fix(String value) {
        if (value == null || !MOJIBAKE.matcher(value).find()) {
            return value;
        }
        try {
            ByteBuffer bytes = CP1252.newEncoder()
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .encode(CharBuffer.wrap(value));
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .decode(bytes)
                    .toString();
        } catch (CharacterCodingException ex) {
            return value;
        }
    }
}
