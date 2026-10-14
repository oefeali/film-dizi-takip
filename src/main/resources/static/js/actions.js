/* Seans — hızlı eylemler: durum döngüsü, durum ayarlama, favori, bölüm ilerletme/geri alma.
 * Kartlar, devam rafı, "Bu akşam" sahnesi ve yapım sayfası aynı çekirdeği kullanır. Bir yapımın sayfadaki bütün
 * temsilleri [data-id] ile bulunur ve sunucunun döndürdüğü son durumla birlikte boyanır.
 *
 * Davranış ilkeleri (design.md "Microinteractions stance"):
 *  - Sessiz başarı: görünen sonuç için bildirim yok.
 *  - "Geri al" bildirimi yalnızca (a) veri kaybında (ilerleme/tarih silindi), (b) yapım bulunduğu raftan/süzgeçten
 *    çıktığında ve (c) sezon haritasında toplu işaretlemede gösterilir. Geri al, sunucuda sürüm denetimiyle yapılır.
 *  - İyimser güncelleme (durum, favori): ekran hemen değişir, hata olursa eski haline döner.
 *  - Aynı yapımda iki istek aynı anda çalışmaz (çifte tıklama koruması); düğme istek boyunca aria-busy.
 *  - Raftan çıkan kartta odak komşu karta taşınır; asla <body>'ye düşmez.
 */
