/* Seans — çekirdek yardımcılar: DOM kısayolları, JSON isteği, bildirimler (toast), kırık afiş yedeği ve
 * "işaretçiyle anında, klavyede onayla" kayıt modeli. Sayfa betikleri tek bir ad alanında (window.Seans) birleşir;
 * derleme adımı yoktur. Satır içi stil ve olay özniteliği kullanılmaz (CSP: script-src/style-src 'self'). */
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
      .replace(/[ıİ]/g, 'i')
      .normalize('NFD').replace(/\p{M}+/gu, '')
      .replace(/['’‘]/g, '')
      .toLowerCase()
      .replace(/[^\p{L}\p{N}]+/gu, ' ')
      .trim();
  };

  S.number = new Intl.NumberFormat('tr-TR');

  /* Yüzdeye bağlı genişlik/yükseklik: satır içi stil yerine data-p (percent.css). */
  S.setPercent = function (el, p) {
    if (el) { el.setAttribute('data-p', String(Math.max(0, Math.min(100, Math.round(p || 0))))); }
  };

  /* JSON isteği. Değiştirici uçlar yalnızca application/json kabul eder; gövdesiz eylemlerde {} gönderilir.
   * Hata gövdesi RFC 9457 Problem Details: "detail" kullanıcıya gösterilecek mesajdır, "code" makine içindir. */
  S.api = async function (method, url, body) {
    var options = { method: method, headers: { Accept: 'application/json' }, credentials: 'same-origin' };
    if (method !== 'GET') {
      options.headers['Content-Type'] = 'application/json';
      options.body = JSON.stringify(body === undefined ? {} : body);
    }
    var response;
    try {
      response = await fetch(url, options);
    } catch (e) {
      throw new Error('Sunucuya ulaşılamadı. Uygulamanın çalıştığından emin olup tekrar dene.');
    }
    if (!response.ok) {
      var problem = {};
      try { problem = await response.json(); } catch (e) { /* gövde yok */ }
      var error = new Error(problem.detail || problem.title || 'İşlem tamamlanamadı. Sayfayı yenileyip tekrar dene.');
      error.status = response.status;
      error.code = problem.code;
      throw error;
    }
    return response.status === 204 ? null : response.json();
  };

  /* ───── Bildirim (toast) ─────
   * Sessiz başarı: yalnızca "Geri al" gereken ve hata durumlarında kullanılır. Köşede sabit; mevcutlar kaymaz.
   * Hatalar kullanıcı kapatana dek kalır; diğerleri 10 sn (üzerine gelince/odakta durur). */
  var activeUndo = null;

  S.toast = function (options) {
    var host = S.$('#toasts');
    if (!host) { return null; }
    var isError = options.tone === 'error';
    var el = document.createElement('div');
    el.className = 'toast' + (isError ? ' toast--error' : '');
    if (isError) { el.setAttribute('role', 'alert'); }
    var message = document.createElement('p');
    message.className = 'toast__msg';
    message.textContent = options.message;
    el.appendChild(message);

    var closed = false;
    var timer = null;
    var timeout = options.timeout === undefined ? 10000 : options.timeout;

    function close() {
      if (closed) { return; }
      closed = true;
      clearTimeout(timer);
      if (activeUndo && activeUndo.el === el) { activeUndo = null; }
      var hadFocus = el.contains(document.activeElement);
      el.classList.add('is-leaving');
      var remove = function () { if (el.parentNode) { el.parentNode.removeChild(el); } };
      el.addEventListener('animationend', remove, { once: true });
      setTimeout(remove, 300);
      if (hadFocus && options.returnFocus && document.contains(options.returnFocus)) { options.returnFocus.focus(); }
    }

    function arm() {
      clearTimeout(timer);
      if (timeout && !isError) { timer = setTimeout(close, timeout); }
    }

    if (options.action) {
      var button = document.createElement('button');
      button.type = 'button';
      button.className = 'toast__action';
      button.textContent = options.action.label;
      var run = function () { close(); options.action.run(); };
      button.addEventListener('click', run);
      el.appendChild(button);
      if (activeUndo) { activeUndo.close(); }
      activeUndo = { el: el, run: run, close: close };
    }

    if (isError || options.dismissible) {
      var x = document.createElement('button');
      x.type = 'button';
      x.className = 'icon-btn';
      x.setAttribute('aria-label', 'Bildirimi kapat');
      x.innerHTML = '<svg class="icon" aria-hidden="true"><use href="#i-x"/></svg>';
      x.addEventListener('click', close);
      el.appendChild(x);
    }

    host.appendChild(el);
    arm();
    el.addEventListener('mouseenter', function () { clearTimeout(timer); });
    el.addEventListener('focusin', function () { clearTimeout(timer); });
    el.addEventListener('mouseleave', arm);
    el.addEventListener('focusout', function (e) { if (!el.contains(e.relatedTarget)) { arm(); } });

    return { dismiss: close, el: el };
  };

  S.errorToast = function (error) {
    S.toast({ message: (error && error.message) || 'İşlem tamamlanamadı.', tone: 'error' });
  };

  function typing(target) {
    return !!target && (/^(INPUT|TEXTAREA|SELECT)$/.test(target.tagName) || target.isContentEditable);
  }
  S.isTyping = typing;

  /* Ctrl/⌘ + Z: görünür bir "Geri al" bildirimi varsa onu tetikler (metin alanlarında yerel geri almaya dokunmaz). */
  document.addEventListener('keydown', function (e) {
    if (!(e.ctrlKey || e.metaKey) || e.shiftKey || e.altKey || (e.key !== 'z' && e.key !== 'Z')) { return; }
    if (typing(e.target)) { return; }
    if (activeUndo) { e.preventDefault(); activeUndo.run(); }
  });

  /* ───── Kayıt modeli: işaretçiyle seçince hemen, klavyede okla gezinirken DEĞİL ─────
   * Radyo gruplarında ok tuşları seçimi taşır; kayıt/gezinme ancak Space/Enter ile ya da odak gruptan çıkınca olur
   * (WCAG 3.2.2 "Girişte değişiklik"). Onay kutusu ve açılır listeler (işaretçiyle) hemen kaydedilir. */
  S.onCommit = function (root, handler) {
    var pointerAt = 0;
    var pending = null;

    function commit(target) {
      pending = null;
      handler(target);
    }

    root.addEventListener('pointerdown', function () { pointerAt = Date.now(); }, true);
    root.addEventListener('change', function (e) {
      var t = e.target;
      var byPointer = Date.now() - pointerAt < 1500;
      pointerAt = 0;
      if (byPointer || t.type === 'checkbox') { commit(t); } else { pending = t; }
    });
    root.addEventListener('keyup', function (e) {
      if (pending && (e.key === 'Enter' || e.key === ' ')) { commit(pending); }
    });
    root.addEventListener('focusout', function (e) {
      if (!pending || e.target !== pending) { return; }
      var next = e.relatedTarget;
      if (next && next.name && next.name === pending.name && next.type === 'radio') { return; }   // aynı grupta gezinme
      commit(pending);
    });
  };

  /* ───── Kırık / afişsiz görsel: tipografik karoya düş ─────
   * Satır içi onerror yok (CSP). Hata olayı kabarmaz, bu yüzden yakalama aşamasında dinlenir. */
  function markMissing(img) {
    var frame = img.closest('.frame');
    if (frame) { frame.classList.add('is-missing'); } else { img.classList.add('is-missing'); }
  }

  document.addEventListener('error', function (e) {
    var t = e.target;
    if (t && t.tagName === 'IMG') { markMissing(t); }
  }, true);

  function sweepImages() {
    S.$$('img').forEach(function (img) {
      if (img.complete && img.naturalWidth === 0 && img.getAttribute('src')) { markMissing(img); }
    });
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', sweepImages);
  } else {
    sweepImages();
  }
  window.addEventListener('load', sweepImages);
})();
