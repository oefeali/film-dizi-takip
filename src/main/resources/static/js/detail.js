/* Seans — yapım sayfası: bilet koçanı (durum, puan, izleme tarihi, not) ve dizide sezon haritası.
 * Durum/favori/bölüm istekleri actions.js çekirdeğinden (S.change) geçer; sayfa "seans:state" olayıyla yeniden boyanır.
 * Silme düz bir POST formudur: kütüphanede sunucudan gelen "Geri al" düğmesi çıkar (JavaScript olmadan da çalışır). */
(function () {
  'use strict';

  var S = window.Seans;
  var main = S && S.$('main.detail');
  if (!main) { return; }

  var id = main.dataset.id;

  var statusSeg = S.$('#status-seg');
  var ruler = S.$('#rating-ruler');
  var ratingValue = S.$('#rating-value');
  var clearRating = S.$('#rating-clear');
  var watchedBlock = S.$('#watched-block');
  var watchedText = S.$('#watched-text');
  var dateInput = S.$('#watched-on');
  var seasonMap = S.$('#season-map');

  var LONG_DATE = new Intl.DateTimeFormat('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' });

  function formatDate(iso) {
    if (!iso) { return ''; }
    var parts = iso.split('-');
    return LONG_DATE.format(new Date(+parts[0], +parts[1] - 1, +parts[2]));
  }

  function checkRadios(container, name, value) {
    S.$$('input[name="' + name + '"]', container).forEach(function (r) {
      r.checked = value !== null && value !== undefined && r.value === String(value);
    });
  }

  /* ───── Sunucudan gelen son durumu koçana ve sezon haritasına yansıt ───── */
  function paintRecord(st) {
    checkRadios(statusSeg, 'status', st.status);
    checkRadios(ruler, 'rating', st.rating);
    if (ratingValue) { ratingValue.textContent = st.rating ? String(st.rating) : '—'; }
    if (clearRating) { clearRating.hidden = !st.rating; }

    if (watchedBlock) {
      watchedBlock.hidden = st.status !== 'IZLENDI';
      if (dateInput) { dateInput.value = st.watchedOn || ''; }
      if (watchedText) {
        watchedText.textContent = '';
        if (st.watchedOn) {
          var time = document.createElement('time');
          time.dateTime = st.watchedOn;
          time.textContent = formatDate(st.watchedOn);
          watchedText.appendChild(time);
          watchedText.appendChild(document.createTextNode(' tarihinde izledin.'));
        }
      }
    }
    if (st.episodesWatched !== undefined) { paintSeasons(st.episodesWatched || 0); }
  }

  function paintSeasons(watched) {
    if (!seasonMap) { return; }
    var eps = S.$$('.ep', seasonMap);
    var focusTarget = Math.min(watched + 1, eps.length);
    eps.forEach(function (ep) {
      var n = parseInt(ep.dataset.ep, 10);
      ep.classList.toggle('is-watched', n <= watched);
      ep.classList.toggle('is-next', n === watched + 1);
      ep.tabIndex = n === focusTarget ? 0 : -1;
      var base = ep.getAttribute('aria-label').replace(/, izlendi$/, '');
      ep.setAttribute('aria-label', n <= watched ? base + ', izlendi' : base);
    });
    S.$$('.season', seasonMap).forEach(function (row) {
      var rowEps = S.$$('.ep', row);
      var done = rowEps.filter(function (ep) { return ep.classList.contains('is-watched'); }).length;
      row.classList.toggle('is-complete', done === rowEps.length);
      var count = S.$('.season__count', row);
      if (count) { count.textContent = done + '/' + rowEps.length; }
    });
  }

  document.addEventListener('seans:state', function (e) {
    if (e.detail.id === String(id)) { paintRecord(e.detail.after); }
  });

  /* ───── Durum ───── */
  if (statusSeg) {
    S.onCommit(statusSeg, function (radio) {
      var previous = main.dataset.status;
      if (radio.value === previous) { return; }
      S.setStatus(id, main, null, radio.value).then(function (change) {
        if (!change) { checkRadios(statusSeg, 'status', previous); }
      });
    });
  }

  /* ───── Puan ───── */
  function sendRating(value) {
    var previous = ratingValue && ratingValue.textContent !== '—' ? parseInt(ratingValue.textContent, 10) : null;
    if (ratingValue) { ratingValue.textContent = value ? String(value) : '—'; }       // iyimser
    if (clearRating) { clearRating.hidden = !value; }
    S.change(id, main, function () {
      return S.api('POST', '/api/media/' + id + '/rating', { rating: value });
    }, {
      rollback: function () {
        checkRadios(ruler, 'rating', previous);
        if (ratingValue) { ratingValue.textContent = previous ? String(previous) : '—'; }
        if (clearRating) { clearRating.hidden = !previous; }
      }
    });
  }

  if (ruler) {
    S.onCommit(ruler, function (radio) { sendRating(parseInt(radio.value, 10)); });
  }
  if (clearRating) {
    clearRating.addEventListener('click', function () {
      checkRadios(ruler, 'rating', null);
      sendRating(null);
      var first = S.$('input[name="rating"]', ruler);
      if (first) { first.focus(); }
    });
  }

  /* ───── İzleme tarihi ───── */
  if (dateInput) {
    var lastDate = dateInput.value;
    var dateTimer = null;
    dateInput.addEventListener('change', function () {
      clearTimeout(dateTimer);
      dateTimer = setTimeout(function () {
        var value = dateInput.value || null;
        if ((value || '') === lastDate) { return; }
        S.change(id, main, function () {
          return S.api('POST', '/api/media/' + id + '/watched-on', { date: value });
        }, {
          rollback: function () { dateInput.value = lastDate; }
        }).then(function (change) { if (change) { lastDate = change.after.watchedOn || ''; } });
      }, 500);
    });
  }

  /* ───── Sezon haritası: bir kareye basmak "buraya kadar izledim" demektir (Geri al ile döner) ───── */
  if (seasonMap) {
    seasonMap.addEventListener('click', function (e) {
      var ep = e.target.closest('.ep');
      if (!ep) { return; }
      var n = parseInt(ep.dataset.ep, 10);
      var watched = parseInt(main.dataset.watched, 10) || 0;
      var target = n === watched ? n - 1 : n;           // son izlenen kareye tekrar basmak onu geri alır
      S.setProgress(id, main, null, target, {
        undoable: Math.abs(target - watched) > 1,
        message: function (after) {
          return after.nextEpisodeLabel
            ? 'İlerleme güncellendi; sıradaki: ' + after.nextEpisodeLabel + '.'
            : 'Tüm bölümler izlendi olarak işaretlendi.';
        }
      });
    });

    /* Klavye: oklar kareler arasında gezer (dolaşan tabindex), Enter/Space işaretler */
    seasonMap.addEventListener('keydown', function (e) {
      var ep = e.target.closest('.ep');
      if (!ep) { return; }
      var eps = S.$$('.ep', seasonMap);
      var i = eps.indexOf(ep);
      var next = null;
      if (e.key === 'ArrowRight') { next = eps[i + 1]; }
      else if (e.key === 'ArrowLeft') { next = eps[i - 1]; }
      else if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        var row = ep.closest('.season');
        var sibling = e.key === 'ArrowDown' ? row.nextElementSibling : row.previousElementSibling;
        if (sibling) {
          var col = S.$$('.ep', row).indexOf(ep);
          var targetEps = S.$$('.ep', sibling);
          next = targetEps[Math.min(col, targetEps.length - 1)];
        }
      }
      else if (e.key === 'Home') { next = eps[0]; }
      else if (e.key === 'End') { next = eps[eps.length - 1]; }
      if (!next) { return; }
      e.preventDefault();
      eps.forEach(function (x) { x.tabIndex = -1; });
      next.tabIndex = 0;
      next.focus();
    });
  }

  /* ───── Not: yazarken kendiliğinden kaydet (800 ms), alandan çıkınca ve sayfadan ayrılırken de ───── */
  var notes = S.$('#notes');
  var notesStatus = S.$('#notes-status');
  if (notes) {
    var saved = notes.value;
    var timer = null;

    var save = function () {
      clearTimeout(timer);
      if (notes.value === saved) { return; }
      var sent = notes.value;
      notesStatus.textContent = 'Kaydediliyor…';
      S.api('PUT', '/api/media/' + id + '/notes', { notes: sent }).then(function () {
        saved = sent;
        notesStatus.textContent = 'Not kaydedildi.';
      }).catch(function (e) {
        notesStatus.textContent = 'Not kaydedilemedi: ' + e.message;
      });
    };

    notes.addEventListener('input', function () {
      clearTimeout(timer);
      notesStatus.textContent = '';
      timer = setTimeout(save, 800);
    });
    notes.addEventListener('blur', save);

    /* Sayfa kapanırken bekleyen not kaybolmasın: keepalive istek sekme kapanırken de tamamlanır */
    var flush = function () {
      if (notes.value === saved) { return; }
      try {
        fetch('/api/media/' + id + '/notes', {
          method: 'PUT', keepalive: true, credentials: 'same-origin',
          headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
          body: JSON.stringify({ notes: notes.value })
        });
        saved = notes.value;
      } catch (e) { /* yok say */ }
    };
    window.addEventListener('pagehide', flush);
    document.addEventListener('visibilitychange', function () { if (document.visibilityState === 'hidden') { flush(); } });
  }

  /* ───── Silme: çifte gönderimi engelle ───── */
  var deleteForm = S.$('#delete-form');
  if (deleteForm) {
    deleteForm.addEventListener('submit', function (e) {
      var button = S.$('#delete-btn');
      if (button.getAttribute('aria-busy') === 'true') { e.preventDefault(); return; }
      button.setAttribute('aria-busy', 'true');
    });
  }
})();
