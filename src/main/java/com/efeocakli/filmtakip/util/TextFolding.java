package com.efeocakli.filmtakip.util;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Arama için metin "katlama": büyük/küçük harf, aksan ve noktalama farkını ortadan kaldırır.
 * <ul>
 *   <li>"Kış Uykusu" ↔ "kis uykusu" eşleşir; "IŞIK", "ışık" ve "isik" aynı sayılır.</li>
 *   <li>"Schindler's List" ↔ "schindlers list" eşleşir.</li>
 * </ul>
 * Türkçe noktasız ı / noktalı İ ve JVM'in varsayılan yerel ayarına bağlı hatalar (Turkish-I sorunu)
 * böylece veritabanı sorgusuna hiç girmez; eşleştirme Java'da {@link Locale#ROOT} ile yapılır.
 */
public final class TextFolding {

    private TextFolding() {
    }

    public static String fold(String text) {
        if (text == null || text.isBlank()) {
            return "";
        }
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        boolean pendingSpace = false;
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            int type = Character.getType(c);
            if (type == Character.NON_SPACING_MARK) {
                continue;                       // aksanlar: ş → s, ğ → g, é → e …
            }
            if (c == 'ı' || c == 'İ') {         // NFD'nin ayrıştırmadığı Türkçe harfler
                c = 'i';
            }
            if (c == '\'' || c == '’' || c == '‘') {
                continue;                       // kesme işareti: "Schindler's" → "schindlers"
            }
            if (Character.isLetterOrDigit(c)) {
                if (pendingSpace && sb.length() > 0) {
                    sb.append(' ');
                }
                pendingSpace = false;
                sb.append(Character.toLowerCase(c));
            } else {
                pendingSpace = true;            // diğer her şey tek boşluk olur
            }
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }
}
