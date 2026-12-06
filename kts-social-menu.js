(() => {
  const menu = document.querySelector('.kts-social-menu');
  if (!menu) return;

  const panel = menu.querySelector('.kts-social-links');
  const theme = document.querySelector('.venture-theme-toggle');
  if (theme) panel.prepend(theme);
  panel.prepend(panel.querySelector('.kts-whatsapp'));

  const launcher = document.createElement('button');
  launcher.type = 'button';
  launcher.className = 'kts-social-launcher';
  launcher.setAttribute('aria-controls', panel.id);
  launcher.innerHTML = '<svg viewBox="0 0 24 24" width="24" height="24" aria-hidden="true"><path d="M12 5v14M5 12h14" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg>';
  menu.prepend(launcher);

  const actions = Array.from(panel.children);
  actions.forEach((action, index) => action.style.setProperty('--slot', index + 1));

  function setOpen(open) {
    launcher.setAttribute('aria-expanded', String(open));
    const label = open ? 'Close social and theme menu' : 'Open social and theme menu';
    launcher.setAttribute('aria-label', label);
    launcher.title = label;
    panel.inert = !open;
    panel.setAttribute('aria-hidden', String(!open));
    actions.forEach(action => { action.tabIndex = open ? 0 : -1; });
    menu.classList.toggle('is-open', open);
  }

  setOpen(false);
  menu.classList.add('is-ready');
  launcher.addEventListener('click', () => setOpen(!menu.classList.contains('is-open')));
  panel.addEventListener('click', event => {
    if (event.target.closest('a[href="#"]')) event.preventDefault();
  });
  document.addEventListener('click', event => {
    if (!menu.contains(event.target) && menu.classList.contains('is-open')) setOpen(false);
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && menu.classList.contains('is-open')) {
      setOpen(false);
      launcher.focus();
    }
  });
})();
