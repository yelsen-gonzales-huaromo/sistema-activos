// LicenciaForm: inicialización de formularios de Licencia con Wizard (Crear/Editar)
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

// Función para manejar la obligatoriedad de campos según el tipo de licencia
function handleLicenseTypeChange(formEl) {
  const tipoLicenciaSelect = formEl.querySelector('select[name="idTipoLicencia"]');
  if (!tipoLicenciaSelect) return;

  const selectedOption = tipoLicenciaSelect.options[tipoLicenciaSelect.selectedIndex];
  const tipo = selectedOption ? selectedOption.getAttribute('data-tipo-licencia') : '';
  const isFree = tipo && /open source/i.test(tipo);

  // Campos que se vuelven opcionales si la licencia es "Open Source"
  const optionalFields = ['precioActivo', 'idOrigen', 'idProveedor', 'fechaAdquisicion'];

  optionalFields.forEach(fieldName => {
    const field = formEl.querySelector(`[name="${fieldName}"]`);
    if (field) {
      field.required = !isFree;
    }
  });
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
    goto(i) { const idx = Math.max(0, Math.min(steps.length - 1, Number(i))); show(idx); }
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
    const tipoLicenciaSelect = qs(form, 'select[name="idTipoLicencia"]');
    const wizard = initWizard(container, ['#step-licencia-activo', '#step-licencia-datos'], {
      onChange(current, total) {
        if (btnPrev) btnPrev.disabled = current === 0;
        if (btnNext) {
          const isLastStep = current === total - 1;
          btnNext.innerHTML = isLastStep ? '<i class="ti ti-device-floppy me-1"></i> Guardar' : 'Siguiente';
          btnNext.setAttribute('aria-label', isLastStep ? 'Guardar' : 'Siguiente');
        }
      }
    });

    // Reinicializar Choices para selects
    try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(container); } catch (_) { }

    // Inicializar Dropzone moderno para imagen/documento (igual que en Equipos)
    try {
      if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
        const config = {
          imagen: { acceptedFiles: 'image/*' },
          documento: { acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }
        };
        window.DropzoneHelper.initUploadInputs(container, config);
      }
    } catch (err) { console.warn('Dropzone (crear licencia):', err); }

    // Listener para el cambio de tipo de licencia
    if (tipoLicenciaSelect) {
      tipoLicenciaSelect.addEventListener('change', () => handleLicenseTypeChange(form));
      // Llamada inicial para establecer el estado correcto
      handleLicenseTypeChange(form);
    }

    if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

    if (btnNext) btnNext.addEventListener('click', (e) => {
      e.preventDefault();
      const currentStepEl = qsa(form, '.wizard-content > section')[wizard.currentIndex()];

      // Forzar validación de HTML5 en el paso actual
      form.classList.add('was-validated');
      const inputsInStep = qsa(currentStepEl, 'input, select, textarea');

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
        handleLicenseTypeChange(form); // Asegurar que los required estén bien antes de validar
        const allValid = validateRequiredFields(form);
        const datesOk = validateDates(form);
        form.classList.add('was-validated');

        if (allValid && datesOk) {
          if (btnNext) btnNext.disabled = true;
          try {
            form.submit();
          } catch (err) {
            if (btnNext) btnNext.disabled = false;
          }
        } else {
          // Si hay inválidos, mover el wizard al paso que contiene el primer error visible
          const firstInvalid = form.querySelector(':invalid');
          if (firstInvalid) {
            const invalidSection = firstInvalid.closest('section');
            if (invalidSection) {
              const stepIds = ['step-licencia-activo', 'step-licencia-datos'];
              const idx = stepIds.indexOf(invalidSection.id);
              if (idx >= 0 && typeof wizard.goto === 'function') wizard.goto(idx);
              firstInvalid.focus();
            }
          } else if (!datesOk) {
            const expInput = form.querySelector('input[name="fechaExpiracion"]');
            if (expInput) {
              const invalidSection = expInput.closest('section');
              const stepIds = ['step-licencia-activo', 'step-licencia-datos'];
              const idx = invalidSection ? stepIds.indexOf(invalidSection.id) : 0;
              if (idx >= 0 && typeof wizard.goto === 'function') wizard.goto(idx);
              expInput.focus();
            }
          }
        }
      }
    });

    function validateRequiredFields(container) {
      const required = qsa(container, '[required]');
      let ok = true;
      required.forEach((el) => {
        if (!el.checkValidity()) {
          ok = false;
          const parent = el.closest('.choices') || el.parentElement;
          if (parent) parent.classList.add('is-invalid');
        }
      });
      return ok;
    }
  },
  initEditar(modalEl) {
    const container = modalEl || document;
    // Idempotente
    if (container.dataset.initEditarLicenciaDone === '1') return;
    container.dataset.initEditarLicenciaDone = '1';

    const btnPrev = qs(container, '#btnWizardPrevLicenciaEdit');
    const btnNext = qs(container, '#btnWizardNextLicenciaEdit');
    const form = qs(container, '#formEditarLicencia');
    const tipoLicenciaSelect = qs(form, 'select[name="idTipoLicencia"]');
    const wizard = initWizard(container, ['#step-licencia-activo', '#step-licencia-datos'], {
      onChange(current, total) {
        if (btnPrev) btnPrev.disabled = current === 0;
        if (btnNext) {
          const isLastStep = current === total - 1;
          btnNext.innerHTML = isLastStep ? '<i class="ti ti-device-floppy me-1"></i> Guardar Cambios' : 'Siguiente';
          btnNext.setAttribute('aria-label', isLastStep ? 'Guardar Cambios' : 'Siguiente');
        }
      }
    });

    // Reinicializar Choices para selects
    try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(container); } catch (_) { }

    // Inicializar Dropzone moderno para imagen/documento en edición
    try {
      if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
        const config = {
          imagen: { acceptedFiles: 'image/*' },
          documento: { acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }
        };
        window.DropzoneHelper.initUploadInputs(container, config);
      }
    } catch (err) { console.warn('Dropzone (editar licencia):', err); }

    // Listener para el cambio de tipo de licencia en edición
    if (tipoLicenciaSelect) {
      tipoLicenciaSelect.addEventListener('change', () => handleLicenseTypeChange(form));
      // Llamada inicial para establecer el estado correcto
      handleLicenseTypeChange(form);
    }

    if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });

    if (btnNext) btnNext.addEventListener('click', (e) => {
      e.preventDefault();
      const currentStepEl = qsa(form, '.wizard-content > section')[wizard.currentIndex()];

      // Forzar validación de HTML5 en el paso actual
      form.classList.add('was-validated');

      const stepIsValid = validateRequiredFields(currentStepEl);
      if (!stepIsValid) {
        currentStepEl.querySelector(':invalid')?.focus();
        return;
      }

      if (wizard.currentIndex() < wizard.count() - 1) {
        wizard.next();
      } else {
        handleLicenseTypeChange(form); // Asegurar que los required estén bien antes de validar
        const allValid = validateRequiredFields(form);
        const datesOk = validateDates(form);
        form.classList.add('was-validated');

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

    function validateRequiredFields(container) {
      const required = qsa(container, '[required]');
      let ok = true;
      required.forEach((el) => {
        if (!el.checkValidity()) {
          ok = false;
          const parent = el.closest('.choices') || el.parentElement;
          if (parent) parent.classList.add('is-invalid');
        }
      });
      return ok;
    }
  }
};

window.LicenciaForm = LicenciaForm;
// Utilidades básicas de selección DOM y fallback de Choices
function qs(root, selector) {
  return (root || document).querySelector(selector);
}

function qsa(root, selector) {
  return Array.from((root || document).querySelectorAll(selector));
}

// Evita errores si reinitializeChoices no está definido aún
if (typeof window.reinitializeChoices !== 'function') {
  window.reinitializeChoices = function () { };
}