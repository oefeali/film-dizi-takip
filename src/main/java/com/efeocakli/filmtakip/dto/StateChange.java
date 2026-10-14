package com.efeocakli.filmtakip.dto;

/** Hızlı eylem sonucu: değişiklikten önceki ve sonraki durum ("Geri al" için önceki durum saklanır). */
public record StateChange(MediaState before, MediaState after) {
}
