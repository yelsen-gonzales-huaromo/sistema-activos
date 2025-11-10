// LicenciaForm: inicialización de formularios de Licencia con Wizard (Crear/Editar)

function qs(root, sel) {
  return (root || document).querySelector(sel);
}

function qsa(root, sel) {
  return Array.from((root || document).querySelectorAll(sel));
}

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
    } catch (_) { }
  });
  return ok;
}

// Validación de relación entre fechas (expiración > adquisición) cuando expiración se ingresa
function validateDates(formEl) {
  if (!formEl) return true;
  const fechaAdqEl = formEl.querySelector('input[name="fechaAdquisicion"]');
  const fechaExpEl = formEl.querySelector('input[name="fechaExpiracion"]');
  if (!fechaAdqEl || !fechaExpEl) return true;

  // Limpiar estado previo
  fechaExpEl.setCustomValidity('');
  fechaExpEl.classList.remove('is-invalid');

  const adqVal = (fechaAdqEl.value || '').trim();
  const expVal = (fechaExpEl.value || '').trim();
  if (!expVal) return true; // opcional
  if (!adqVal) return true; // si falta adquisición, ya lo bloquea required

  try {
    const adq = new Date(adqVal);
    const exp = new Date(expVal);
    // Comparar como fechas (ignorar horas)
    const adqTime = new Date(adq.getFullYear(), adq.getMonth(), adq.getDate()).getTime();
    const expTime = new Date(exp.getFullYear(), exp.getMonth(), exp.getDate()).getTime();
    if (!(expTime > adqTime)) {
      // Debe ser estrictamente posterior
      fechaExpEl.setCustomValidity('La fecha de expiración debe ser posterior a la de adquisición.');
      fechaExpEl.classList.add('is-invalid');
      // Sin toast aquí para no duplicar; el feedback del campo es suficiente
      return false;
    }
  } catch (_) {
    // Si el parse falla, dejar que HTML5 gestione con su propia validación
  }
  return true;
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
          btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar' : 'Siguiente';
          btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
        }
      }
    });

    // Reinicializar Choices para selects
    try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(container); } catch (_) { }

    if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

    if (btnNext) btnNext.addEventListener('click', (e) => {
      e.preventDefault();
      const currentStepEl = qsa(form, '.wizard-content > section')[wizard.currentIndex()];

      // Validar campos requeridos del paso actual
      const stepIsValid = validateRequiredFields(currentStepEl);
      if (!stepIsValid) {
        currentStepEl.querySelector(':invalid')?.focus();
        return;
      }

      if (wizard.currentIndex() < wizard.count() - 1) {
        wizard.next();
      } else {
        // Último paso: validar todo y enviar
        const allValid = validateRequiredFields(form);
        const datesOk = validateDates(form);

        if (allValid && datesOk) {
          if (btnNext) btnNext.disabled = true;
          try {
            form.submit();
          } catch (err) {
            if (btnNext) btnNext.disabled = false;
          }
        } else if (!allValid) {
          form.querySelector(':invalid')?.focus();
        } else if (!datesOk) {
          form.querySelector('input[name="fechaExpiracion"]')?.focus();
        }
      }
    });
  },
  initEditar(modalEl) {
    const container = modalEl || document;
    // Idempotente
    if (container.dataset.initEditarLicenciaDone === '1') return;
    container.dataset.initEditarLicenciaDone = '1';

    const btnPrev = qs(container, '#btnWizardPrevLicenciaEdit');
    const btnNext = qs(container, '#btnWizardNextLicenciaEdit');
    const form = qs(container, '#formEditarLicencia');
    const wizard = initWizard(container, ['#step-licencia-activo', '#step-licencia-datos'], {
      onChange(current, total) {
        if (btnPrev) btnPrev.disabled = current === 0;
        if (btnNext) {
          const isLast = current >= (total - 1);
          btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar Cambios' : 'Siguiente';
          btnNext.setAttribute('aria-label', isLast ? 'Guardar Cambios' : 'Siguiente');
        }
      }
    });

    // Reinicializar Choices para selects
    try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(container); } catch (_) { }

    if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

    if (btnNext) btnNext.addEventListener('click', (e) => {
      e.preventDefault();
      const currentStepEl = qsa(form, '.wizard-content > section')[wizard.currentIndex()];

      const stepIsValid = validateRequiredFields(currentStepEl);
      if (!stepIsValid) {
        currentStepEl.querySelector(':invalid')?.focus();
        return;
      }

      if (wizard.currentIndex() < wizard.count() - 1) {
        wizard.next();
      } else {
        const allValid = validateRequiredFields(form);
        const datesOk = validateDates(form);

        if (allValid && datesOk) {
          if (btnNext) btnNext.disabled = true;
          try {
            form.submit();
          } catch (err) {
            if (btnNext) btnNext.disabled = false;
          }
        } else if (!allValid) {
          form.querySelector(':invalid')?.focus();
        } else if (!datesOk) {
          form.querySelector('input[name="fechaExpiracion"]')?.focus();
        }
      }
    });
  }
};

window.LicenciaForm = LicenciaForm;