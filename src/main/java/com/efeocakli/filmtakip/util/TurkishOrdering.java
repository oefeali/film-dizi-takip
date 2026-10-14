package com.efeocakli.filmtakip.util;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.Function;

/**
 * Türk alfabesine göre sıralama (Ç, Ğ, I/İ, Ö, Ş, Ü doğru yerde; büyük/küçük harf farkı gözetilmez).
 * Tüm sayfalar aynı sıralamayı kullansın diye tek yerde tanımlıdır.
 * <p>
 * {@link Collator} iş parçacığı güvenli olmadığından her karşılaştırıcı kendi kopyasını kullanır.
 */
public final class TurkishOrdering {

    public static final Locale TR = Locale.forLanguageTag("tr-TR");

    private static final Collator PROTOTYPE = createCollator();

    private TurkishOrdering() {
    }

    private static Collator createCollator() {
        Collator collator = Collator.getInstance(TR);
        collator.setStrength(Collator.SECONDARY);
        return collator;
    }

    /** Metinler için Türkçe karşılaştırıcı; {@code null} değerler sona. */
    public static Comparator<String> text() {
        Collator collator = (Collator) PROTOTYPE.clone();
        return Comparator.nullsLast((a, b) -> {
            synchronized (collator) {
                return collator.compare(a, b);
            }
        });
    }

    /** Bir alana göre Türkçe karşılaştırıcı: {@code TurkishOrdering.by(Category::getName)}. */
    public static <T> Comparator<T> by(Function<T, String> key) {
        return Comparator.comparing(key, text());
    }
}
