/* Seans — formlar (yapım ve tür): hata özetine odak, kaydedilmemiş değişiklik uyarısı, çifte gönderim koruması.
 * Yapım formunda ayrıca: katalogdan doldurma (TVmaze / Wikipedia), film/dizi alanları, canlı kart önizlemesi.
 * JavaScript yoksa tüm alanlar görünür kalır ve form normal POST ile gönderilir (sunucu doğrular). */
(function () {
  'use strict';

  var S = window.Seans;
  var form = S && (S.$('#media-form') || S.$('#category-form'));
  if (!form) { return; }

  /* ───── Hata özeti: yüklemede odak alır; bağlantı ilgili alanı (gerekirse açılır bölümü açarak) odaklar ───── */
  var summary = S.$('#form-errors');
  if (summary) {
    summary.focus();
    summary.addEventListener('click', function (e) {
      var link = e.target.closest('a[href^="#"]');
      if (!link) { return; }
      var target = document.getElementById(link.getAttribute('href').slice(1));
      if (!target) { return; }
      e.preventDefault();
      var details = target.closest('details');
      if (details) { details.open = true; }
      var field = target.matches('input, select, textarea') ? target : S.$('input, select, textarea', target);
      (field || target).focus();
    });
  }

  /* ───── Kaydedilmemiş değişiklik uyarısı ───── */
  function snapshot() {
    return Array.from(new FormData(form).entries()).map(function (pair) { return pair[0] + '=' + pair[1]; }).join('&');
  }
  var initial = snapshot();
  var submitting = false;
  window.addEventListener('beforeunload', function (e) {
    if (!submitting && snapshot() !== initial) {
      e.preventDefault();
      e.returnValue = '';
    }
  });

  /* ───── Çifte gönderim koruması ───── */
  var saveButton = S.$('#save-btn');
  form.addEventListener('submit', function (e) {
    if (submitting) { e.preventDefault(); return; }
    submitting = true;
    if (saveButton) { saveButton.setAttribute('aria-busy', 'true'); }
  });
  window.addEventListener('pageshow', function () {
    submitting = false;
    if (saveButton) { saveButton.removeAttribute('aria-busy'); }
  });

  // Not: form.id kullanılmaz; formdaki name="id" gizli alanı bu özelliği gölgeler.
  if (!form.matches('#media-form')) { return; }

  /* ════════════════════════════ Yapım formu ════════════════════════════ */
  var field = function (name) { return form.elements[name]; };
  var typeRadios = S.$$('input[name="type"]', form);
  var seriesFields = S.$$('[data-series-only]', form);

  function checkedValue(name) {
    var found = S.$('input[name="' + name + '"]:checked', form);
    return found ? found.value : '';
  }

  function setValue(name, value) {
    var control = field(name);
    if (!control || value === undefined || value === null) { return; }
    control.value = String(value);
  }

  function setRadio(name, value) {
    S.$$('input[name="' + name + '"]', form).forEach(function (r) { r.checked = r.value === String(value); });
  }

  /* ───── Film / dizi: dizi alanları ve etiketler ───── */
  function applyType() {
    var type = checkedValue('type');
    var series = type === 'DIZI';
    seriesFields.forEach(function (f) { f.hidden = !series; });
    S.$$('input[name="catalog-type"]').forEach(function (r) { r.checked = r.value === type; });
    var director = S.$('#director-label');
    var runtime = S.$('#runtime-label');
    if (director) { director.textContent = series ? 'Yaratıcı' : 'Yönetmen'; }
    if (runtime) { runtime.textContent = series ? 'Bölüm süresi' : 'Süre'; }
  }

  /* ───── Canlı önizleme ───── */
  var card = S.$('#preview-card');
  var frame = S.$('#preview-frame');
  var img = S.$('#preview-img');
  var platformLabels = {};
  S.$$('option', field('platform')).forEach(function (o) { platformLabels[o.value] = o.textContent; });

  function updatePreview() {
    var ratingOut = S.$('#form-rating');
    var rating = checkedValue('rating');
    if (ratingOut) { ratingOut.textContent = rating || '—'; }
    if (!card) { return; }

    var title = field('title').value.trim();
    var status = checkedValue('watchStatus') || 'IZLENECEK';
    var platform = field('platform').value;
    var meta = [field('releaseYear').value.trim(), platform === 'DIGER' ? '' : platformLabels[platform]].filter(Boolean);

    S.$('#preview-title').textContent = title || 'Yeni yapım';
    S.$('#preview-fallback').textContent = title || 'Başlık';
    S.$('#preview-initial').textContent = (Array.from(title)[0] || '?').toLocaleUpperCase('tr-TR');
    S.$('#preview-meta').textContent = meta.join(' · ');
    S.$('#preview-glyph').setAttribute('href', S.STATUS[status].icon);
    card.setAttribute('data-status', status);

    var score = S.$('#preview-score');
    score.hidden = !rating;
    S.$('b', score).textContent = rating;

    var url = field('posterUrl').value.trim();
    var valid = /^https:\/\/\S+$/.test(url);
    if (valid && img.getAttribute('src') !== url) {
      frame.classList.remove('is-missing');
      img.src = url;
    }
    img.hidden = !valid;
    frame.classList.toggle('frame--none', !valid);
    if (!valid) { frame.classList.remove('is-missing'); }
  }

  form.addEventListener('input', updatePreview);
  form.addEventListener('change', function (e) {
    if (e.target.name === 'type') { applyType(); }
    updatePreview();
  });

  /* "Sezon başına bölüm" yazılınca sezon ve toplam bölüm kendiliğinden hesaplanır */
  var seasonList = field('seasonEpisodes');
  if (seasonList) {
    seasonList.addEventListener('change', function () {
      var parts = seasonList.value.split(',').map(function (s) { return parseInt(s.trim(), 10); });
      if (!seasonList.value.trim() || parts.some(function (n) { return isNaN(n) || n < 1; })) { return; }
      setValue('seasons', parts.length);
      setValue('episodesTotal', parts.reduce(function (a, b) { return a + b; }, 0));
    });
  }

  applyType();
  updatePreview();

  /* ════════════════════════════ Katalogdan doldur ════════════════════════════ */
  var catalog = S.$('#catalog');
  if (!catalog) { return; }
  catalog.hidden = false;

  var query = S.$('#catalog-q');
  var results = S.$('#catalog-results');
  var status = S.$('#catalog-status');
  var source = S.$('#catalog-source');
  var sourceText = S.$('#catalog-source-text');
  var requestId = 0;
  var timer = null;

  function catalogType() { return (S.$('input[name="catalog-type"]:checked', catalog) || {}).value || 'FILM'; }

  function renderHits(hits) {
    results.textContent = '';
    hits.forEach(function (hit) {
      var li = document.createElement('li');
      var button = document.createElement('button');
      button.type = 'button';
      button.className = 'catalog__hit';
      button.dataset.ref = hit.ref;

      var thumb;
      if (hit.posterUrl) {
        thumb = document.createElement('img');
        thumb.className = 'catalog__thumb';
        thumb.alt = '';
        thumb.width = 40; thumb.height = 60;
        thumb.loading = 'lazy';
        thumb.referrerPolicy = 'no-referrer';
        thumb.src = hit.posterUrl;
      } else {
        thumb = document.createElement('span');
        thumb.className = 'catalog__thumb';
      }
      var text = document.createElement('span');
      var title = document.createElement('span');
      title.className = 'catalog__title';
      title.textContent = hit.title + (hit.year ? ' (' + hit.year + ')' : '');
      var sub = document.createElement('span');
      sub.className = 'catalog__sub';
      sub.textContent = hit.subtitle || (hit.type === 'DIZI' ? 'Dizi' : 'Film');
      text.appendChild(title);
      text.appendChild(sub);

      button.appendChild(thumb);
      button.appendChild(text);
      button.appendChild(S.svgIcon('#i-arrow-right'));
      button.setAttribute('aria-label', title.textContent + ', ' + sub.textContent + ': formu bununla doldur');
      li.appendChild(button);
      results.appendChild(li);
    });
  }

  async function searchCatalog() {
    var q = query.value.trim();
    var mine = ++requestId;
    if (q.length < 2) {
      results.textContent = '';
      status.textContent = '';
      return;
    }
    status.textContent = 'Aranıyor…';
    try {
      var hits = await S.api('GET', '/api/catalog/search?type=' + catalogType() + '&q=' + encodeURIComponent(q));
      if (mine !== requestId) { return; }
      renderHits(hits || []);
      status.textContent = hits && hits.length
        ? hits.length + ' sonuç. Birini seçince form dolar.'
        : '“' + q + '” için ' + (catalogType() === 'DIZI' ? 'dizi' : 'film') + ' bulunamadı. Yazımı ya da biçimi değiştirmeyi dene; istersen formu elle doldur.';
    } catch (e) {
      if (mine !== requestId) { return; }
      results.textContent = '';
      status.textContent = e.status === 503
        ? 'Katalog şu an yanıt vermiyor. Formu elle doldurabilirsin.'
        : e.message;
    }
  }

  function selectCategory(hint) {
    if (!hint) { return false; }
    var wanted = hint.toLocaleLowerCase('tr-TR');
    var select = field('categoryId');
    var option = S.$$('option', select).filter(function (o) { return o.textContent.trim().toLocaleLowerCase('tr-TR') === wanted; })[0];
    if (option) { select.value = option.value; return true; }
    return false;
  }

  function fill(d) {
    setRadio('type', d.type);
    setValue('title', d.title);
    setValue('releaseYear', d.releaseYear);
    setValue('runtimeMinutes', d.runtimeMinutes);
    setValue('director', d.director);
    setValue('castMembers', d.castMembers);
    setValue('description', d.description);
    setValue('posterUrl', d.posterUrl);
    setValue('backdropUrl', d.backdropUrl);
    setValue('externalId', d.ref);
    if (d.type === 'DIZI') {
      setValue('seasons', d.seasons);
      setValue('episodesTotal', d.episodesTotal);
      setValue('seasonEpisodes', d.seasonEpisodes);
    }
    if (d.platform && field('platform').querySelector('option[value="' + d.platform + '"]')) {
      setValue('platform', d.platform);
    }
    var categorySet = selectCategory(d.categoryHint);
    applyType();
    updatePreview();
    return categorySet;
  }

  /* Aynı yapım kütüphanede zaten varsa (aynı ad + yıl) kayıttan önce söyle ve bağlantısını ver. */
  async function warnIfDuplicate(details) {
    var old = S.$('#catalog-duplicate');
    if (old) { old.remove(); }
    var hits;
    try { hits = await S.api('GET', '/api/search?limit=5&q=' + encodeURIComponent(details.title)); } catch (e) { return; }
    var same = (hits || []).filter(function (h) {
      return S.fold(h.title) === S.fold(details.title) && (!h.year || !details.releaseYear || h.year === details.releaseYear);
    })[0];
    if (!same) { return; }
    var note = document.createElement('p');
    note.id = 'catalog-duplicate';
    note.className = 'catalog__duplicate';
    note.appendChild(document.createTextNode('Bu yapım kütüphanende zaten var (' + same.statusLabel + '). '));
    var link = document.createElement('a');
    link.href = same.url;
    link.textContent = 'Kayıtlı olanı aç';
    note.appendChild(link);
    note.appendChild(document.createTextNode(' ya da yine de ikinci bir kayıt olarak ekle.'));
    source.appendChild(note);
  }

  async function choose(button) {
    if (button.getAttribute('aria-busy') === 'true') { return; }
    button.setAttribute('aria-busy', 'true');
    status.textContent = 'Ayrıntılar getiriliyor…';
    try {
      var details = await S.api('GET', '/api/catalog/details?ref=' + encodeURIComponent(button.dataset.ref));
      var categorySet = fill(details);
      results.textContent = '';
      status.textContent = '';
      query.value = '';
      sourceText.textContent = '“' + details.title + '” ' + details.source + ' kaynağından dolduruldu'
        + (categorySet ? ' (tür: ' + details.categoryHint + ').' : '. Türü seçmeyi unutma.')
        + ' Kaydetmeden önce kontrol et.';
      source.hidden = false;
      await warnIfDuplicate(details);
      sourceText.setAttribute('tabindex', '-1');
      sourceText.focus();
    } catch (e) {
      button.removeAttribute('aria-busy');
      status.textContent = e.status === 503
        ? 'Katalog şu an yanıt vermiyor. Formu elle doldurabilirsin.'
        : e.message;
    }
  }

  query.addEventListener('input', function () {
    clearTimeout(timer);
    timer = setTimeout(searchCatalog, 300);
  });
  query.addEventListener('keydown', function (e) {
    if (e.key === 'Enter') { e.preventDefault(); clearTimeout(timer); searchCatalog(); }
    else if (e.key === 'Escape' && query.value) { e.preventDefault(); query.value = ''; searchCatalog(); }
    else if (e.key === 'ArrowDown') {
      var first = S.$('.catalog__hit', results);
      if (first) { e.preventDefault(); first.focus(); }
    }
  });
  results.addEventListener('keydown', function (e) {
    if (e.key !== 'ArrowDown' && e.key !== 'ArrowUp') { return; }
    var hits = S.$$('.catalog__hit', results);
    var i = hits.indexOf(document.activeElement);
    if (i === -1) { return; }
    e.preventDefault();
    var next = hits[i + (e.key === 'ArrowDown' ? 1 : -1)];
    (next || query).focus();
  });
  results.addEventListener('click', function (e) {
    var button = e.target.closest('.catalog__hit');
    if (button) { choose(button); }
  });
  S.$$('input[name="catalog-type"]', catalog).forEach(function (radio) {
    radio.addEventListener('change', function () {
      setRadio('type', radio.value);
      applyType();
      updatePreview();
      if (query.value.trim().length >= 2) { searchCatalog(); }
    });
  });
  S.$('#catalog-reset').addEventListener('click', function () {
    var type = catalogType();
    form.reset();
    setValue('externalId', '');
    setRadio('type', type);
    source.hidden = true;
    var duplicate = S.$('#catalog-duplicate');
    if (duplicate) { duplicate.remove(); }
    applyType();
    updatePreview();
    query.focus();
  });
})();
