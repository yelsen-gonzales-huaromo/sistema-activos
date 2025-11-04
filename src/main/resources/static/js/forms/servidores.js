// ServidorForm: gestiona selección de Servidores en modales Crear/Editar de Aplicativos
(function () {
  function qs(root, sel) { return (root || document).querySelector(sel); }
  function qsa(root, sel) { return Array.from((root || document).querySelectorAll(sel)); }

  function ensureChoices(selectEl) {
    if (!selectEl) return null;
    try {
      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(selectEl.closest('body') || document);
      }
    } catch (e) { /* noop */ }
    return selectEl;
  }

  function setSelected(selectEl, ids) {
    if (!selectEl || !Array.isArray(ids)) return;
    const idSet = new Set(ids.map(String));
    qsa(selectEl, 'option').forEach(opt => { opt.selected = idSet.has(String(opt.value)); });
    selectEl.dispatchEvent(new Event('change', { bubbles: true }));
  }

  const ServidorSelectForm = {
    init({ container, selectSelector = '#servidorIds', preselectedIds }) {
      const root = container || document;
      const selectEl = qs(root, selectSelector);
      if (!selectEl) return;
      ensureChoices(selectEl);
      if (Array.isArray(preselectedIds)) setSelected(selectEl, preselectedIds);

      const optionsUrl = selectEl.getAttribute('data-options-url');
      if (optionsUrl) {
        fetch(optionsUrl, { headers: { 'Accept': 'application/json' } })
          .then(r => r.ok ? r.json() : [])
          .then(items => {
            // items: [{idServidor, nombreServidor}]
            if (!Array.isArray(items)) return;
            const currentVals = new Set(qsa(selectEl, 'option').map(o => String(o.value)));
            items.forEach(it => {
              const id = String(it.idServidor ?? it.id ?? '');
              const name = String(it.nombreServidor ?? it.nombre ?? '');
              if (!id || currentVals.has(id)) return;
              const opt = document.createElement('option');
              opt.value = id; opt.textContent = name;
              selectEl.appendChild(opt);
            });
            selectEl.dispatchEvent(new Event('change', { bubbles: true }));
          })
          .catch(() => { /* noop */ });
      }
    }
  };

  window.ServidorSelectForm = ServidorSelectForm;
})();