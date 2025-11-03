(function () {
  const RecursosForm = {
    _state: null,
    _initFlags: null,
    _collectItems() {
      const { list } = this._state || {};
      if (!list) return [];
      const cards = list.querySelectorAll('.recurso-card');
      return Array.from(cards).map((card) => {
        const recursoSel = card.querySelector('select[name="recurso"]');
        const unidadSel = card.querySelector('select[name="unidad"]');
        const cantidadInp = card.querySelector('input[name="cantidad"]');
        return {
          idRecurso: recursoSel ? recursoSel.value : null,
          unidadMedida: unidadSel ? unidadSel.value : null,
          cantidad: cantidadInp ? cantidadInp.value : null,
        };
      }).filter((x) => x.idRecurso);
    },

    init(cfg) {
      const {
        container,
        addBtnSelector,
        listSelector,
        templateSelector,
        serializeToInputSelector,
      } = cfg;

      const addBtn = container.querySelector(addBtnSelector);
      const list = container.querySelector(listSelector);
      const tpl = container.querySelector(templateSelector);
      const hidden = container.querySelector(serializeToInputSelector);

      if (!list || !tpl) return;

      // Evitar inicialización múltiple en el mismo contenedor
      if (container.dataset.recursosInit === '1') {
        this._state = { list, tpl, hidden };
        return;
      }
      container.dataset.recursosInit = '1';
      this._state = { list, tpl, hidden };
      this._initFlags = this._initFlags || new WeakMap();

      if (addBtn && !this._initFlags.get(addBtn)) {
        addBtn.addEventListener('click', (e) => {
          e.preventDefault();
          this._addCard();
        }, { passive: false });
        this._initFlags.set(addBtn, true);
      }

      if (!this._initFlags.get(list)) {
        list.addEventListener('click', (e) => {
          const removeBtn = e.target.closest('.btn-remove-recurso');
          if (!removeBtn) return;
          const card = removeBtn.closest('.recurso-card');
          if (!card) return;
          card.remove();
          this._syncHidden();
        });

        list.addEventListener('input', (e) => {
          const el = e.target;
          if (!el) return;
          if (el.matches('select, input')) {
            this._syncHidden();
          }
        });
        this._initFlags.set(list, true);
      }
    },

    _addCard(data) {
      const { list, tpl } = this._state || {};
      if (!list || !tpl) return;
      const node = tpl.content ? tpl.content.cloneNode(true) : null;
      if (!node) return;
      list.appendChild(node);

      // After append, hydrate selects with Choices
      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(list);
      }

      if (data) {
        const lastCard = list.querySelector('.recurso-card:last-of-type') || list.lastElementChild;
        const resourceSel = lastCard ? lastCard.querySelector('select[name="recurso"]') : null;
        const unidadSel = lastCard ? lastCard.querySelector('select[name="unidad"]') : null;
        const cantidadInp = lastCard ? lastCard.querySelector('input[name="cantidad"]') : null;
        const recursoVal = data.idRecurso || data.recursoId || '';
        const unidadVal = data.idUnidad || data.unidadMedida || data.unidad || '';
        if (resourceSel) {
          const v = String(recursoVal || '');
          if (resourceSel.choices && typeof resourceSel.choices.setChoiceByValue === 'function') {
            resourceSel.choices.setChoiceByValue(v);
          } else {
            resourceSel.value = v;
            resourceSel.dispatchEvent(new Event('change', { bubbles: true }));
          }
        }
        // Aceptar idUnidad de DTO Response, además de otros alias
        if (unidadSel) {
          const u = String(unidadVal || '');
          if (unidadSel.choices && typeof unidadSel.choices.setChoiceByValue === 'function') {
            unidadSel.choices.setChoiceByValue(u);
          } else {
            unidadSel.value = u;
            unidadSel.dispatchEvent(new Event('change', { bubbles: true }));
          }
        }
        // Aceptar 'valor' de DTO Response como cantidad
        if (cantidadInp) cantidadInp.value = data.valor || data.cantidad || '';
      }

      this._syncHidden();
    },

    _syncHidden() {
      const { hidden } = this._state || {};
      if (!hidden) return; // Hidden es opcional
      const items = this._collectItems();
      hidden.value = JSON.stringify(items);
    },

    setData(arr) {
      const { list } = this._state || {};
      if (!list) return;
      // Clear current
      list.innerHTML = '';
      (arr || []).forEach((item) => this._addCard(item));
      this._syncHidden();
    },

    getData() {
      const { hidden } = this._state || {};
      if (hidden) {
        try {
          return JSON.parse(hidden.value || '[]');
        } catch (e) {
          // fallback a recolectar directamente del DOM
          return this._collectItems();
        }
      }
      // Sin hidden, devolver directamente del DOM
      return this._collectItems();
    },
  };

  window.RecursosForm = RecursosForm;
})();