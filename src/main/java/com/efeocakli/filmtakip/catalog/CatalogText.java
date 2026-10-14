package com.efeocakli.filmtakip.catalog;

import java.util.Locale;
import java.util.regex.Pattern;

/** Kaynaklardan gelen metni forma uygun hale getiren yardımcılar (HTML'den düz metne, kısaltma, bağlantı temizliği). */
final class CatalogText {

    private static final Pattern TAG = Pattern.compile("<[^>]+>");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private CatalogText() {
    }

    /**
     * HTML'i düz metne çevirir ve {@code max} karakteri aşıyorsa son tam cümlede keser.
     * TVmaze özetleri {@code <p><b>…</b> …</p>} biçimindedir; şablonda her zaman kaçışlı yazıldıkları için
     * burada güvenlik değil okunabilirlik amaçlanır.
     */
    static String plain(String html, int max) {
        if (html == null || html.isBlank()) {
            return null;
        }
        String text = TAG.matcher(html).replaceAll(" ")
                .replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "’").replace("&apos;", "’")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ");
        text = SPACES.matcher(text).replaceAll(" ").strip();
        if (text.isEmpty()) {
            return null;
        }
        if (text.length() <= max) {
            return text;
        }
        String cut = text.substring(0, max);
        int sentence = Math.max(cut.lastIndexOf(". "), Math.max(cut.lastIndexOf("! "), cut.lastIndexOf("? ")));
        return sentence > max / 3 ? cut.substring(0, sentence + 1) : cut.substring(0, cut.lastIndexOf(' ')) + "…";
    }

    /** Wikimedia bağlantılarındaki izleme parametrelerini ({@code ?utm_…}) atar. */
    static String cleanUrl(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        int q = url.indexOf('?');
        String clean = q >= 0 ? url.substring(0, q) : url;
        return clean.startsWith("http://") ? "https://" + clean.substring(7) : clean;
    }

    /** "Inception (2010 film)" → "Inception"; "Dune (2021 film)" → "Dune". */
    static String filmTitle(String pageTitle) {
        if (pageTitle == null) {
            return null;
        }
        return pageTitle.replaceAll("\\s*\\((?:\\d{4} )?(?:[A-Za-z]+ )?film\\)$", "").strip();
    }

    static String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
