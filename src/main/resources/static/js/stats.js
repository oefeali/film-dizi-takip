/* Seans — istatistik sayfası: dev rakam için tek animasyon ("sayı belirme", Stat-Led makro yapısının varsayılan hareketi).
 * 0'dan hedef değere 1,4 sn içinde, --ease-out eğrisiyle sayar. Azaltılmış harekette animasyon yok; son değer doğrudan görünür.
 * Ekran okuyucu için sayı kapsayıcısındaki aria-label zaten son değeri söyler (her adım anons edilmez). */
(function () {
  'use strict';

  var S = window.Seans;
  var el = S && S.$('#stat-hours');
  if (!el) { return; }

  var target = parseInt(el.getAttribute('data-count-to'), 10);
  if (!isFinite(target) || target <= 0 || S.reducedMotion()) { return; }

  var format = new Intl.NumberFormat('tr-TR');
  var duration = 1400;
  var start = null;

  function easeOut(p) { return 1 - Math.pow(1 - p, 4); }

  function step(timestamp) {
    if (start === null) { start = timestamp; }
    var p = Math.min(1, (timestamp - start) / duration);
    el.textContent = format.format(Math.round(target * easeOut(p)));
    if (p < 1) { requestAnimationFrame(step); }
  }

  el.textContent = '0';
  requestAnimationFrame(step);
})();
