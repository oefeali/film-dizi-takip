/* Seans — kabuk davranışları: mobil menü, taşma menüleri, tema anahtarı, arama paleti (N13) ve "Bu akşam ne izlesem?".
 * Palet klavye modeli: Ctrl/⌘+K ya da "/" açar · ↑ ↓ gezer · Enter açar · Esc önce metni siler, sonra kapatır. */
(function () {
  'use strict';

  var S = window.Seans;
  if (!S) { return; }

  var THEME_COLOR = { dark: '#0d0907', light: '#f3f2ef' };

  function el(tag, className, text) {
    var node = document.createElement(tag);
    if (className) { node.className = className; }
    if (text !== undefined && text !== null) { node.textContent = text; }
    return node;
  }

  function svgIcon(id, extraClass) {
    var wrapper = document.createElement('span');
    wrapper.innerHTML = '<svg class="icon ' + (extraClass || '') + '" aria-hidden="true"><use href="' + id + '"/></svg>';
    return wrapper.firstChild;
  }
  S.svgIcon = svgIcon;

  /* ───── Mobil menü sayfası ───── */
  var menuButton = S.$('.nav__menu');
  var sheet = S.$('#nav-sheet');
  function setSheet(open) {
    menuButton.setAttribute('aria-expanded', String(open));
    menuButton.setAttribute('aria-label', open ? 'Menüyü kapat' : 'Menüyü aç');
    sheet.hidden = !open;
  }
  if (menuButton && sheet) {
    menuButton.addEventListener('click', function () { setSheet(sheet.hidden); });
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && !sheet.hidden) { setSheet(false); menuButton.focus(); }
    });
    document.addEventListener('click', function (e) {
      if (!sheet.hidden && !sheet.contains(e.target) && !menuButton.contains(e.target)) { setSheet(false); }
    });
  }

  /* ───── Taşma menüleri (<details class="menu">): dışarı tıklayınca ve Esc ile kapanır ───── */
  document.addEventListener('click', function (e) {
    S.$$('details.menu[open]').forEach(function (menu) {
      if (!menu.contains(e.target)) { menu.open = false; }
    });
  });
  document.addEventListener('keydown', function (e) {
    if (e.key !== 'Escape') { return; }
    S.$$('details.menu[open]').forEach(function (menu) {
      menu.open = false;
      var summary = S.$('summary', menu);
      if (summary && menu.contains(document.activeElement)) { summary.focus(); }
    });
  });

  /* ───── Tema: varsayılan koyu; düğme "Açık tema" anahtarıdır (aria-pressed) ───── */
  function paintTheme() {
    var light = document.documentElement.getAttribute('data-theme') === 'light';
    S.$$('[data-theme-toggle]').forEach(function (button) { button.setAttribute('aria-pressed', String(light)); });
    S.$$('[data-theme-label]').forEach(function (label) { label.textContent = 'Açık tema'; });
    var meta = S.$('meta[name="theme-color"]');
    if (meta) { meta.setAttribute('content', light ? THEME_COLOR.light : THEME_COLOR.dark); }
  }

  S.$$('[data-theme-toggle]').forEach(function (button) {
    button.addEventListener('click', function () {
      var root = document.documentElement;
      var light = root.getAttribute('data-theme') !== 'light';
      if (light) { root.setAttribute('data-theme', 'light'); } else { root.removeAttribute('data-theme'); }
      try { localStorage.setItem('seans-theme', light ? 'light' : 'dark'); } catch (e) { /* yok say */ }
      paintTheme();
    });
  });
  paintTheme();

  /* ───── Klavye kısayol ipucu: Mac'te ⌘, diğerlerinde Ctrl ───── */
  var isMac = /Mac|iPhone|iPad/.test((navigator.userAgentData && navigator.userAgentData.platform) || navigator.platform || '');
  S.$$('[data-mod-key]').forEach(function (kbd) { kbd.textContent = isMac ? '⌘' : 'Ctrl'; });

  /* Aranan metni başlıkta vurgular: Türkçe harf varyantlarını (ç/c, ğ/g, ı/i/İ, ö/o, ş/s, ü/u) eşleştirir. */
  var CLASSES = { c: 'cç', g: 'gğ', i: 'iıİI', o: 'oö', s: 'sş', u: 'uü' };
  function highlight(container, text, query) {
    var q = String(query || '').trim();
    container.textContent = text;
    if (!q) { return; }
    var pattern = q.split('').map(function (ch) {
      if (/\s/.test(ch)) { return '\\s+'; }
      var set = CLASSES[S.fold(ch)] || ch.toLowerCase();
      var variants = (set + set.toUpperCase() + ch).replace(/[\\\]\[^-]/g, '\\$&');
      return '[' + variants + ']';
    }).join('');
    var match;
    try { match = new RegExp(pattern).exec(text); } catch (e) { return; }
    if (!match) { return; }
    container.textContent = '';
    container.appendChild(document.createTextNode(text.slice(0, match.index)));
    container.appendChild(el('mark', '', match[0]));
    container.appendChild(document.createTextNode(text.slice(match.index + match[0].length)));
  }

  function frame(hit, className) {
    var box = el('span', 'frame ' + (className || '') + (hit.posterUrl ? '' : ' frame--none'));
    if (hit.posterUrl) {
      var img = el('img', 'frame__img');
      img.alt = '';
      img.width = 210; img.height = 315;
      img.decoding = 'async';
      img.referrerPolicy = 'no-referrer';
      img.src = hit.posterUrl;
      box.appendChild(img);
    }
    var fallback = el('span', 'frame__fallback');
    fallback.setAttribute('aria-hidden', 'true');
    fallback.appendChild(el('span', 'frame__initial', Array.from(hit.title || '?')[0].toLocaleUpperCase('tr-TR')));
    fallback.appendChild(el('span', 'frame__title', hit.title));
    box.appendChild(fallback);
    return box;
  }
  S.frame = frame;

  function runtime(minutes) {
    if (!minutes) { return null; }
    var h = Math.floor(minutes / 60);
    var m = minutes % 60;
    if (!h) { return m + ' dk'; }
    return m ? h + ' sa ' + m + ' dk' : h + ' sa';
  }

  /* ───── "Bu akşam ne izlesem?" ───── */
  var pick = S.$('#pick');
  var pickState = { current: null, request: 0 };

  function renderPick(hit) {
    var box = S.$('#pick-result');
    var open = S.$('#pick-open');
    box.textContent = '';
    pickState.current = hit;
    if (!hit) {
      var empty = el('div', 'empty');
      empty.appendChild(svgIcon('#i-film'));
      empty.appendChild(el('h3', '', 'Bu seçimlere uyan yapım yok.'));
      empty.appendChild(el('p', '', 'İzleme listendeki yapımların biçimi ya da süresi seçtiklerinle eşleşmiyor. Süre sınırını kaldırmayı dene.'));
      box.appendChild(empty);
      open.hidden = true;
      return;
    }
    var card = el('div', 'pick__card');
    card.appendChild(frame(hit));
    var info = el('div');
    info.appendChild(el('h3', '', hit.title));
    var meta = [hit.typeLabel, hit.year, runtime(hit.runtimeMinutes), hit.category, hit.platformLabel]
      .filter(function (v) { return v; }).join(' · ');
    info.appendChild(el('p', 'pick__meta', meta));
    if (hit.description) { info.appendChild(el('p', 'pick__desc', hit.description)); }
    card.appendChild(info);
    box.appendChild(card);
    open.href = hit.url;
    open.hidden = false;
  }

  async function loadPick(excludeCurrent) {
    var box = S.$('#pick-result');
    var error = S.$('#pick-error');
    var params = new URLSearchParams();
    var type = (S.$('input[name="pick-type"]:checked') || {}).value;
    var time = (S.$('input[name="pick-time"]:checked') || {}).value;
    if (type) { params.set('type', type); }
    if (time) { params.set('maxMinutes', time); }
    if (excludeCurrent && pickState.current) { params.set('exclude', pickState.current.id); }
    var mine = ++pickState.request;
    box.setAttribute('aria-busy', 'true');
    error.hidden = true;
    try {
      var hit = await S.api('GET', '/api/random?' + params.toString());
      if (mine === pickState.request) { renderPick(hit); }
    } catch (e) {
      if (mine === pickState.request) {
        error.textContent = e.message;                // diyalog açıkken sayfa etkileşimsiz: hata satır içinde
        error.hidden = false;
      }
    } finally {
      if (mine === pickState.request) { box.setAttribute('aria-busy', 'false'); }
    }
  }

  function openPick() {
    if (!pick) { return; }
    if (S.palette && S.palette.isOpen()) { S.palette.close(); }
    if (!pick.open) { pick.showModal(); }
    loadPick(false);
  }
  S.openPick = openPick;

  if (pick) {
    S.$$('[data-open-pick]').forEach(function (b) { b.addEventListener('click', openPick); });
    S.$('[data-pick-close]').addEventListener('click', function () { pick.close(); });
    S.$('#pick-again').addEventListener('click', function () { loadPick(true); });
    S.$$('input[name="pick-type"], input[name="pick-time"]').forEach(function (r) {
      r.addEventListener('change', function () { loadPick(false); });
    });
    pick.addEventListener('click', function (e) { if (e.target === pick) { pick.close(); } });
  }

  /* ───── Arama paleti ───── */
  var dialog = S.$('#palette');
  if (!dialog) { return; }
  var input = S.$('#palette-input');
  var list = S.$('#palette-list');
  var emptyNote = S.$('#palette-empty');
  var liveStatus = S.$('#palette-status');

  var ACTIONS = [
    { title: 'Yapım ekle', sub: 'Katalogdan ya da elle', href: '/media/new', icon: '#i-plus', keys: 'ekle yeni yapim film dizi olustur' },
    { title: 'Kütüphane', sub: 'Tüm yapımlar', href: '/media', icon: '#i-film', keys: 'kutuphane liste tum yapimlar' },
    { title: 'Devam ettiklerin', sub: 'İzleniyor', href: '/media?status=IZLENIYOR', icon: '#i-status-doing', keys: 'devam izleniyor' },
    { title: 'İzleme listen', sub: 'İzlenecek', href: '/media?status=IZLENECEK', icon: '#i-status-todo', keys: 'izlenecek liste sirada' },
    { title: 'Favoriler', sub: 'Favori yapımlar', href: '/media?fav=true', icon: '#i-heart', keys: 'favori favoriler' },
    { title: 'İstatistikler', sub: 'Süre, aylar, puanlar', href: '/stats', icon: '#i-chart', keys: 'istatistik sure grafik' },
    { title: 'Türler', sub: 'Türleri yönet', href: '/categories', icon: '#i-tag', keys: 'tur turler kategori' },
    { title: 'Bu akşam ne izlesem?', sub: 'İzleme listenden rastgele öneri', run: openPick, icon: '#i-shuffle', keys: 'rastgele oneri ne izlesem aksam' }
  ];

  var rows = [];
  var activeIndex = -1;
  var timer = null;
  var requestId = 0;

  function setActive(index) {
    if (!rows.length) { activeIndex = -1; input.removeAttribute('aria-activedescendant'); return; }
    activeIndex = (index + rows.length) % rows.length;
    rows.forEach(function (row, i) { row.node.setAttribute('aria-selected', String(i === activeIndex)); });
    var node = rows[activeIndex].node;
    input.setAttribute('aria-activedescendant', node.id);
    node.scrollIntoView({ block: 'nearest' });
  }

  function activate(row) {
    if (!row) { return; }
    close();
    if (row.action && row.action.run) { row.action.run(); return; }
    window.location.href = row.hit ? row.hit.url : row.action.href;
  }

  function addGroup(title) {
    var group = el('div', 'palette__group');
    group.setAttribute('role', 'group');
    group.setAttribute('aria-label', title);
    var heading = el('div', 'palette__group-title', title);
    heading.setAttribute('aria-hidden', 'true');
    group.appendChild(heading);
    list.appendChild(group);
    return group;
  }

  function addRow(group, model, query) {
    var node = el('div', 'palette__item');
    node.id = 'palette-opt-' + rows.length;
    node.setAttribute('role', 'option');
    node.setAttribute('aria-selected', 'false');
    var text = el('span', 'palette__text');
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
      } else {
        thumb = el('span', 'palette__thumb');
      }
      node.appendChild(thumb);
      highlight(title, hit.title, query);
      sub.textContent = [hit.typeLabel, hit.year, hit.category].filter(function (v) { return v; }).join(' · ');
      trailing.setAttribute('data-status', hit.status);
      trailing.title = hit.statusLabel || '';
      trailing.appendChild(svgIcon(S.STATUS[hit.status] ? S.STATUS[hit.status].icon : '#i-status-todo', 'status-glyph'));
      var srStatus = el('span', 'visually-hidden', ', ' + (hit.statusLabel || ''));
      sub.appendChild(srStatus);
    } else {
      var icon = el('span', 'palette__thumb palette__thumb--icon');
      icon.appendChild(svgIcon(model.action.icon));
      node.appendChild(icon);
      highlight(title, model.action.title, query);
      sub.textContent = model.action.sub;
    }
    text.appendChild(title);
    text.appendChild(sub);
    node.appendChild(text);
    node.appendChild(trailing);

    node.addEventListener('mousemove', function () {
      var index = rows.indexOf(model);
      if (index !== activeIndex) { setActive(index); }
    });
    node.addEventListener('click', function () { activate(model); });
    model.node = node;
    rows.push(model);
    group.appendChild(node);
  }

  function render(hits, query) {
    list.textContent = '';
    rows = [];
    var folded = S.fold(query);
    var actions = ACTIONS.filter(function (a) { return !folded || S.fold(a.title + ' ' + a.keys).indexOf(folded) !== -1; });

    if (hits.length) {
      var films = addGroup('Yapımlar');
      hits.forEach(function (hit) { addRow(films, { hit: hit }, query); });
    }
    if (actions.length) {
      var commands = addGroup('Komutlar');
      actions.forEach(function (action) { addRow(commands, { action: action }, query); });
    }

    var none = !rows.length;
    emptyNote.hidden = !none;
    list.hidden = none;
    input.setAttribute('aria-expanded', String(!none));
    if (none) { emptyNote.textContent = '“' + query + '” ile eşleşen yapım ya da komut yok. Başlık, yönetmen veya oyuncu adını dene.'; }
    setActive(rows.length ? 0 : -1);
    liveStatus.textContent = none ? 'Sonuç yok.' : (query ? hits.length + ' yapım, ' + actions.length + ' komut.' : '');
  }

  async function search() {
    var query = input.value.trim();
    var mine = ++requestId;
    if (!query) { render([], ''); return; }
    try {
      var hits = await S.api('GET', '/api/search?limit=8&q=' + encodeURIComponent(query));
      if (mine === requestId) { render(hits || [], query); }
    } catch (e) {
      if (mine === requestId) {
        render([], query);
        liveStatus.textContent = e.message;
      }
    }
  }

  var opener = null;

  function open() {
    if (dialog.open) { return; }
    if (pick && pick.open) { pick.close(); }
    opener = document.activeElement;
    dialog.showModal();
    input.value = '';
    render([], '');
    input.focus();
  }

  function close() {
    if (dialog.open) { dialog.close(); }
  }

  dialog.addEventListener('close', function () {
    if (opener && document.contains(opener) && typeof opener.focus === 'function') { opener.focus(); }
  });

  S.palette = { open: open, close: close, isOpen: function () { return dialog.open; } };

  input.addEventListener('input', function () {
    clearTimeout(timer);
    timer = setTimeout(search, 200);                 // yazarken bekle: her tuşta istek yok
  });

  input.addEventListener('keydown', function (e) {
    if (e.isComposing) { return; }
    if (e.key === 'ArrowDown') { e.preventDefault(); setActive(activeIndex + 1); }
    else if (e.key === 'ArrowUp') { e.preventDefault(); setActive(activeIndex - 1); }
    else if (e.key === 'Home' && rows.length && !input.value) { e.preventDefault(); setActive(0); }
    else if (e.key === 'End' && rows.length && !input.value) { e.preventDefault(); setActive(rows.length - 1); }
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
    if ((e.ctrlKey || e.metaKey) && !e.shiftKey && !e.altKey && (e.key === 'k' || e.key === 'K')) {
      e.preventDefault();
      open();
    } else if (e.key === '/' && !S.isTyping(e.target) && !e.ctrlKey && !e.metaKey && !e.altKey) {
      e.preventDefault();
      open();
    }
  });
})();
