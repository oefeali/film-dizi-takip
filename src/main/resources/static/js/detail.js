/* Seans — yapım (detay) sayfası: "Senin kaydın" denetimleri.
 * Durum, bölüm, favori: actions.js çekirdeği (S.change). Burada puan cetveli, izleme tarihi, not otomatik kaydı ve silme var. */
(function () {
  'use strict';

  var S = window.Seans;
  var main = S && S.$('main.detail');
  if (!main) { return; }

  var id = main.dataset.id;
  var title = main.dataset.title;
  var isSeries = main.dataset.series === 'true';

  var statusSeg = S.$('#status-seg');
  var ruler = S.$('#rating-ruler');
  var readout = S.$('#rating-readout');
  var clearRating = S.$('#rating-clear');
  var dateInput = S.$('#watched-on');
  var dateHelp = S.$('#watched-on-help');
  var favButton = S.$('#fav-toggle');
  var favText = S.$('#fav-text');

  /* ───── Sunucudan gelen durumu denetimlere yansıt ───── */
  function paintRecord(st) {
    main.dataset.status = st.status;

    S.$$('input[name="status"]', statusSeg).forEach(function (radio) { radio.checked = radio.value === st.status; });

    if (dateInput) {
      dateInput.disabled = st.status !== 'IZLENDI';
      dateInput.value = st.watchedOn || '';
      if (dateHelp) {
        dateHelp.textContent = st.status === 'IZLENDI'
          ? 'Gelecek bir tarih seçilemez.'
          : 'Yalnızca “İzlendi” durumundaki yapımlar için.';
      }
    }

    S.$$('input[name="rating"]', ruler).forEach(function (radio) {
      radio.checked = st.rating !== null && st.rating !== undefined && parseInt(radio.value, 10) === st.rating;
    });
    if (readout) { readout.textContent = st.rating ? st.rating + ' / 10' : '—'; }
    if (clearRating) { clearRating.hidden = !st.rating; }

    if (favButton) {
      favButton.setAttribute('aria-pressed', String(!!st.favorite));
      if (favText) { favText.textContent = st.favorite ? 'Favorilerde' : 'Favorilere ekle'; }
    }

    if (isSeries) {
      var text = S.$('#progress-text');
      var percent = S.$('#progress-percent');
      var meter = S.$('#progress-meter');
      var watched = st.episodesWatched || 0;
      if (text) {
        text.textContent = st.episodesTotal
          ? watched + '/' + st.episodesTotal + ' bölüm'
          : watched + ' bölüm';
      }
      if (percent && st.episodesTotal) { percent.textContent = '%' + st.progressPercent; }
      if (meter) {
        meter.max = st.episodesTotal || watched + 1;
        meter.value = watched;
      }
    }
  }

  document.addEventListener('seans:state', function (e) {
    if (String(e.detail.id) === String(id)) { paintRecord(e.detail.after); }
  });

  function currentStatus() {
    var checked = S.$('input[name="status"]:checked', statusSeg);
    return checked ? checked.value : main.dataset.status;
  }

  /* ───── Durum ───── */
  if (statusSeg) {
    statusSeg.addEventListener('change', function (e) {
      var wanted = e.target.value;
      var previous = main.dataset.status;
      S.change(id, main, function () {
        return S.api('POST', '/api/media/' + id + '/status', { status: wanted });
      }, {
        kind: 'status',
        rollback: function () {
          S.$$('input[name="status"]', statusSeg).forEach(function (r) { r.checked = r.value === previous; });
        }
      });
    });
  }

  /* ───── Puan ───── */
  function sendRating(value) {
    var before = S.$('input[name="rating"]:checked', ruler);
    var previous = before ? parseInt(before.value, 10) : null;
    S.change(id, main, function () {
      return S.api('POST', '/api/media/' + id + '/rating', { rating: value });
    }, {
      kind: 'rating',
      rollback: function () {
        S.$$('input[name="rating"]', ruler).forEach(function (r) { r.checked = previous !== null && parseInt(r.value, 10) === previous; });
      }
    });
  }

  if (ruler) {
    ruler.addEventListener('change', function (e) {
      var n = parseInt(e.target.value, 10);
      if (readout) { readout.textContent = n + ' / 10'; }    // iyimser
      if (clearRating) { clearRating.hidden = false; }
      sendRating(n);
    });
  }
  if (clearRating) {
    clearRating.addEventListener('click', function () {
      S.$$('input[name="rating"]', ruler).forEach(function (r) { r.checked = false; });
      if (readout) { readout.textContent = '—'; }
      clearRating.hidden = true;
      sendRating(null);
    });
  }

  /* ───── İzleme tarihi ───── */
  if (dateInput) {
    var lastDate = dateInput.value;
    dateInput.addEventListener('change', function () {
      var value = dateInput.value || null;
      S.change(id, main, function () {
        return S.api('POST', '/api/media/' + id + '/watched-on', { date: value });
      }, {
        kind: 'date',
        rollback: function () { dateInput.value = lastDate; }
      }).then(function (change) { if (change) { lastDate = change.after.watchedOn || ''; } });
    });
  }

  /* ───── Not: yazarken kendiliğinden kaydet (900 ms bekleme), alandan çıkınca ve sayfadan ayrılırken de ───── */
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
        notesStatus.textContent = 'Kaydedildi.';
      }).catch(function (e) {
        notesStatus.textContent = 'Kaydedilemedi: ' + e.message;
      });
    };

    notes.addEventListener('input', function () {
      clearTimeout(timer);
      timer = setTimeout(save, 900);
    });
    notes.addEventListener('blur', save);

    /* Sayfa kapanırken bekleyen not kaybolmasın: keepalive istek tarayıcı kapanırken de tamamlanır */
    var flush = function () {
      if (notes.value !== saved) {
        try {
          fetch('/api/media/' + id + '/notes', {
            method: 'PUT', keepalive: true, credentials: 'same-origin',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ notes: notes.value })
          });
          saved = notes.value;
        } catch (e) { /* yok say */ }
      }
    };
    window.addEventListener('pagehide', flush);
    document.addEventListener('visibilitychange', function () { if (document.visibilityState === 'hidden') { flush(); } });
  }

  /* ───── Silme: sunucuda hemen uygulanır, kütüphanede 8 sn "Geri al" sunulur ───── */
  var deleteForm = S.$('#delete-form');
  if (deleteForm) {
    deleteForm.addEventListener('submit', async function (e) {
      e.preventDefault();
      var button = S.$('#delete-btn');
      button.setAttribute('aria-busy', 'true');
      try {
        var snapshot = await S.api('DELETE', '/api/media/' + id);
        S.rememberDeletion(snapshot, title);
        window.location.href = '/media';
      } catch (err) {
        button.removeAttribute('aria-busy');
        S.errorToast(err);
      }
    });
  }

  /* İlk yüklemede de bir kez boya: sayfa sunucudan gelen değerle zaten tutarlı, ama klavye odağı/readout garanti olsun */
  readout && (readout.textContent = readout.textContent || '—');
  void currentStatus;
})();
