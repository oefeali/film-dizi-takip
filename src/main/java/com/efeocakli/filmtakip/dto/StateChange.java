package com.efeocakli.filmtakip.dto;

/**
 * Hızlı eylem sonucu: değişiklikten önceki ve sonraki durum. İstemci "Geri al" için {@code before}'u ve
 * {@code after.version}'ı saklar; geri alma isteği bu sürümle gönderilir (arada başka değişiklik olduysa reddedilir).
 */
public record StateChange(MediaState before, MediaState after) {
}
