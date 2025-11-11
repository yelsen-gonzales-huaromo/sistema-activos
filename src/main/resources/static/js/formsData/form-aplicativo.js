// AplicativoForm: gestiona la lógica de los modales de creación y edición de Aplicativos.
(function () {
  'use strict';
  function qs(root, sel) { return (root || document).querySelector(sel); }
  function qsa(root, sel) { return Array.from((root || document).querySelectorAll(sel)); }

  function validateRequiredFields(container) {
    const required = qsa(container, 'input[required], select[required], textarea[required]');
    let allValid = true;

    required.forEach((el) => {
      const isSelect = el.tagName === 'SELECT';
      const isMultiple = isSelect && el.multiple;

      let isValid;
      if (isMultiple) {
        // Select múltiple: requiere al menos una selección con valor no vacío
        isValid = Array.from(el.options).some((opt) => opt.selected && (opt.value || '').trim() !== '');
      } else {
        const value = (el.value || '').trim();
        isValid = value !== '';
      }

      allValid = allValid && isValid;

      // Aplica clases en el control base
      el.classList.toggle('is-invalid', !isValid);
      el.classList.toggle('is-valid', isValid);
      el.setAttribute('aria-invalid', String(!isValid));

      // Si está mejorado por Choices, propagar clases al contenedor visible
      const choicesContainer = el.closest('.choices');
      if (choicesContainer) {
        choicesContainer.classList.toggle('is-invalid', !isValid);
        choicesContainer.classList.toggle('is-valid', isValid);
        choicesContainer.setAttribute('aria-invalid', String(!isValid));
      }
    });

    return allValid;
  }

  function createCardFromTemplate(tpl) {
    if (!tpl || !tpl.content) return null;
    const clone = tpl.content.cloneNode(true);
    const el = clone.querySelector('.api-card');
    return el || clone.firstElementChild || clone;
  }


  function initWizard(container, stepSelectors, opts = {}) {
    const steps = stepSelectors.map((s) => qs(container, s)).filter(Boolean);
    const headers = qsa(container, '.wizard-steps .wizard-step');
    const progressEl = qs(container, '.wizard-progress');
    const onChange = typeof opts.onChange === 'function' ? opts.onChange : null;
    let current = 0;

    function updateHeaderUI(index) {
      headers.forEach((h, i) => {
        h.classList.toggle('is-active', i === index);
        h.classList.toggle('is-done', i < index);
      });
      if (progressEl) {
        const total = steps.length;
        const pct = total > 1 ? Math.round((index / (total - 1)) * 100) : 100;
        progressEl.style.setProperty('--wp-progress', pct + '%');
      }
    }

    function show(index) {
      steps.forEach((step, i) => { step.style.display = i === index ? '' : 'none'; });
      current = index;
      updateHeaderUI(index);
      if (onChange) onChange(current, steps.length);
    }

    show(0);

    return {
      next() { if (current < steps.length - 1) show(current + 1); },
      prev() { if (current > 0) show(current - 1); },
      reset() { show(0); },
      currentIndex() { return current; },
      count() { return steps.length; },
    };
  }

  const ApisIntegracionForm = {
    init({ container, addBtnSelector = '#btnAddApi', listSelector = '#apisList', templateSelector = '#apiCardTpl' }) {
      const root = container || document;
      const addBtn = qs(root, addBtnSelector);
      const listEl = qs(root, listSelector);
      const tpl = qs(root, templateSelector);
      if (!listEl || !tpl) return;

      if (listEl.dataset.apisInitDone === '1') return;
      listEl.dataset.apisInitDone = '1';

      const initChoicesInCard = (card) => {
        try {
          if (typeof window.reinitializeChoices === 'function') {
            window.reinitializeChoices(card);
          }
        } catch (_) { /* noop */ }
      };

      qsa(listEl, '.api-card').forEach((card) => {
        initChoicesInCard(card);
        const removeBtn = card.querySelector('.btn-remove-api');
        if (removeBtn && removeBtn.dataset.bound !== '1') {
          removeBtn.dataset.bound = '1';
          removeBtn.addEventListener('click', () => card.remove());
        }
      });

      const addCard = () => {
        const card = createCardFromTemplate(tpl);
        if (!card) return;
        listEl.appendChild(card);
        initChoicesInCard(card);
        const removeBtn = card.querySelector('.btn-remove-api');
        if (removeBtn) {
          removeBtn.addEventListener('click', () => card.remove());
        }
      };

      if (addBtn) addBtn.addEventListener('click', (e) => { e.preventDefault(); addCard(); });

      this._listEl = listEl;
    },

    getData(container) {
      const root = container || document;
      const listEl = this._listEl || qs(root, '#apisList, #apisListEdit');
      const cards = qsa(listEl, '.api-card');
      return cards.map((card) => {
        const idApi = (qs(card, 'select[name="idApi"]')?.value || '').trim();
        const uso = (qs(card, 'select[name="uso"]')?.value || '').trim();
        const versionIntegracion = (qs(card, 'input[name="versionIntegracion"]')?.value || '').trim();
        return { idApi: idApi ? parseInt(idApi, 10) : null, uso: uso || null, versionIntegracion: versionIntegracion || null };
      }).filter(it => it.idApi);
    }
  };

  const AplicativoForm = {
    initCrear(modalEl) {
      const container = modalEl;
      if (container.dataset.initCrearAplicativoDone === '1') return;
      container.dataset.initCrearAplicativoDone = '1';

      const btnPrev = qs(container, '#btnWizardPrevAplicativo');
      const btnNext = qs(container, '#btnWizardNextAplicativo');
      const form = qs(container, '#formCrearAplicativo');
      const wizard = initWizard(container, ['#step-aplicativo-datos', '#step-aplicativo-apis', '#step-aplicativo-servidores'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
          }
          // Reaplicar Choices cuando un paso se vuelve visible (mejora render en modales)
          try {
            if (typeof window.reinitializeChoices === 'function') {
              const stepEl = ['#step-aplicativo-datos', '#step-aplicativo-apis', '#step-aplicativo-servidores'][current];
              const visibleStep = qs(container, stepEl);
              if (visibleStep) window.reinitializeChoices(visibleStep);
            }
          } catch (_) { /* noop */ }
        }
      });

      // Reinitialize Choices para selects (inicial)
      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container);
      }

      // Conectar validación visual en tiempo real
      try { if (typeof window.setupRealTimeValidation === 'function') window.setupRealTimeValidation('formCrearAplicativo'); } catch (_) { /* noop */ }

      // Inicializar DropzoneHelper para subida de imagen en Paso 1
      try {
        window.DropzoneHelper?.initUploadInputs(container);
      } catch (_) { /* noop */ }

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

      // Inicializar tarjetas de APIs
      ApisIntegracionForm.init({ container, addBtnSelector: '#btnAddApi', listSelector: '#apisList', templateSelector: '#apiCardTpl' });

      function submitForm() {
        if (!form) return;
        if (btnNext) btnNext.disabled = true;

        // Serializar integraciones de APIs de las tarjetas dinámicas en input oculto
        try {
          const apisData = ApisIntegracionForm.getData(container) || [];
          let hiddenInput = form.querySelector('input[name="apisIntegracion"]');
          if (!hiddenInput) {
            hiddenInput = document.createElement('input');
            hiddenInput.type = 'hidden';
            hiddenInput.name = 'apisIntegracion';
            form.appendChild(hiddenInput);
          }
          hiddenInput.value = apisData && apisData.length > 0 ? JSON.stringify(apisData) : '';
        } catch (_) { /* noop */ }

        // Envío normal del formulario para que el navegador siga el redirect y conserve los flash
        try {
          form.submit();
        } catch (err) {
          if (btnNext) btnNext.disabled = false;
        }
      }

      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const currentStepIndex = wizard.currentIndex();
        const currentStepSelector = ['#step-aplicativo-datos', '#step-aplicativo-apis', '#step-aplicativo-servidores'][currentStepIndex];
        const currentStepEl = qs(container, currentStepSelector);

        if (currentStepEl && !validateRequiredFields(currentStepEl)) {
          form.classList.add('was-validated');
          currentStepEl.querySelector(':invalid')?.focus();
          return;
        }

        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) {
          wizard.next();
          return;
        }
        // Guardar al finalizar
        submitForm();
      });
    }
    ,
    initEditar(modalEl) {
      const container = modalEl;
      if (container.dataset.initEditarAplicativoDone === '1') return;
      container.dataset.initEditarAplicativoDone = '1';

      const btnPrev = qs(container, '#btnWizardPrevAplicativoEdit');
      const btnNext = qs(container, '#btnWizardNextAplicativoEdit');
      const form = qs(container, '#formEditarAplicativo');
      const wizard = initWizard(container, ['#step-aplicativo-datos-edit', '#step-aplicativo-apis-edit', '#step-aplicativo-servidores-edit'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar Cambios' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar Cambios' : 'Siguiente');
          }
          // Reaplicar Choices al paso visible
          try {
            if (typeof window.reinitializeChoices === 'function') {
              const stepEl = ['#step-aplicativo-datos-edit', '#step-aplicativo-apis-edit', '#step-aplicativo-servidores-edit'][current];
              const visibleStep = qs(container, stepEl);
              if (visibleStep) window.reinitializeChoices(visibleStep);
            }
          } catch (_) { /* noop */ }
        }
      });

      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container);
      }

      // Validación visual en edición
      try { if (typeof window.setupRealTimeValidation === 'function') window.setupRealTimeValidation('formEditarAplicativo'); } catch (_) { /* noop */ }

      // Inicializar DropzoneHelper para subida de imagen en Paso 1
      try {
        window.DropzoneHelper?.initUploadInputs(container);
      } catch (_) { /* noop */ }

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

      // Inicializar tarjetas de APIs para edición
      ApisIntegracionForm.init({ container, addBtnSelector: '#btnAddApiEdit', listSelector: '#apisListEdit', templateSelector: '#apiCardTplEdit' });

      function submitForm() {
        if (!form) return;
        if (btnNext) btnNext.disabled = true;

        // Serializar integraciones de APIs desde tarjetas del paso 2 en input oculto
        try {
          const apisData = ApisIntegracionForm.getData(container) || [];
          let hiddenInput = form.querySelector('input[name="apisIntegracion"]');
          if (!hiddenInput) {
            hiddenInput = document.createElement('input');
            hiddenInput.type = 'hidden';
            hiddenInput.name = 'apisIntegracion';
            form.appendChild(hiddenInput);
          }
          hiddenInput.value = apisData ? JSON.stringify(apisData) : '';
        } catch (_) { /* noop */ }
        try {
          form.submit();
        } catch (err) {
          if (btnNext) btnNext.disabled = false;
        }
      }

      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const currentStepIndex = wizard.currentIndex();
        const currentStepSelector = ['#step-aplicativo-datos-edit', '#step-aplicativo-apis-edit', '#step-aplicativo-servidores-edit'][currentStepIndex];
        const currentStepEl = qs(container, currentStepSelector);

        if (currentStepEl && !validateRequiredFields(currentStepEl)) {
          form.classList.add('was-validated');
          currentStepEl.querySelector(':invalid')?.focus();
          return;
        }

        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) {
          wizard.next();
          return;
        }
        submitForm();
      });
    }
  };

  window.AplicativoForm = AplicativoForm;
})();