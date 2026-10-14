/* Seans — kütüphane sayfası: süzgeç formu (otomatik gönderim), anlık arama, mobilde süzgeç satırı.
 * İlerici iyileştirme: JavaScript yoksa form normal GET olarak çalışır ("Süz" düğmesi görünür). */
(function () {
  'use strict';

  var S = window.Seans;
  var form = S && S.$('#library-form');
  if (!form) { return; }

  var grid = S.$('#library-grid');
  var search = S.$('#f-q');
  var countLabel = S.$('#result-count');
  var emptyBox = S.$('#library-empty');
  var emptyText = S.$('#library-empty-text');

  /* ───── Süzgeç değişince formu gönder; boş parametreleri adres çubuğundan çıkar ───── */
  form.addEventListener('change', function (e) {
    if (e.target === search) { return; }
    form.requestSubmit();
  });

  form.addEventListener('submit', function () {
    S.$$('input, select', form).forEach(function (control) {
      var emptyValue = control.value === '' && control.type !== 'checkbox';
      var defaultSort = control.name === 'sort' && control.value === 'YENI';
      if (emptyValue || defaultSort) { control.disabled = true; }
    });
  });

  /* Geri/ileri düğmesiyle dönüşte (bfcache) devre dışı kalmış alanları yeniden etkinleştir */
  window.addEventListener('pageshow', function (e) {
    if (e.persisted) { S.$$('input:disabled, select:disabled', form).forEach(function (c) { c.disabled = false; }); }
  });

  /* ───── Mobil: ikinci süzgeç satırı açılır/kapanır ───── */
  var toggle = S.$('[data-toggle-filters]', form);
  var more = S.$('#toolbar-more', form);
  if (toggle && more) {
    toggle.hidden = false;                       // yalnızca JS varsa görünür (geniş ekranda CSS gizler)
    toggle.setAttribute('aria-expanded', String(more.classList.contains('is-open')));
    toggle.addEventListener('click', function () {
      var open = more.classList.toggle('is-open');
      toggle.setAttribute('aria-expanded', String(open));
    });
  }

  /* ───── Anlık arama: yazarken kartları süz; Enter tüm süzgeçlerle sunucuda yeniden arar ───── */
  function cards() { return grid ? S.$$('.poster', grid) : []; }

  function refresh() {
    var needle = search ? S.fold(search.value) : '';
    var visible = 0;
    cards().forEach(function (card) {
      var missesQuery = needle && (card.dataset.search || '').indexOf(needle) === -1;
      card.hidden = !!missesQuery || card.dataset.left === '1';
      if (!card.hidden) { visible++; }
    });
    if (countLabel) { countLabel.textContent = String(visible); }
    if (emptyBox && grid) {
      emptyBox.hidden = visible !== 0;
      if (visible === 0 && emptyText) {
        emptyText.textContent = needle
          ? '“' + search.value.trim() + '” bu sayfadaki yapımlarla eşleşmiyor. Enter’a basarak tüm süzgeçlerle yeniden ara.'
          : 'Bu görünümde başka yapım kalmadı.';
      }
    }
  }

  if (search && grid) {
    search.addEventListener('input', refresh);
    search.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && search.value) { e.preventDefault(); search.value = ''; refresh(); }
    });
    if (search.value) { refresh(); }
  }

  /* ───── Bir kartın durumu değişince: sekme sayılarını güncelle, görünümden çıkanı gizle ───── */
  document.addEventListener('seans:state', function (e) {
    var d = e.detail;
    if (d.before.status !== d.after.status) {
      S.$$('input[name="status"]', form).forEach(function (radio) {
        var counter = radio.parentNode.querySelector('.seg__count');
        if (!counter || !radio.value) { return; }
        var n = parseInt(counter.textContent, 10) || 0;
        if (radio.value === d.before.status) { n -= 1; }
        if (radio.value === d.after.status) { n += 1; }
        counter.textContent = String(Math.max(0, n));
      });
    }
    refresh();
  });
})();
