/* Seans — kütüphane: süzgeç formu, anlık arama, mobilde süzgeç satırı, durum sayaçları.
 * İlerici iyileştirme: JavaScript yoksa form düz bir GET formudur ("Süz" düğmesi görünür).
 * Kayıt modeli: işaretçiyle seçilen süzgeç hemen uygulanır; klavyede oklar yalnızca seçimi taşır, Space/Enter ya da
 * gruptan çıkış uygular (core.js S.onCommit). */
(function () {
  'use strict';

  var S = window.Seans;
  var form = S && S.$('#library-form');
  if (!form) { return; }

  var grid = S.$('#library-grid');
  var search = S.$('#f-q');
  var countLabel = S.$('#result-count');
  var totalText = countLabel ? countLabel.textContent : '';
  var emptyBox = S.$('#library-empty');
  var emptyTitle = emptyBox ? S.$('h3', emptyBox) : null;
  var emptyText = S.$('#library-empty-text');
  var emptyDefaults = emptyBox ? { title: emptyTitle.textContent, text: emptyText.textContent } : null;

  /* ───── Gönderim: boş ve varsayılan değerler adres çubuğuna yazılmaz; süzgeç değişince 1. sayfaya dönülür ───── */
  var DEFAULTS = { sort: 'YENI', view: 'GRID' };

  form.addEventListener('submit', function () {
    S.$$('input, select', form).forEach(function (control) {
      if (!control.name) { return; }
      if (control.type === 'radio' && !control.checked) { return; }
      var empty = control.value === '' && control.type !== 'checkbox';
      if (empty || DEFAULTS[control.name] === control.value) { control.disabled = true; }
    });
  });

  /* Geri/ileri ile dönüşte (bfcache) devre dışı kalmış alanları yeniden etkinleştir */
  window.addEventListener('pageshow', function (e) {
    if (e.persisted) { S.$$('input:disabled, select:disabled', form).forEach(function (c) { c.disabled = false; }); }
  });

  S.onCommit(form, function (control) {
    if (control === search) { return; }
    form.requestSubmit();
  });

  /* ───── Mobil: ikinci süzgeç satırı ───── */
  var toggle = S.$('[data-toggle-filters]', form);
  var more = S.$('#toolbar-more', form);
  if (toggle && more) {
    toggle.hidden = false;
    toggle.addEventListener('click', function () {
      var open = more.classList.toggle('is-open');
      toggle.setAttribute('aria-expanded', String(open));
    });
  }

  /* ───── Anlık arama: yazarken bu sayfadaki öğeleri süz; Enter tüm kütüphanede sunucuda arar ───── */
  function items() { return grid ? S.$$('[data-search]', grid) : []; }

  function refresh() {
    var needle = search ? S.fold(search.value) : '';
    var visible = 0;
    items().forEach(function (item) {
      var misses = needle && (item.dataset.search || '').indexOf(needle) === -1;
      item.hidden = !!misses || item.dataset.left === '1';
      if (!item.hidden) { visible++; }
    });
    if (countLabel) {
      countLabel.textContent = needle ? S.number.format(visible) : totalText;
    }
    if (!emptyBox || !grid) { return; }
    emptyBox.hidden = visible !== 0;
    if (visible === 0) {
      emptyTitle.textContent = needle ? 'Bu sayfada eşleşen yapım yok.' : 'Bu görünümde başka yapım kalmadı.';
      emptyText.textContent = needle
        ? '“' + search.value.trim() + '” bu sayfadaki yapımlarla eşleşmiyor. Enter’a basarak tüm kütüphanede ara.'
        : 'Durumunu değiştirdiğin yapımlar diğer sekmelerde.';
    } else {
      emptyTitle.textContent = emptyDefaults.title;
      emptyText.textContent = emptyDefaults.text;
    }
  }

  if (search && grid) {
    search.addEventListener('input', refresh);
    search.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && search.value) { e.preventDefault(); search.value = ''; refresh(); }
    });
  }

  /* ───── Bir yapımın durumu değişince: sekme sayaçlarını güncelle, görünümden çıkanı gizle ───── */
  document.addEventListener('seans:state', function (e) {
    var d = e.detail;
    if (d.before.status !== d.after.status) {
      S.$$('[data-status-count]', form).forEach(function (counter) {
        var n = parseInt(counter.dataset.count, 10) || 0;
        if (counter.dataset.statusCount === d.before.status) { n -= 1; }
        if (counter.dataset.statusCount === d.after.status) { n += 1; }
        counter.dataset.count = String(Math.max(0, n));
        counter.textContent = counter.dataset.count;
      });
    }
    if (d.leaves && countLabel && !search.value) {
      var remaining = items().filter(function (i) { return !i.hidden; }).length;
      var total = parseInt(totalText.replace(/\./g, ''), 10);
      if (!isNaN(total)) { totalText = S.number.format(Math.max(0, total - 1)); }
      if (!remaining && !grid) { return; }
    }
    refresh();
  });
})();