(function () {
  'use strict';

  var S = window.Seans;
  if (!S) { return; }

  var busy = {};

  function views(id) { return S.$$('[data-id="' + id + '"]'); }

  function glyphHref(status) { return (S.STATUS[status] || S.STATUS.IZLENECEK).icon; }

  function episodesText(st) {
    var watched = st.episodesWatched || 0;
    return st.episodesTotal ? watched + '/' + st.episodesTotal + ' bölüm' : watched + ' bölüm';
  }

  /* Bir yapımın tüm temsillerini verilen durumla boyar. Verilmeyen alanlara dokunmaz. */
  function paint(id, st) {
    views(id).forEach(function (host) {
      var title = host.dataset.title || '';

      if (st.status !== undefined) {
        host.dataset.status = st.status;
        S.$$('.status-btn[data-action="cycle"]', host).forEach(function (button) {
          var info = S.STATUS[st.status];
          var label = S.$('.status-btn__label', button);
          var use = S.$('use', button);
          if (label) { label.textContent = info.label; }
          if (use) { use.setAttribute('href', info.icon); }
          button.setAttribute('aria-label', title + ': ' + info.label + ' (durumu değiştir)');
          if (button.hasAttribute('title')) { button.title = info.label; }
        });
        S.$$('[data-action="status"]', host).forEach(function (button) {
          button.hidden = button.dataset.status === st.status;
        });
      }

      if (st.favorite !== undefined) {
        host.classList.toggle('is-fav', !!st.favorite);
        S.$$('[data-action="favorite"]', host).forEach(function (button) {
          button.setAttribute('aria-pressed', String(!!st.favorite));
        });
        var thumb = S.$('.card__thumb', host);
        var badge = S.$('.card__fav', host);
        if (thumb && st.favorite && !badge) {
          badge = document.createElement('span');
          badge.className = 'card__fav';
          badge.innerHTML = '<svg class="icon" aria-hidden="true"><use href="#i-heart"/></svg>';
          thumb.appendChild(badge);
        } else if (badge && !st.favorite) {
          badge.remove();
        }
      }

      if (st.episodesWatched !== undefined) {
        host.dataset.watched = String(st.episodesWatched || 0);
        S.$$('.progress__bar', host).forEach(function (bar) { S.setPercent(bar, st.progressPercent); });
        S.$$('.progress[role="img"]', host).forEach(function (p) { p.setAttribute('aria-label', 'İlerleme: ' + episodesText(st)); });
        S.$$('[data-episodes]', host).forEach(function (el) { el.textContent = episodesText(st); });
        S.$$('[data-next]', host).forEach(function (el) { el.textContent = st.nextEpisode || episodesText(st); });
        S.$$('[data-next-label]', host).forEach(function (el) { el.textContent = st.nextEpisodeLabel || 'Tüm bölümler izlendi'; });
        var finished = !st.nextEpisode && st.episodesTotal && (st.episodesWatched || 0) >= st.episodesTotal;
        S.$$('[data-action="next-episode"]', host).forEach(function (b) { b.hidden = !!finished; });
        S.$$('[data-action="prev-episode"]', host).forEach(function (b) { b.disabled = !st.episodesWatched; });
      }

      if (st.version !== undefined) { host.dataset.version = String(st.version); }
    });
  }
  S.paint = paint;

  /* Kaybedilen veri var mı? (durum değişikliği ilerlemeyi ya da izleme tarihini sildiyse) */
  function lostData(before, after) {
    var lost = [];
    if ((before.episodesWatched || 0) > (after.episodesWatched || 0) && after.status !== before.status) { lost.push('bölüm ilerlemesi sıfırlandı'); }
    if (before.watchedOn && !after.watchedOn) { lost.push('izleme tarihi silindi'); }
    return lost;
  }

  /* Raftan çıkan öğede odak kaybolmasın: sonraki (yoksa önceki) komşunun ilk odaklanabilir öğesine taşı. */
  function moveFocusFrom(item) {
    if (!item.contains(document.activeElement)) { return; }
    var candidates = [item.nextElementSibling, item.previousElementSibling];
    for (var i = 0; i < candidates.length; i++) {
      var sibling = candidates[i];
      while (sibling && sibling.hidden) { sibling = i === 0 ? sibling.nextElementSibling : sibling.previousElementSibling; }
      var target = sibling && S.$('button, a[href]:not([tabindex="-1"])', sibling);
      if (target) { target.focus(); return; }
    }
    var shelf = item.closest('section') || document.getElementById('main');
    var heading = shelf && S.$('h2, h1', shelf);
    if (heading) { heading.setAttribute('tabindex', '-1'); heading.focus(); }
  }

  async function undo(id, before, after) {
    try {
      var change = await S.api('POST', '/api/media/' + id + '/restore', { target: before, expectedVersion: after.version });
      views(id).forEach(function (v) { if (v.dataset.left) { v.hidden = false; delete v.dataset.left; } });
      apply(id, null, change, { silent: true });
    } catch (e) {
      if (e.code === 'STALE_STATE') {
        S.toast({ message: 'Geri alınamadı: yapım bu arada değişti. Sayfayı yenile.', tone: 'error' });
      } else {
        S.errorToast(e);
      }
    }
  }

  function apply(id, host, change, options) {
    var before = change.before;
    var after = change.after;
    paint(id, after);

    /* Raf/süzgeç dışına çıktı mı? (ör. "İzleniyor" rafındaki dizi bitti) */
    var leaving = [];
    views(id).forEach(function (v) {
      var shelf = v.closest('[data-shelf]');
      if (shelf && shelf.dataset.shelf && shelf.dataset.shelf !== after.status && !v.dataset.left) { leaving.push(v); }
    });
    leaving.forEach(function (v) { moveFocusFrom(v); v.dataset.left = '1'; v.hidden = true; });

    document.dispatchEvent(new CustomEvent('seans:state', { detail: { id: String(id), before: before, after: after, leaves: leaving.length > 0 } }));

    if (options.silent) { return; }
    var lost = lostData(before, after);
    if (!leaving.length && !lost.length && !options.undoable) { return; }

    var title = (host && host.dataset.title) || 'Yapım';
    var text = options.message
      ? options.message(after)
      : '“' + title + '” → ' + S.STATUS[after.status].label + (lost.length ? '; ' + lost.join(', ') : '') + '.';
    S.toast({
      message: text,
      returnFocus: options.button,
      action: { label: 'Geri al', run: function () { undo(id, before, after); } }
    });
  }

  /* Çekirdek: isteği çalıştırır, sonucu uygular, hatada iyimser değişikliği geri alır. */
  S.change = async function (id, host, call, options) {
    options = options || {};
    if (busy[id]) {
      if (options.rollback) { options.rollback(); }
      return null;
    }
    busy[id] = true;
    var rollback = options.optimistic ? options.optimistic() : null;
    var button = options.button;
    if (button) { button.setAttribute('aria-busy', 'true'); }
    try {
      var change = await call();
      apply(id, host, change, options);
      return change;
    } catch (e) {
      if (rollback) { rollback(); }
      if (options.rollback) { options.rollback(); }
      S.errorToast(e);
      return null;
    } finally {
      busy[id] = false;
      if (button) { button.removeAttribute('aria-busy'); }
    }
  };

  function url(id, action) { return '/api/media/' + id + '/' + action; }

  function setStatus(id, host, button, status) {
    var previous = host.dataset.status;
    return S.change(id, host, function () { return S.api('POST', url(id, 'status'), { status: status }); }, {
      button: button,
      optimistic: function () { paint(id, { status: status }); return function () { paint(id, { status: previous }); }; }
    });
  }
  S.setStatus = setStatus;

  function cycle(id, host, button) {
    var previous = host.dataset.status;
    return S.change(id, host, function () { return S.api('POST', url(id, 'cycle')); }, {
      button: button,
      optimistic: function () { paint(id, { status: S.NEXT[previous] }); return function () { paint(id, { status: previous }); }; }
    });
  }

  function toggleFavorite(id, host, button) {
    var want = button.getAttribute('aria-pressed') !== 'true';
    return S.change(id, host, function () { return S.api('POST', url(id, 'favorite'), { favorite: want }); }, {
      button: button,
      optimistic: function () { paint(id, { favorite: want }); return function () { paint(id, { favorite: !want }); }; }
    });
  }

  /* Bölüm ilerlemesi mutlak değerle gönderilir: aynı istek iki kez gitse de sonuç aynıdır. */
  function setProgress(id, host, button, watched, options) {
    var total = parseInt(host.dataset.total, 10);
    if (watched < 0 || (total && watched > total)) { return Promise.resolve(null); }
    return S.change(id, host, function () { return S.api('POST', url(id, 'progress'), { episodesWatched: watched }); },
      Object.assign({ button: button }, options || {}));
  }
  S.setProgress = setProgress;

  document.addEventListener('click', function (event) {
    var button = event.target.closest('[data-action]');
    if (!button || button.closest('fieldset')) { return; }
    var host = button.closest('[data-id]');
    if (!host) { return; }
    var id = host.dataset.id;
    var watched = parseInt(host.dataset.watched, 10) || 0;
    switch (button.dataset.action) {
      case 'cycle': cycle(id, host, button); break;
      case 'status': setStatus(id, host, button, button.dataset.status); break;
      case 'favorite': toggleFavorite(id, host, button); break;
      case 'next-episode': setProgress(id, host, button, watched + 1); break;
      case 'prev-episode': setProgress(id, host, button, watched - 1); break;
      default: return;
    }
  });
})();
