/* Seans — kabuk davranışları: mobil menü, tema anahtarı, arama paleti (N13) ve "Bu akşam ne izlesem?".
 * Klavye modeli (palet): Ctrl/⌘+K ya da "/" açar · ↑ ↓ gezer · Enter seçer · Esc önce metni siler, sonra kapatır. */
(function () {
  'use strict';

  var S = window.Seans;
  if (!S) { return; }

  /* ───── Mobil menü sayfası ───── */
  var menuButton = S.$('.nav__menu');
  var sheet = S.$('#nav-sheet');
  if (menuButton && sheet) {
    menuButton.addEventListener('click', function () {
      var open = menuButton.getAttribute('aria-expanded') !== 'true';
      menuButton.setAttribute('aria-expanded', String(open));
      menuButton.setAttribute('aria-label', open ? 'Menüyü kapat' : 'Menüyü aç');
      sheet.hidden = !open;
    });
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && !sheet.hidden) {
        menuButton.click();
        menuButton.focus();
      }
    });
  }

  /* ───── Tema ───── */
  function applyTheme(theme) {
    var root = document.documentElement;
    if (theme === 'light') { root.setAttribute('data-theme', 'light'); } else { root.removeAttribute('data-theme'); }
    var meta = S.$('meta[name="theme-color"]');
    if (meta) { meta.setAttribute('content', theme === 'light' ? '#f5f1e9' : '#0f0a06'); }
    try { localStorage.setItem('seans-theme', theme); } catch (e) { /* yok say */ }
  }

  S.$$('[data-theme-toggle]').forEach(function (button) {
    button.addEventListener('click', function () {
      applyTheme(document.documentElement.getAttribute('data-theme') === 'light' ? 'dark' : 'light');
    });
  });
  if (document.documentElement.getAttribute('data-theme') === 'light') {
    var themeMeta = S.$('meta[name="theme-color"]');
    if (themeMeta) { themeMeta.setAttribute('content', '#f5f1e9'); }
  }

  /* ───── Klavye kısayol ipucu: Mac'te ⌘, diğerlerinde Ctrl ───── */
  var isMac = /Mac|iPhone|iPad/.test(navigator.platform || '') || /Mac OS/.test(navigator.userAgent || '');
  S.$$('[data-mod-key]').forEach(function (kbd) { kbd.textContent = isMac ? '⌘' : 'Ctrl'; });

  /* ───── Küçük yardımcılar ───── */
  function el(tag, className, text) {
    var node = document.createElement(tag);
    if (className) { node.className = className; }
    if (text !== undefined) { node.textContent = text; }
    return node;
  }

  function svgIcon(id, extraClass) {
    var wrapper = document.createElement('span');
    wrapper.innerHTML = '<svg class="icon ' + (extraClass || '') + '" aria-hidden="true"><use href="' + id + '"/></svg>';
    return wrapper.firstChild;
  }

  /* Aranan metni başlıkta vurgular: Türkçe harf varyantlarını (ç/c, ğ/g, ı/i/İ, ö/o, ş/s, ü/u) eşleştirir. */
  var CLASSES = { c: 'cç', g: 'gğ', i: 'iıİ', o: 'oö', s: 'sş', u: 'uü' };
  function highlight(container, text, query) {
    var q = String(query || '').trim();
    if (!q) { container.textContent = text; return; }
    var pattern = q.split('').map(function (ch) {
      var lower = ch.toLowerCase();
      if (/\s/.test(ch)) { return '\\s+'; }
      var set = CLASSES[S.fold(ch)] || lower;
      var variants = (set + set.toUpperCase() + ch).replace(/[\\\]\[^-]/g, '\\$&');
      return '[' + variants + ']';
    }).join('');
    var regex;
    try { regex = new RegExp(pattern); } catch (e) { container.textContent = text; return; }
    var match = regex.exec(text);
    if (!match) { container.textContent = text; return; }
    container.textContent = '';
    container.appendChild(document.createTextNode(text.slice(0, match.index)));
    container.appendChild(el('mark', '', match[0]));
    container.appendChild(document.createTextNode(text.slice(match.index + match[0].length)));
  }

  /* ───── "Bu akşam ne izlesem?" ───── */
  var pick = S.$('#pick');
  var pickState = { lastId: null, current: null };

  function renderPick(hit) {
    var box = S.$('#pick-result');
    var open = S.$('#pick-open');
    box.textContent = '';
    if (!hit) {
      pickState.current = null;
      var empty = el('div', 'empty');
      empty.appendChild(svgIcon('#i-film'));
      empty.appendChild(el('h3', '', 'Bu seçimlere uyan yapım yok.'));
      empty.appendChild(el('p', '', 'İzleme listendeki yapımların süresi ya da biçimi seçtiklerinle eşleşmiyor. Süreyi gevşetmeyi dene.'));
      box.appendChild(empty);
      open.hidden = true;
      return;
    }
    pickState.current = hit;
    var card = el('div', 'pick__card');
    var thumb = el('div', 'poster');
    var frame = el('span', 'poster__frame' + (hit.posterUrl ? '' : ' poster__frame--none'));
    if (hit.posterUrl) {
      var img = el('img', 'poster__img');
      img.alt = '';
      img.width = 210; img.height = 315;
      img.referrerPolicy = 'no-referrer';
      img.src = hit.posterUrl;
      frame.appendChild(img);
    }
    var fallback = el('span', 'poster__fallback');
    fallback.setAttribute('aria-hidden', 'true');
    fallback.appendChild(el('span', 'poster__initial', (hit.title || '?').charAt(0).toLocaleUpperCase('tr-TR')));
    fallback.appendChild(el('span', 'poster__fallback-title', hit.title));
    frame.appendChild(fallback);
    thumb.appendChild(frame);
    card.appendChild(thumb);

    var info = el('div');
    info.appendChild(el('h3', '', hit.title));
    var meta = [hit.typeLabel, hit.year, hit.runtimeMinutes ? hit.runtimeMinutes + ' dk' : null, hit.category]
      .filter(function (v) { return v; }).join(' · ');
    info.appendChild(el('p', 'pick__meta', meta));
    if (hit.description) { info.appendChild(el('p', '', hit.description)); }
    card.appendChild(info);
    box.appendChild(card);

    open.href = hit.url;
    open.hidden = false;
  }

  async function loadPick(excludeCurrent) {
    var type = (S.$('input[name="pick-type"]:checked') || {}).value || '';
    var time = (S.$('input[name="pick-time"]:checked') || {}).value || '';
    var params = new URLSearchParams();
    if (type) { params.set('type', type); }
    if (time) { params.set('maxMinutes', time); }
    if (excludeCurrent && pickState.current) { params.set('exclude', pickState.current.id); }
    try {
      var response = await fetch('/api/random?' + params.toString(), { headers: { Accept: 'application/json' }, credentials: 'same-origin' });
      if (response.status === 204) { renderPick(null); return; }
      if (!response.ok) { throw new Error('Öneri alınamadı. Daha sonra tekrar dene.'); }
      renderPick(await response.json());
    } catch (e) {
      S.errorToast(e);
    }
  }

  function openPick() {
    if (!pick) { return; }
    if (S.palette && S.palette.isOpen()) { S.palette.close(); }
    if (!pick.open) { pick.showModal(); }
    loadPick(false);
  }

  if (pick) {
    S.$$('[data-open-pick]').forEach(function (b) { b.addEventListener('click', openPick); });
    S.$('[data-pick-close]').addEventListener('click', function () { pick.close(); });
    S.$('#pick-again').addEventListener('click', function () { loadPick(true); });
    S.$$('input[name="pick-type"], input[name="pick-time"]').forEach(function (r) {
      r.addEventListener('change', function () { loadPick(false); });
    });
    pick.addEventListener('click', function (e) { if (e.target === pick) { pick.close(); } });
  }
  S.openPick = openPick;

  /* ───── Arama paleti ───── */
  var dialog = S.$('#palette');
  if (!dialog) { return; }
  var input = S.$('#palette-input');
  var list = S.$('#palette-list');
  var emptyNote = S.$('#palette-empty');
  var liveStatus = S.$('#palette-status');

  var ACTIONS = [
    { title: 'Yapım ekle', sub: 'Yeni film ya da dizi', href: '/media/new', icon: '#i-plus', keys: 'ekle yeni yapim film dizi olustur' },
    { title: 'Kütüphane', sub: 'Tüm yapımlar', href: '/media', icon: '#i-film', keys: 'kutuphane liste tum yapimlar' },
    { title: 'Devam ettiklerim', sub: 'İzleniyor', href: '/media?status=IZLENIYOR', icon: '#i-status-doing', keys: 'devam izleniyor' },
    { title: 'İzleme listem', sub: 'İzlenecek', href: '/media?status=IZLENECEK', icon: '#i-status-todo', keys: 'izlenecek liste sirada' },
    { title: 'Favorilerim', sub: 'Favori yapımlar', href: '/media?fav=true', icon: '#i-heart', keys: 'favori favoriler' },
    { title: 'İstatistikler', sub: 'Süre, dağılımlar, en iyiler', href: '/stats', icon: '#i-chart', keys: 'istatistik sure grafik' },
    { title: 'Türler', sub: 'Türleri yönet', href: '/categories', icon: '#i-sliders', keys: 'tur turler kategori' },
    { title: 'Bu akşam ne izlesem?', sub: 'İzleme listesinden rastgele öneri', run: function () { openPick(); }, icon: '#i-shuffle', keys: 'rastgele oneri ne izlesem aksam' }
  ];

  var rows = [];            // { node, hit | action }
  var activeIndex = -1;
  var timer = null;
  var requestId = 0;

  function setActive(index) {
    if (!rows.length) { activeIndex = -1; input.removeAttribute('aria-activedescendant'); return; }
    activeIndex = (index + rows.length) % rows.length;
    rows.forEach(function (row, i) {
      row.node.setAttribute('aria-selected', String(i === activeIndex));
    });
    var node = rows[activeIndex].node;
    input.setAttribute('aria-activedescendant', node.id);
    node.scrollIntoView({ block: 'nearest' });
  }

  function activate(row) {
    if (!row) { return; }
    close();
    if (row.action && row.action.run) { row.action.run(); return; }
    var href = row.hit ? row.hit.url : row.action.href;
    window.location.href = href;
  }

  function addGroup(title) {
    var group = el('li', 'palette__group', title);
    group.setAttribute('role', 'presentation');
    list.appendChild(group);
  }

  function addRow(model, query) {
    var node = el('li', 'palette__item');
    node.id = 'palette-opt-' + rows.length;
    node.setAttribute('role', 'option');
    node.setAttribute('aria-selected', 'false');
    var text = el('span');
    var title = el('span', 'palette__title');
    var sub = el('span', 'palette__sub');
    var trailing = el('span');

    if (model.hit) {
      var hit = model.hit;
      var thumb;
      if (hit.posterUrl) {
        thumb = el('img', 'palette__thumb');
        thumb.alt = ''; thumb.width = 32; thumb.height = 48; thumb.loading = 'lazy';
        thumb.referrerPolicy = 'no-referrer';
        thumb.src = hit.posterUrl;
        thumb.addEventListener('error', function () { thumb.style.visibility = 'hidden'; });
      } else {
        thumb = el('span', 'palette__thumb');
      }
      node.appendChild(thumb);
      highlight(title, hit.title, query);
      sub.textContent = [hit.typeLabel, hit.year, hit.category].filter(function (v) { return v; }).join(' · ');
      var glyphHost = el('span');
      glyphHost.setAttribute('data-status', hit.status);
      glyphHost.appendChild(svgIcon(S.STATUS[hit.status] ? S.STATUS[hit.status].icon : '#i-status-todo', 'status-glyph'));
      glyphHost.title = hit.statusLabel || '';
      trailing = glyphHost;
    } else {
      var icon = el('span', 'palette__thumb palette__thumb--icon');
      icon.appendChild(svgIcon(model.action.icon));
      node.appendChild(icon);
      highlight(title, model.action.title, query);
      sub.textContent = model.action.sub;
    }
    text.appendChild(title);
    text.appendChild(sub);
    // grid düzeni: [küçük görsel][metin][sağ simge]
    node.appendChild(text);
    node.appendChild(trailing);

    node.addEventListener('mousemove', function () {
      var index = rows.indexOf(model);
      if (index !== activeIndex) { setActive(index); }
    });
    node.addEventListener('click', function () { activate(model); });
    model.node = node;
    rows.push(model);
    list.appendChild(node);
  }

  function render(hits, query) {
    list.textContent = '';
    rows = [];
    var folded = S.fold(query);
    var actions = ACTIONS.filter(function (a) { return !folded || S.fold(a.title + ' ' + a.keys).indexOf(folded) !== -1; });

    if (hits.length) {
      addGroup('Yapımlar');
      hits.forEach(function (hit) { addRow({ hit: hit }, query); });
    }
    if (actions.length) {
      addGroup('Komutlar');
      actions.forEach(function (action) { addRow({ action: action }, query); });
    }

    var none = !rows.length;
    emptyNote.hidden = !none;
    if (none) { emptyNote.textContent = '“' + query + '” ile eşleşen yapım ya da komut yok. Başlık, yönetmen veya oyuncu adını dene.'; }
    setActive(rows.length ? 0 : -1);
    liveStatus.textContent = none ? 'Sonuç yok.' : (hits.length ? hits.length + ' yapım bulundu.' : '');
  }

  async function search() {
    var query = input.value.trim();
    var mine = ++requestId;
    if (!query) { render([], ''); return; }
    try {
      var hits = await S.api('GET', '/api/search?limit=8&q=' + encodeURIComponent(query));
      if (mine === requestId) { render(hits, query); }
    } catch (e) {
      if (mine === requestId) { render([], query); }
    }
  }

  function open() {
    if (dialog.open) { return; }
    if (pick && pick.open) { pick.close(); }
    dialog.showModal();
    input.value = '';
    render([], '');
    input.focus();
  }

  function close() {
    if (dialog.open) { dialog.close(); }
  }

  S.palette = { open: open, close: close, isOpen: function () { return dialog.open; } };

  input.addEventListener('input', function () {
    clearTimeout(timer);
    timer = setTimeout(search, 250);                 // yazarken 250 ms bekle (her tuşta istek yok)
  });

  input.addEventListener('keydown', function (e) {
    if (e.key === 'ArrowDown') { e.preventDefault(); setActive(activeIndex + 1); }
    else if (e.key === 'ArrowUp') { e.preventDefault(); setActive(activeIndex - 1); }
    else if (e.key === 'Enter') { e.preventDefault(); activate(rows[activeIndex]); }
    else if (e.key === 'Escape') {
      e.preventDefault();
      if (input.value) { input.value = ''; search(); } else { close(); }
    }
  });

  dialog.addEventListener('click', function (e) { if (e.target === dialog) { close(); } });
  S.$('[data-palette-close]').addEventListener('click', close);

  S.$$('[data-open-palette]').forEach(function (button) { button.addEventListener('click', open); });

  document.addEventListener('keydown', function (e) {
    var t = e.target;
    var typing = t && (/^(INPUT|TEXTAREA|SELECT)$/.test(t.tagName) || t.isContentEditable);
    if ((e.ctrlKey || e.metaKey) && !e.shiftKey && !e.altKey && (e.key === 'k' || e.key === 'K')) {
      e.preventDefault();
      open();
    } else if (e.key === '/' && !typing && !e.ctrlKey && !e.metaKey && !e.altKey) {
      e.preventDefault();
      open();
    }
  });
})();
