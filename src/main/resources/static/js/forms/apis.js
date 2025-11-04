// ApisIntegracionForm: gestiona tarjetas dinámicas de integraciones de API
(function () {
  function qs(root, sel) { return (root || document).querySelector(sel); }
  function qsa(root, sel) { return Array.from((root || document).querySelectorAll(sel)); }

  function initChoices(container) {
    try {
      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container || document);
      }
    } catch (_) { /* noop */ }
  }

  function createCardFromTemplate(tpl) {
    const clone = tpl.content ? tpl.content.cloneNode(true) : null;
    if (!clone) return null;
    const el = clone.querySelector('.api-card');
    return el || clone.firstElementChild || clone;
  }

  const ApisIntegracionForm = {
    init({ container, addBtnSelector = '#btnAddApi', listSelector = '#apisList', templateSelector = '#apiCardTpl' }) {
      const root = container || document;
      const addBtn = qs(root, addBtnSelector);
      const listEl = qs(root, listSelector);
      const tpl = qs(root, templateSelector);
      if (!listEl || !tpl) return;

      // idempotente
      if (listEl.dataset.apisInitDone === '1') return;
      listEl.dataset.apisInitDone = '1';

      // Vincula botón eliminar en tarjetas ya existentes y reinit Choices
      qsa(listEl, '.api-card').forEach((card) => {
        initChoices(card);
        const removeBtn = card.querySelector('.btn-remove-api');
        if (removeBtn && removeBtn.dataset.bound !== '1') {
          removeBtn.dataset.bound = '1';
          removeBtn.addEventListener('click', function () {
            card.remove();
          });
        }
      });

      function addCard() {
        const card = createCardFromTemplate(tpl);
        if (!card) return;
        listEl.appendChild(card);
        initChoices(card);
        // Forzar selects a valor vacío tras inicializar Choices
        const apiSel = card.querySelector('select[name="idApi"]');
        const usoSel = card.querySelector('select[name="uso"]');
        if (apiSel) { apiSel.value = ''; apiSel.dispatchEvent(new Event('change', { bubbles: true })); }
        if (usoSel) { usoSel.value = ''; usoSel.dispatchEvent(new Event('change', { bubbles: true })); }
        const removeBtn = card.querySelector('.btn-remove-api');
        if (removeBtn) {
          removeBtn.addEventListener('click', function () {
            card.remove();
          });
        }
      }

      if (addBtn) addBtn.addEventListener('click', function (e) { e.preventDefault(); addCard(); });

      listEl._addCard = addCard;
      this._listEl = listEl;
    },

    getData(container) {
      const root = container || document;
      const listEl = this._listEl || qs(root, '#apisList');
      const cards = qsa(listEl, '.api-card');
      const data = cards.map((card) => {
        const idApi = (qs(card, 'select[name="idApi"]')?.value || '').trim();
        const uso = (qs(card, 'select[name="uso"]')?.value || '').trim();
        const versionIntegracion = (qs(card, 'input[name="versionIntegracion"]')?.value || '').trim();
        return { idApi: idApi ? parseInt(idApi, 10) : null, uso: uso || null, versionIntegracion: versionIntegracion || null };
      }).filter(it => it.idApi);
      return data;
    }
  };

  window.ApisIntegracionForm = ApisIntegracionForm;
})();