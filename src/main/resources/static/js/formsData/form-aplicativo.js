// AplicativoForm: inicialización de formulario Crear Aplicativo con Wizard (3 pasos)
(function () {
  function qs(root, sel) { return (root || document).querySelector(sel); }
  function qsa(root, sel) { return Array.from((root || document).querySelectorAll(sel)); }

  function validateRequiredFields(container) {
    const required = qsa(container, '[data-required="true"], [required]');
    let ok = true;
    required.forEach((el) => {
      const value = (el.value || '').trim();
      const valid = !!value;
      ok = ok && valid;
      el.classList.toggle('is-invalid', !valid);
    });
    return ok;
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

  const AplicativoForm = {
    initCrear(modalEl) {
      const container = modalEl || document;
      // Idempotente: evita doble binding al reabrir
      if (container.dataset.initCrearAplicativoDone === '1') return;
      container.dataset.initCrearAplicativoDone = '1';

      const btnPrev = qs(container, '#btnWizardPrevAplicativo');
      const btnNext = qs(container, '#btnWizardNextAplicativo');
      const btnFinish = qs(container, '#btnWizardFinishAplicativo');
      const form = qs(container, '#formCrearAplicativo');
      const wizard = initWizard(container, ['#step-aplicativo-datos', '#step-aplicativo-apis', '#step-aplicativo-servidores'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
          }
        }
      });

      // Reinitialize Choices para selects
      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container);
      }

      // Inicializar DropzoneHelper para subida de imagen en Paso 1
      try {
        if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
          window.DropzoneHelper.initUploadInputs(container, { imagen: { acceptedFiles: 'image/*' } });
        }
      } catch (_) { /* noop */ }

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

      // Inicializar tarjetas de APIs y selects de Servidores si los módulos están presentes
      try {
        window.ApisIntegracionForm && window.ApisIntegracionForm.init({ container, addBtnSelector: '#btnAddApi', listSelector: '#apisList', templateSelector: '#apiCardTpl' });
        window.ServidorSelectForm && window.ServidorSelectForm.init({ container, selectSelector: '#servidorIds' });
      } catch (_) { }

      function submitForm() {
        if (!form) return;
        const submitBtn = form.querySelector('[type="submit"], .btn-finish, #btnWizardNextAplicativo');
        if (submitBtn) submitBtn.disabled = true;

        // Serializar integraciones de APIs de las tarjetas dinámicas en input oculto
        try {
          const apisData = (window.ApisIntegracionForm && window.ApisIntegracionForm.getData(container)) || [];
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
          if (submitBtn) submitBtn.disabled = false;
        }
      }

      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) {
          const currentStepSel = ['#step-aplicativo-datos', '#step-aplicativo-apis', '#step-aplicativo-servidores'][wizard.currentIndex()];
          const ok = validateRequiredFields(qs(container, currentStepSel));
          if (!ok) return;
          wizard.next();
          return;
        }
        // Guardar al finalizar
        submitForm();
      });

      if (btnFinish) btnFinish.addEventListener('click', (e) => {
        e.preventDefault();
        submitForm();
      });
    }
    ,
    initEditar(modalEl) {
      const container = modalEl || document;
      const btnPrev = qs(container, '#btnWizardPrevAplicativoEdit');
      const btnNext = qs(container, '#btnWizardNextAplicativoEdit');
      const btnFinish = qs(container, '#btnWizardFinishAplicativoEdit');
      const form = qs(container, '#formEditarAplicativo');
      const wizard = initWizard(container, ['#step-aplicativo-datos-edit', '#step-aplicativo-apis-edit', '#step-aplicativo-servidores-edit'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar Cambios' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar Cambios' : 'Siguiente');
          }
        }
      });

      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container);
      }

      // Inicializar DropzoneHelper para edición
      try {
        if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
          window.DropzoneHelper.initUploadInputs(container, { imagen: { acceptedFiles: 'image/*' } });
        }
      } catch (_) { /* noop */ }

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

      // Inicializar tarjetas de APIs y selects de Servidores para edición
      try {
        window.ApisIntegracionForm && window.ApisIntegracionForm.init({ container, addBtnSelector: '#btnAddApiEdit', listSelector: '#apisListEdit', templateSelector: '#apiCardTplEdit' });
        window.ServidorSelectForm && window.ServidorSelectForm.init({ container, selectSelector: '#servidorIdsEdit' });
      } catch (_) { }

      function submitForm() {
        if (!form) return;
        const submitBtn = form.querySelector('[type="submit"], .btn-finish, #btnWizardNextAplicativoEdit');
        if (submitBtn) submitBtn.disabled = true;

        // Serializar integraciones de APIs desde tarjetas del paso 2 en input oculto
        try {
          const apisData = (window.ApisIntegracionForm && window.ApisIntegracionForm.getData(container)) || [];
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
          if (submitBtn) submitBtn.disabled = false;
        }
      }

      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) {
          const currentStepSel = ['#step-aplicativo-datos-edit', '#step-aplicativo-apis-edit', '#step-aplicativo-servidores-edit'][wizard.currentIndex()];
          const ok = validateRequiredFields(qs(container, currentStepSel));
          if (!ok) return;
          wizard.next();
          return;
        }
        submitForm();
      });

      if (btnFinish) btnFinish.addEventListener('click', (e) => { e.preventDefault(); submitForm(); });
    }
  };

  window.AplicativoForm = AplicativoForm;
})();