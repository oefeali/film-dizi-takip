/* Seans — tema. <head> içinde, ilk boyamadan ÖNCE çalışır (tema yanıp sönmesin diye) ve çok küçük tutulur.
 * Ürünün kimliği "gece seansı": varsayılan her zaman koyudur. Açık tema yalnızca kullanıcı seçerse uygulanır
 * (seçim localStorage'da saklanır; erişilemezse koyu kalır). */
(function () {
  var root = document.documentElement;
  root.classList.add('js');
  try {
    if (localStorage.getItem('seans-theme') === 'light') {
      root.setAttribute('data-theme', 'light');
    }
  } catch (e) { /* gizli sekme / engellenmiş depolama: koyu kalır */ }
})();
