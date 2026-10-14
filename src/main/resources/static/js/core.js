/* Seans — çekirdek yardımcılar: DOM kısayolları, fetch sarmalayıcı, bildirimler (toast), kırık afiş yedeği ve
 * silme sonrası "Geri al". Sınıf betikleri tek bir ad alanında (window.Seans) birleşir; derleme adımı yoktur. */
(function () {
  'use strict';

  var S = (window.Seans = window.Seans || {});

  S.$ = function (selector, root) { return (root || document).querySelector(selector); };
  S.$$ = function (selector, root) { return Array.prototype.slice.call((root || document).querySelectorAll(selector)); };

  S.reducedMotion = function () {
    return !!(window.matchMedia && window.matchMedia('(prefers-reduced-motion: reduce)').matches);
  };

  /* Durum bilgisi: etiket + simge (sprite kimliği). Sunucudaki WatchStatus ile aynı sırada. */
  S.STATUS = {
    IZLENECEK: { label: 'İzlenecek', icon: '#i-status-todo' },
    IZLENIYOR: { label: 'İzleniyor', icon: '#i-status-doing' },
    IZLENDI: { label: 'İzlendi', icon: '#i-status-done' }
  };
  S.NEXT = { IZLENECEK: 'IZLENIYOR', IZLENIYOR: 'IZLENDI', IZLENDI: 'IZLENECEK' };

  /* Arama katlama: sunucudaki TextFolding ile aynı mantık (aksansız, küçük harf, noktalamasız). */
  S.fold = function (text) {
    return String(text || '')
      .normalize('NFD').replace(/\p{M}+/gu, '')
      .replace(/[ıİ]/g, 'i').replace(/['’‘]/g, '')
      .toLowerCase()
      .replace(/[^\p{L}\p{N}]+/gu, ' ')
      .trim();
  };

  /* JSON isteği. Hata gövdesindeki "detail" alanı kullanıcıya gösterilecek mesajdır. */
  S.api = async function (method, url, body) {
    var options = { method: method, headers: { Accept: 'application/json' }, credentials: 'same-origin' };
    if (body !== undefined) {
      options.headers['Content-Type'] = 'application/json';
      options.body = JSON.stringify(body);
    }
    var response;
    try {
      response = await fetch(url, options);
    } catch (e) {
      throw new Error('Sunucuya ulaşılamadı. Bağlantını kontrol edip tekrar dene.');
    }
    if (!response.ok) {
      var detail = '';
      try { var problem = await response.json(); detail = problem.detail || problem.title || ''; } catch (e) { /* gövde yok */ }
      throw new Error(detail || 'İşlem tamamlanamadı. Daha sonra tekrar dene.');
    }
    return response.status === 204 ? null : response.json();
  };

  /* ───── Bildirim (toast) ─────
   * Sessiz başarı: yalnızca "Geri al" gereken ve hata durumlarında kullanılır. Köşede sabit; mevcutlar kaymaz. */
  var activeUndo = null;

  S.toast = function (options) {
    var host = S.$('#toasts');
    if (!host) { return null; }
    var el = document.createElement('div');
    el.className = 'toast' + (options.tone === 'error' ? ' toast--error' : '');
    var message = document.createElement('span');
    message.className = 'toast__msg';
    message.textContent = options.message;
    el.appendChild(message);

    var closed = false;
    var timer = null;
    var timeout = options.timeout === undefined ? 8000 : options.timeout;

    function close() {
      if (closed) { return; }
      closed = true;
      clearTimeout(timer);
      if (activeUndo && activeUndo.el === el) { activeUndo = null; }
      el.classList.add('is-leaving');
      var remove = function () { if (el.parentNode) { el.parentNode.removeChild(el); } };
      el.addEventListener('animationend', remove, { once: true });
      setTimeout(remove, 400);
    }

    function arm() {
      clearTimeout(timer);
      if (timeout) { timer = setTimeout(close, timeout); }
    }

    if (options.action) {
      var button = document.createElement('button');
      button.type = 'button';
      button.className = 'toast__action';
      button.textContent = options.action.label;
      button.addEventListener('click', function () { close(); options.action.run(); });
      el.appendChild(button);
      activeUndo = { el: el, run: function () { close(); options.action.run(); } };
    }

    if (options.tone === 'error' || options.dismissible) {
      var x = document.createElement('button');
      x.type = 'button';
      x.className = 'icon-btn';
      x.setAttribute('aria-label', 'Bildirimi kapat');
      x.innerHTML = '<svg class="icon" aria-hidden="true"><use href="#i-x"/></svg>';
      x.addEventListener('click', close);
      el.appendChild(x);
    }

    host.appendChild(el);
    if (options.tone !== 'error') { arm(); }                      // hatalar kullanıcı kapatana dek kalır
    el.addEventListener('mouseenter', function () { clearTimeout(timer); });
    el.addEventListener('focusin', function () { clearTimeout(timer); });
    el.addEventListener('mouseleave', function () { if (options.tone !== 'error') { arm(); } });
    el.addEventListener('focusout', function () { if (options.tone !== 'error') { arm(); } });

    return { dismiss: close, el: el };
  };

  S.errorToast = function (error) {
    S.toast({ message: (error && error.message) || 'İşlem tamamlanamadı.', tone: 'error' });
  };

  /* Ctrl/⌘ + Z: görünür bir "Geri al" bildirimi varsa onu tetikler (metin alanlarında yerel geri almaya dokunmaz). */
  document.addEventListener('keydown', function (e) {
    if (!(e.ctrlKey || e.metaKey) || e.shiftKey || (e.key !== 'z' && e.key !== 'Z')) { return; }
    var t = e.target;
    if (t && (/^(INPUT|TEXTAREA|SELECT)$/.test(t.tagName) || t.isContentEditable)) { return; }
    if (activeUndo) { e.preventDefault(); activeUndo.run(); }
  });

  /* ───── Kırık / afişsiz görsel: tipografik karoya düş ─────
   * Satır içi onerror yok (CSP). Hata olayı kabarmaz, bu yüzden yakalama aşamasında dinlenir. */
  function markMissing(img) {
    var frame = img.closest('.poster__frame');
    if (frame) { frame.classList.add('is-missing'); }
  }

  document.addEventListener('error', function (e) {
    var t = e.target;
    if (t && t.tagName === 'IMG' && t.classList.contains('poster__img')) { markMissing(t); }
  }, true);

  function sweepImages() {
    S.$$('img.poster__img').forEach(function (img) {
      if (img.complete && img.naturalWidth === 0 && img.getAttribute('src')) { markMissing(img); }
    });
  }

  /* ───── Silme sonrası "Geri al" (sayfalar arası) ─────
   * Detay sayfası silmeden sonra kütüphaneye yönlenir; anlık görüntü sessionStorage'da taşınır. */
  var UNDO_KEY = 'seans-undo-delete';

  S.rememberDeletion = function (snapshot, title) {
    try { sessionStorage.setItem(UNDO_KEY, JSON.stringify({ snapshot: snapshot, title: title, at: Date.now() })); } catch (e) { /* yok say */ }
  };

  S.restoreDeleted = async function (snapshot) {
    var created = await S.api('POST', '/api/media/restore-deleted', snapshot);
    return created;
  };

  function showPendingUndo() {
    var raw = null;
    try { raw = sessionStorage.getItem(UNDO_KEY); sessionStorage.removeItem(UNDO_KEY); } catch (e) { return; }
    if (!raw) { return; }
    var pending;
    try { pending = JSON.parse(raw); } catch (e) { return; }
    var age = Date.now() - pending.at;
    if (!pending.snapshot || age > 8000) { return; }
    S.toast({
      message: '“' + pending.title + '” silindi.',
      timeout: 8000 - age,
      action: {
        label: 'Geri al',
        run: async function () {
          try {
            var created = await S.restoreDeleted(pending.snapshot);
            window.location.href = created.url;
          } catch (e) { S.errorToast(e); }
        }
      }
    });
  }

  function init() {
    sweepImages();
    showPendingUndo();
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
  window.addEventListener('load', sweepImages);
})();
