/* Seans — istatistikler: dev rakam bir kez sayar (Stat-Led makro yapısının tek hareketi).
 * 0'dan hedefe 1,2 sn, ease-out. Azaltılmış harekette animasyon yok. Ekran okuyucu her adımı duymaz:
 * sayı kapsayıcısının aria-label'ı son değeri taşır, sayan öğe aria-hidden'dır. */
(function () {
  'use strict';

  var S = window.Seans;
  var el = S && S.$('#stat-hours');
  if (!el) { return; }

  var target = parseInt(el.getAttribute('data-count-to'), 10);
  if (!isFinite(target) || target <= 0 || S.reducedMotion()) { return; }

  var duration = 1200;
  var start = null;

  function easeOut(p) { return 1 - Math.pow(1 - p, 4); }

  function step(timestamp) {
    if (start === null) { start = timestamp; }
    var p = Math.min(1, (timestamp - start) / duration);
    el.textContent = S.number.format(Math.round(target * easeOut(p)));
    if (p < 1) { requestAnimationFrame(step); }
  }

  el.textContent = '0';
  requestAnimationFrame(step);
})();
