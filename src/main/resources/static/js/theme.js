/* Seans — tema. <head> içinde, ilk boyamadan ÖNCE çalışır (tema yanıp sönmesin diye) ve çok küçük tutulur.
 * Kullanıcı seçimi localStorage'da saklanır; seçim yoksa işletim sistemi tercihi (prefers-color-scheme) izlenir.
 * Varsayılan (JavaScript yoksa): koyu. */
(function () {
  var root = document.documentElement;
  root.classList.add('js');
  var stored = null;
  try { stored = localStorage.getItem('seans-theme'); } catch (e) { /* gizli sekme: yok say */ }
  var prefersLight = window.matchMedia && window.matchMedia('(prefers-color-scheme: light)').matches;
  var theme = stored === 'light' || stored === 'dark' ? stored : (prefersLight ? 'light' : 'dark');
  if (theme === 'light') {
    root.setAttribute('data-theme', 'light');
  }
})();
