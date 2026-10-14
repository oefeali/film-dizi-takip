/* Seans — hızlı eylemler: durum döngüsü, favori, bölüm ilerletme.
 * Kartlarda, ana sayfadaki "Devam ediyorsun" satırlarında ve detay sayfasında aynı çekirdek kullanılır.
 *
 * Davranış ilkeleri (design.md "Microinteractions stance"):
 *  - Sessiz başarı: görünen sonuç için bildirim yok.
 *  - Bildirim yalnızca (a) veri kaybı (ilerleme/tarih sıfırlandı) ya da (b) yapım görünümden çıktığında ("Geri al") ve hatalarda.
 *  - İyimser güncelleme (favori, durum): ekran hemen değişir, hata olursa geri alınır.
 *  - Aynı yapımda iki isteği aynı anda çalıştırma (çifte tıklama koruması).
 * Sunucu her değişiklikte {before, after} döner; "Geri al" before durumunu olduğu gibi geri yükler.
 */
(function () {
  'use strict';

  var S = window.Seans;
  if (!S) { return; }

  var busy = {};

  function views(id) { return S.$$('[data-id="' + id + '"]'); }

  function readState(host) {
    var fav = S.$('.fav-btn', host);
    return { status: host.dataset.status, favorite: !!fav && fav.getAttribute('aria-pressed') === 'true' };
  }

  /* Bir yapımın tüm temsillerini (kart, satır, detay) verilen durumla boyar. Verilmeyen alanlara dokunmaz. */
  function paint(id, st) {
    views(id).forEach(function (host) {
      if (st.status !== undefined && 'status' in host.dataset) { host.dataset.status = st.status; }

      var statusButton = S.$('.status-btn', host);
      if (statusButton && st.status !== undefined) {
        var info = S.STATUS[st.status];
        var label = S.$('.status-btn__label', statusButton);
        var use = S.$('use', statusButton);
        if (label) { label.textContent = info.label; }
        if (use) { use.setAttribute('href', info.icon); }
        statusButton.setAttribute('aria-label', info.label + ' — durumu değiştir: ' + (host.dataset.title || ''));
      }

      if (st.favorite !== undefined) {
        var fav = S.$('.fav-btn', host);
        if (fav) {
          fav.setAttribute('aria-pressed', String(st.favorite));
          fav.setAttribute('aria-label', (st.favorite ? 'Favorilerden çıkar: ' : 'Favorilere ekle: ') + (host.dataset.title || ''));
        }
        host.classList.toggle('is-fav', !!st.favorite);
      }

      if (st.episodesTotal !== undefined && st.episodesTotal !== null && st.episodesWatched !== undefined) {
        var meter = S.$('.resume__progress .meter', host);
        var count = S.$('.resume__count', host);
        var watched = st.episodesWatched || 0;
        if (meter) {
          meter.value = watched;
          meter.setAttribute('aria-label', 'Bölüm ilerlemesi: ' + watched + ' / ' + st.episodesTotal);
        }
        if (count) { count.textContent = watched + '/' + st.episodesTotal + ' bölüm'; }
      }
    });
  }

  /* Kaybedilen veri var mı? (durum değişikliği ilerlemeyi ya da izleme tarihini sildiyse Geri al sunulur) */
  function lostData(before, after, kind) {
    if (kind !== 'status') { return []; }
    var lost = [];
    if ((before.episodesWatched || 0) > (after.episodesWatched || 0)) { lost.push('ilerleme sıfırlandı'); }
    if (before.watchedOn && !after.watchedOn) { lost.push('izleme tarihi silindi'); }
    return lost;
  }

  async function undo(id, before) {
    try {
      var change = await S.api('POST', '/api/media/' + id + '/restore', before);
      views(id).forEach(function (v) { v.hidden = false; delete v.dataset.left; });
      afterChange(id, null, change, { silent: true });
    } catch (e) {
      S.errorToast(e);
    }
  }

  function afterChange(id, host, change, options) {
    var before = change.before;
    var after = change.after;
    paint(id, after);

    /* Raf/süzgeç dışına çıktı mı? (ör. "İzlenecek" sekmesinde bir yapım "İzleniyor" oldu) */
    var shelf = host ? host.closest('[data-shelf]') : null;
    var leaves = !!(shelf && shelf.dataset.shelf && shelf.dataset.shelf !== after.status);
    if (leaves) {
      views(id).forEach(function (v) {
        if (v.closest('[data-shelf]')) { v.dataset.left = '1'; v.hidden = true; }
      });
    }

    document.dispatchEvent(new CustomEvent('seans:state', { detail: { id: id, before: before, after: after, leaves: leaves } }));

    if (options && options.silent) { return; }
    var lost = lostData(before, after, options && options.kind);
    if (!leaves && !lost.length) { return; }

    var title = (host && host.dataset.title) || 'Yapım';
    var text = '“' + title + '” → ' + S.STATUS[after.status].label + (lost.length ? '; ' + lost.join(', ') : '') + '.';
    S.toast({ message: text, action: { label: 'Geri al', run: function () { undo(id, before); } } });
  }

  /* Çekirdek: isteği çalıştırır, sonucu uygular, hatada geri alır. Detay sayfası da bunu kullanır. */
  S.change = async function (id, host, call, options) {
    options = options || {};
    if (busy[id]) {
      if (options.rollback) { options.rollback(); }
      return null;
    }
    busy[id] = true;
    var rollbackOptimistic = options.optimistic ? options.optimistic() : null;
    if (options.button) { options.button.setAttribute('aria-busy', 'true'); }
    try {
      var change = await call();
      afterChange(id, host, change, options);
      return change;
    } catch (e) {
      if (rollbackOptimistic) { rollbackOptimistic(); }
      if (options.rollback) { options.rollback(); }
      S.errorToast(e);
      return null;
    } finally {
      busy[id] = false;
      if (options.button) { options.button.removeAttribute('aria-busy'); }
    }
  };

  function cycle(id, host, button) {
    var prev = readState(host);
    var next = S.NEXT[prev.status];
    return S.change(id, host, function () { return S.api('POST', '/api/media/' + id + '/cycle'); }, {
      kind: 'status',
      button: button,
      optimistic: function () { paint(id, { status: next }); return function () { paint(id, prev); }; }
    });
  }

  function setStatus(id, host, button, status) {
    var prev = readState(host);
    return S.change(id, host, function () { return S.api('POST', '/api/media/' + id + '/status', { status: status }); }, {
      kind: 'status',
      button: button,
      optimistic: function () { paint(id, { status: status }); return function () { paint(id, prev); }; }
    });
  }

  function toggleFavorite(id, host, button) {
    var want = button.getAttribute('aria-pressed') !== 'true';
    var prev = readState(host);
    return S.change(id, host, function () { return S.api('POST', '/api/media/' + id + '/favorite', { favorite: want }); }, {
      kind: 'favorite',
      button: button,
      optimistic: function () { paint(id, { favorite: want }); return function () { paint(id, { favorite: prev.favorite }); }; }
    });
  }

  function episode(id, host, button, delta) {
    return S.change(id, host, function () { return S.api('POST', '/api/media/' + id + '/episode', { delta: delta }); }, {
      kind: 'episode',
      button: button
    });
  }

  document.addEventListener('click', function (event) {
    var button = event.target.closest('[data-action]');
    if (!button) { return; }
    var host = button.closest('[data-id]');
    if (!host) { return; }
    var id = host.dataset.id;
    switch (button.dataset.action) {
      case 'cycle': cycle(id, host, button); break;
      case 'status': setStatus(id, host, button, button.dataset.status); break;
      case 'favorite': toggleFavorite(id, host, button); break;
      case 'episode': episode(id, host, button, parseInt(button.dataset.delta, 10) || 1); break;
      default: break;
    }
  });
})();
