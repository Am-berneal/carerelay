/* CareRelay - small interactions and motion for every page. Plain JavaScript, no libraries. */
(() => {
  const reduce = matchMedia('(prefers-reduced-motion: reduce)').matches;
  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];

  /* 1. staggered entrance: give each [data-rise] its place in the queue */
  $$('[data-rise]').forEach((el, i) => el.style.setProperty('--i', Math.min(i, 18)));

  /* 2. ripple on every button */
  document.addEventListener('pointerdown', e => {
    const b = e.target.closest('.btn');
    if (!b || reduce) return;
    const r = b.getBoundingClientRect(), d = Math.max(r.width, r.height);
    const s = document.createElement('span');
    s.className = 'ripple';
    s.style.cssText = `width:${d}px;height:${d}px;left:${e.clientX - r.left - d / 2}px;top:${e.clientY - r.top - d / 2}px`;
    b.appendChild(s);
    setTimeout(() => s.remove(), 650);
  });

  /* 3. 3D tilt with a light that follows the pointer */
  $$('.tilt').forEach(card => {
    if (reduce) return;
    if (!$('.spot', card)) { const sp = document.createElement('i'); sp.className = 'spot'; card.appendChild(sp); }
    card.addEventListener('pointermove', e => {
      const r = card.getBoundingClientRect();
      const x = (e.clientX - r.left) / r.width, y = (e.clientY - r.top) / r.height;
      card.style.transform = `perspective(800px) rotateX(${(0.5 - y) * 7}deg) rotateY(${(x - 0.5) * 9}deg) translateY(-4px)`;
      card.style.setProperty('--mx', x * 100 + '%');
      card.style.setProperty('--my', y * 100 + '%');
    });
    card.addEventListener('pointerleave', () => { card.style.transform = ''; });
  });

  /* 4. numbers count up when they come into view */
  const counter = new IntersectionObserver(entries => entries.forEach(en => {
    if (!en.isIntersecting) return;
    const el = en.target, end = parseFloat(el.dataset.count), suffix = el.dataset.suffix || '';
    counter.unobserve(el);
    if (reduce || isNaN(end)) return;
    const t0 = performance.now(), dur = 1100;
    const step = t => {
      const p = Math.min(1, (t - t0) / dur), v = end * (1 - Math.pow(1 - p, 3));
      el.textContent = Math.round(v) + suffix;
      if (p < 1) requestAnimationFrame(step);
    };
    requestAnimationFrame(step);
  }), { threshold: 0.4 });
  $$('[data-count]').forEach(el => counter.observe(el));

  /* 5. live ward clock (server time, kept in step with the browser clock) */
  const clock = $('#clock');
  if (clock) {
    const offset = new Date(clock.dataset.now).getTime() - Date.now();
    const tick = () => {
      const d = new Date(Date.now() + offset);
      clock.textContent = d.toTimeString().slice(0, 8);
    };
    tick(); setInterval(tick, 1000);
  }

  /* 6. flash messages become toasts */
  const toasts = $('.toasts');
  $$('.toast').forEach(t => {
    setTimeout(() => { t.classList.add('out'); setTimeout(() => t.remove(), 420); }, 5200);
    t.addEventListener('click', () => t.remove());
  });

  /* 7. draw lines and gauges */
  $$('.draw').forEach(p => { if (p.getTotalLength) p.style.setProperty('--len', Math.ceil(p.getTotalLength())); });
  $$('[data-dash]').forEach(c => {
    const full = c.dataset.full, dash = c.dataset.dash;
    c.setAttribute('stroke-dasharray', `0 ${full}`);
    requestAnimationFrame(() => requestAnimationFrame(() => c.setAttribute('stroke-dasharray', `${dash} ${full}`)));
  });

  /* 8. ward board: filter chips and instant search */
  const beds = $$('[data-level]');
  const chips = $$('[data-filter]');
  let filter = 'all', query = '';
  const apply = () => beds.forEach(b => {
    const okF = filter === 'all' || b.dataset.level === filter || (filter === 'mine' && b.dataset.mine === 'true');
    const okQ = !query || (b.dataset.search || '').includes(query);
    b.classList.toggle('hide', !(okF && okQ));
  });
  chips.forEach(c => c.addEventListener('click', () => {
    chips.forEach(x => x.classList.remove('on')); c.classList.add('on');
    filter = c.dataset.filter;
    if (document.startViewTransition && !reduce) document.startViewTransition(apply); else apply();
  }));
  const search = $('#search');
  if (search) {
    search.addEventListener('input', () => { query = search.value.trim().toLowerCase(); if (beds.length) apply(); });
    search.closest('form')?.addEventListener('submit', e => { if (beds.length) e.preventDefault(); });
    document.addEventListener('keydown', e => {
      if (e.key === '/' && !/input|textarea|select/i.test(document.activeElement.tagName)) { e.preventDefault(); search.focus(); }
    });
  }

  /* 9. medicine round: "Given" swipes the row away, "Skip" opens the reason box */
  $$('form.give-form').forEach(f => f.addEventListener('submit', e => {
    if (reduce || f.dataset.go) return;
    e.preventDefault();
    f.closest('tr')?.classList.add('swipe');
    f.dataset.go = 1;
    setTimeout(() => f.submit(), 480);
  }));
  const modal = $('#skipModal');
  $$('[data-skip]').forEach(b => b.addEventListener('click', () => {
    $('#skipForm').action = b.dataset.skip;
    $('#skipWhat').textContent = b.dataset.what;
    modal.classList.add('open');
  }));
  $$('[data-close]').forEach(b => b.addEventListener('click', () => b.closest('.modal-back').classList.remove('open')));
  document.addEventListener('keydown', e => { if (e.key === 'Escape') $$('.modal-back.open').forEach(m => m.classList.remove('open')); });

  /* 10. handoff: the baton travels to the next nurse before the form is sent */
  const hoForm = $('#hoForm');
  if (hoForm) {
    hoForm.addEventListener('submit', e => {
      const btn = e.submitter;
      if (!btn || btn.value !== 'submit' || reduce || hoForm.dataset.go) return;
      const sel = $('#toNurse');
      if (!sel || !sel.value) return;
      e.preventDefault();
      hoForm.dataset.go = 1;
      const toName = sel.options[sel.selectedIndex].text;
      const initials = toName.split(' ').map(w => w[0]).join('').slice(0, 2).toUpperCase();
      const stage = document.createElement('div');
      stage.className = 'relay-stage';
      stage.innerHTML = `<div class="relay-track">
          <svg viewBox="0 0 520 170"><path d="M 32 92 C 160 -20, 360 -20, 488 92"/></svg>
          <div class="av from">${hoForm.dataset.me}</div>
          <div class="baton"><img src="/images/logo-mark.png" alt=""></div>
          <div class="av coral to">${initials}</div></div>`;
      document.body.appendChild(stage);
      const hidden = document.createElement('input');
      hidden.type = 'hidden'; hidden.name = 'action'; hidden.value = 'submit';
      hoForm.appendChild(hidden);
      setTimeout(() => hoForm.submit(), 1500);
    });
  }
  const countdown = $('#countdown');
  if (countdown) {
    const end = new Date(countdown.dataset.end).getTime();
    const off = new Date(countdown.dataset.now).getTime() - Date.now();
    const tick = () => {
      const left = Math.max(0, end - (Date.now() + off)), m = Math.floor(left / 60000), s = Math.floor(left / 1000) % 60;
      countdown.textContent = `${Math.floor(m / 60)}h ${String(m % 60).padStart(2, '0')}m ${String(s).padStart(2, '0')}s`;
    };
    tick(); setInterval(tick, 1000);
  }

  /* 11. little hearts burst from the centre after a handoff or acknowledgement */
  const burst = (x, y) => {
    if (reduce) return;
    const marks = ['❤', '✔', '✦'];
    for (let i = 0; i < 18; i++) {
      const s = document.createElement('span');
      s.className = 'burst';
      s.textContent = marks[i % 3];
      s.style.left = x + 'px'; s.style.top = y + 'px';
      s.style.color = ['#0F766E', '#F97316', '#7C3AED', '#16A34A'][i % 4];
      const a = (i / 18) * Math.PI * 2, d = 90 + Math.random() * 90;
      s.style.setProperty('--dx', Math.cos(a) * d + 'px');
      s.style.setProperty('--dy', Math.sin(a) * d + 'px');
      s.style.setProperty('--r', (Math.random() * 360) + 'deg');
      document.body.appendChild(s);
      setTimeout(() => s.remove(), 1000);
    }
  };
  if (document.body.dataset.relay === 'true') burst(innerWidth / 2, innerHeight / 3);

  /* 12. incoming handoff: the card folds and is stamped */
  $$('form.ack-form').forEach(f => f.addEventListener('submit', e => {
    if (reduce || f.dataset.go) return;
    e.preventDefault();
    f.dataset.go = 1;
    const card = f.closest('.in-card');
    card?.classList.add('fold');
    const r = f.getBoundingClientRect();
    burst(r.left + r.width / 2, r.top);
    setTimeout(() => f.submit(), 520);
  }));
  $$('[data-ask]').forEach(b => b.addEventListener('click', () => {
    const box = $('#' + b.dataset.ask);
    box.classList.toggle('hide');
    box.querySelector('textarea')?.focus();
  }));

  /* 13. login page: typed tagline, demo logins, show password */
  const typed = $('.typed');
  if (typed && !reduce) {
    const text = typed.dataset.text; typed.textContent = '';
    let i = 0;
    const type = () => { typed.textContent = text.slice(0, ++i); if (i < text.length) setTimeout(type, 38); };
    setTimeout(type, 500);
  }
  $$('[data-demo]').forEach(b => b.addEventListener('click', () => {
    const [email, role] = b.dataset.demo.split('|');
    $('#email').value = email; $('#password').value = 'care123'; $('#role').value = role;
    $$('.in', b.closest('form')).forEach(i => { i.animate([{ boxShadow: '0 0 0 4px rgba(15,118,110,.25)' }, { boxShadow: '0 0 0 0 rgba(15,118,110,0)' }], 700); });
  }));
  const eye = $('#eye');
  if (eye) eye.addEventListener('click', () => {
    const p = $('#password'); p.type = p.type === 'password' ? 'text' : 'password';
    eye.textContent = p.type === 'password' ? 'visibility' : 'visibility_off';
  });

  /* 14. text boxes grow with their text */
  $$('textarea.in').forEach(t => {
    const fit = () => { t.style.height = 'auto'; t.style.height = (t.scrollHeight + 2) + 'px'; };
    fit(); t.addEventListener('input', fit);
  });

  /* 15. magnetic primary buttons */
  $$('.magnet').forEach(b => {
    if (reduce) return;
    b.addEventListener('pointermove', e => {
      const r = b.getBoundingClientRect();
      b.style.transform = `translate(${(e.clientX - r.left - r.width / 2) * 0.18}px, ${(e.clientY - r.top - r.height / 2) * 0.25}px)`;
    });
    b.addEventListener('pointerleave', () => { b.style.transform = ''; });
  });
})();
