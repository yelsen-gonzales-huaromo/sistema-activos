// LicenciaForm: inicialización de formulario Crear Licencia con Wizard (2 pasos)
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
      try {
        const cont = el.closest('.choices') || el.parentElement?.querySelector('.choices');
        if (cont) cont.classList.toggle('is-invalid', !valid);
      } catch (_) {}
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

  const LicenciaForm = {
    initCrear(modalEl) {
      const container = modalEl || document;
      // Idempotente
      if (container.dataset.initCrearLicenciaDone === '1') return;
      container.dataset.initCrearLicenciaDone = '1';

      const btnPrev = qs(container, '#btnWizardPrevLicencia');
      const btnNext = qs(container, '#btnWizardNextLicencia');
      const form = qs(container, '#formCrearLicencia');
      const wizard = initWizard(container, ['#step-licencia-activo', '#step-licencia-datos'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.textContent = isLast ? 'Guardar' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
          }
        }
      });

      // Reinicializar Choices para selects
      try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(container); } catch (_) {}

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

      function submitFormAjax() {
        if (!form) return;
        const submitBtn = btnNext; // último botón
        if (submitBtn) submitBtn.disabled = true;

        // Validar todos los campos requeridos antes de enviar
        const allValid = validateRequiredFields(container);
        if (!allValid) { if (submitBtn) submitBtn.disabled = false; return; }

        const url = form.getAttribute('action');
        const formData = new FormData(form);
        fetch(url, {
          method: 'POST',
          body: formData,
          headers: { 'X-Requested-With': 'XMLHttpRequest' }
        })
          .then(async (res) => {
            if (!res.ok) {
              const html = await res.text();
              throw new Error(html || ('Error ' + res.status));
            }
            const modalInstance = bootstrap.Modal.getOrCreateInstance(qs(document, '#modalCrearLicencia'));
            modalInstance && modalInstance.hide();
            if (window.LicenciasTable?.fetchByUrl) {
              const href = window.location.href;
              window.LicenciasTable.fetchByUrl(href);
            } else {
              window.location.reload();
            }
          })
          .catch((err) => {
            console.error('Error al crear licencia:', err);
            alert('No se pudo crear la licencia. Verifica los datos ingresados.');
          })
          .finally(() => { if (submitBtn) submitBtn.disabled = false; });
      }

      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) { wizard.next(); return; }
        submitFormAjax();
      });
    }
  };

  window.LicenciaForm = LicenciaForm;
})();