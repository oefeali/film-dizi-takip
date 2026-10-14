/* Seans — ekle/düzenle formu: dizi alanlarını türe göre aç/kapat, canlı kart önizlemesi, "dokunuldu" doğrulaması (blur).
 * JavaScript yoksa tüm alanlar görünür kalır ve form normal POST ile gönderilir (sunucu doğrular). */
(function () {
  'use strict';

  var S = window.Seans;
  var form = S && S.$('#media-form');
  if (!form) { return; }

  var typeRadios = S.$$('input[name="type"]', form);
  var statusRadios = S.$$('input[name="watchStatus"]', form);
  var seriesFields = S.$$('[data-series-only]', form);

  function value(name) {
    var control = form.elements[name];
    return control ? control.value : '';
  }

  function checked(radios) {
    var found = radios.filter(function (r) { return r.checked; })[0];
    return found ? found.value : '';
  }

  /* ───── Film / dizi: dizi alanları ve etiketler ───── */
  function applyType() {
    var series = checked(typeRadios) === 'DIZI';
    seriesFields.forEach(function (field) { field.hidden = !series; });
    S.$('#director-label').textContent = series ? 'Yaratıcı' : 'Yönetmen';
    S.$('#runtime-label').textContent = series ? 'Bölüm süresi' : 'Süre';
    S.$('#runtime-help').textContent = series ? 'Bir bölümün ortalama süresi.' : 'Filmin toplam süresi.';
  }

  /* ───── Canlı önizleme ───── */
  var card = S.$('#preview-card');
  var frame = S.$('#preview-frame');
  var img = S.$('#preview-img');

  var platformLabels = {};
  S.$$('#platform option', form).forEach(function (o) { platformLabels[o.value] = o.textContent; });

  function updatePreview() {
    if (!card) { return; }
    var title = value('title').trim();
    var year = value('releaseYear').trim();
    var status = checked(statusRadios) || 'IZLENECEK';
    var info = S.STATUS[status] || S.STATUS.IZLENECEK;

    S.$('#preview-title').textContent = title || 'Yeni yapım';
    S.$('#preview-fallback').textContent = title || 'Başlık';
    S.$('#preview-initial').textContent = (title || '?').charAt(0).toLocaleUpperCase('tr-TR');
    S.$('#preview-meta').textContent = [platformLabels[value('platform')] || '', year].filter(Boolean).join(' · ');
    S.$('#preview-status').textContent = info.label;
    S.$('#preview-glyph').setAttribute('href', info.icon);
    card.setAttribute('data-status', status);

    var url = value('posterUrl').trim();
    if (/^https:\/\/\S+$/.test(url)) {
      if (img.getAttribute('src') !== url) {
        frame.classList.remove('is-missing');
        img.hidden = false;
        img.src = url;
      }
      frame.classList.remove('poster__frame--none');
    } else {
      img.hidden = true;
      img.removeAttribute('src');
      frame.classList.remove('is-missing');
      frame.classList.add('poster__frame--none');
    }
  }

  /* ───── Doğrulama: alan bir kez bırakıldıktan sonra (blur) denetlenir, sonra her girişte yeniden ───── */
  function help(field) { return field.parentNode.querySelector('.field__help, .field__error'); }

  function validate(field) {
    var empty = !field.value.trim();
    var slot = help(field);
    if (!slot) { return; }
    if (empty) {
      if (!slot.dataset.original) { slot.dataset.original = slot.textContent; }
      field.setAttribute('aria-invalid', 'true');
      slot.className = 'field__error';
      slot.textContent = field.tagName === 'SELECT' ? 'Listeden bir seçim yap.' : 'Bu alan boş bırakılamaz.';
    } else {
      field.removeAttribute('aria-invalid');
      if (slot.classList.contains('field__error') && slot.dataset.original !== undefined) {
        slot.className = 'field__help';
        slot.textContent = slot.dataset.original;
      }
    }
  }

  S.$$('[required]', form).forEach(function (field) {
    var touched = false;
    field.addEventListener('blur', function () { touched = true; validate(field); });
    field.addEventListener('input', function () { if (touched) { validate(field); } });
    field.addEventListener('change', function () { if (touched) { validate(field); } });
  });

  /* ───── Olaylar ───── */
  form.addEventListener('input', updatePreview);
  form.addEventListener('change', function (e) {
    if (e.target.name === 'type') { applyType(); }
    updatePreview();
  });

  /* Çifte gönderimi engelle: istek sürerken düğme "meşgul" olur */
  var submitting = false;
  form.addEventListener('submit', function (e) {
    if (submitting) { e.preventDefault(); return; }
    submitting = true;
    var button = S.$('#save-btn');
    if (button) { button.setAttribute('aria-busy', 'true'); }
  });
  window.addEventListener('pageshow', function () {
    submitting = false;
    var button = S.$('#save-btn');
    if (button) { button.removeAttribute('aria-busy'); }
  });

  applyType();
  updatePreview();
})();
