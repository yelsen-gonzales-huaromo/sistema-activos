// ServidorForm: inicialización de formularios de Crear/Editar Servidor
// Encapsula wizard, validación del paso 1 y manejo de recursos (usa RecursosForm)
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
      steps.forEach((step, i) => {
        step.style.display = i === index ? '' : 'none';
      });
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

  function initRecursos(container, isEditar) {
    const recursosStep = qs(container, isEditar ? '#step-servidor-recursos-edit' : '#step-servidor-recursos');
    if (!recursosStep || !window.RecursosForm) return null;

    window.RecursosForm.init({
      container: recursosStep,
      addBtnSelector: isEditar ? '#btnAddRecursoEdit' : '#btnAddRecurso',
      listSelector: isEditar ? '#recursosListEdit' : '#recursosList',
      templateSelector: isEditar ? '#recursoCardTplEdit' : '#recursoCardTpl',
      // No usamos hidden; la serialización se hace en memoria
      serializeToInputSelector: null,
    });

    return window.RecursosForm;
  }

  function fetchRecursosServidor(idServidor) {
    const url = '/servidor/servidores/' + encodeURIComponent(idServidor) + '/recursos';
    return fetch(url, { headers: { 'Accept': 'application/json' } })
      .then((r) => r.ok ? r.json() : [])
      .catch(() => []);
  }

  function postRecursosServidor(idServidor, recursos) {
    const url = '/servidor/servidores/' + encodeURIComponent(idServidor) + '/recursos';
    // Normalizar al esquema del backend: {idRecurso, valor, idUnidad}
    const normalized = Array.isArray(recursos) ? recursos.map((it) => ({
      idRecurso: it.idRecurso || it.recursoId || null,
      valor: (it.valor != null ? it.valor : it.cantidad != null ? String(it.cantidad) : null),
      idUnidad: it.idUnidad || it.unidadMedida || it.unidad || null,
    })).filter(x => x.idRecurso) : [];
    // Incluir CSRF en encabezados para evitar 403 por Spring Security
    const csrfTokenEl = document.querySelector('meta[name="_csrf"]');
    const csrfHeaderEl = document.querySelector('meta[name="_csrf_header"]');
    const headers = { 'Content-Type': 'application/json', 'Accept': 'application/json' };
    if (csrfTokenEl && csrfHeaderEl) {
      const token = csrfTokenEl.getAttribute('content');
      const headerName = csrfHeaderEl.getAttribute('content');
      if (token && headerName) {
        headers[headerName] = token;
      }
    }
    return fetch(url, {
      method: 'POST',
      headers,
      body: JSON.stringify(normalized || []),
      credentials: 'same-origin',
    });
  }

  const ServidorForm = {
    initCrear(modalEl) {
      const container = modalEl || document;
      // Hacer idempotente para evitar doble binding al reabrir el modal
      if (container.dataset.initCrearDone === '1') return;
      container.dataset.initCrearDone = '1';
      const btnPrev = qs(container, '#btnWizardPrev');
      const btnNext = qs(container, '#btnWizardNext');
      const btnFinish = qs(container, '#btnWizardFinish');
      const form = qs(container, '#formCrearServidor');
      const wizard = initWizard(container, ['#step-servidor-datos', '#step-servidor-recursos'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
          }
        }
      });
      const recursos = initRecursos(container, false);

      // Reinitialize Choices for selects
      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container);
      }

      // botones ya definidos arriba

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });
      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) {
          const ok = validateRequiredFields(qs(container, '#step-servidor-datos'));
          if (!ok) return;
          wizard.next();
          return;
        }
        // Finalizar creando con fetch + FormData y encabezado CSRF (sin inputs ocultos)
        const data = recursos ? recursos.getData() : [];
        if (form) {
          const normalized = Array.isArray(data) ? data.map((it) => ({
            idRecurso: it.idRecurso || it.recursoId || null,
            valor: (it.valor != null ? it.valor : it.cantidad != null ? String(it.cantidad) : null),
            idUnidad: it.idUnidad || it.unidadMedida || it.unidad || null,
          })).filter(x => x.idRecurso) : [];

          const fd = new FormData(form);
          fd.append('recursos', JSON.stringify(normalized || []));

          const submitBtn = form.querySelector('[type="submit"], .btn-finish, #btnWizardNext');
          if (submitBtn) submitBtn.disabled = true;

          // CSRF header desde meta
          const csrfTokenEl = document.querySelector('meta[name="_csrf"]');
          const csrfHeaderEl = document.querySelector('meta[name="_csrf_header"]');
          const headers = { 'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8' };
          if (csrfTokenEl && csrfHeaderEl) {
            const token = csrfTokenEl.getAttribute('content');
            const headerName = csrfHeaderEl.getAttribute('content');
            if (token && headerName) headers[headerName] = token;
          }

          fetch(form.getAttribute('action') || '/servidor/servidores/crear-con-recursos', {
            method: 'POST',
            body: fd,
            headers,
            credentials: 'same-origin',
          })
            .then((resp) => {
              if (!resp.ok) return resp.text().then((t) => Promise.reject(new Error(t || 'Error al crear servidor')));
              if (resp.redirected && resp.url) {
                window.location.href = resp.url;
                return;
              }
              // Fallback si no hay redirect explícito
              window.location.reload();
            })
            .catch((err) => {
              console.error('Error al enviar el formulario de creación', err);
              alert('No se pudo crear el servidor.');
            })
            .finally(() => { if (submitBtn) submitBtn.disabled = false; });
        }
      });
      if (btnFinish) btnFinish.addEventListener('click', (e) => {
        e.preventDefault();
        // Botón finalizar: fetch + FormData con encabezado CSRF (sin inputs ocultos)
        const data = recursos ? recursos.getData() : [];
        if (form) {
          const normalized = Array.isArray(data) ? data.map((it) => ({
            idRecurso: it.idRecurso || it.recursoId || null,
            valor: (it.valor != null ? it.valor : it.cantidad != null ? String(it.cantidad) : null),
            idUnidad: it.idUnidad || it.unidadMedida || it.unidad || null,
          })).filter(x => x.idRecurso) : [];

          const fd = new FormData(form);
          fd.append('recursos', JSON.stringify(normalized || []));

          const submitBtn = form.querySelector('[type="submit"], .btn-finish, #btnWizardNext');
          if (submitBtn) submitBtn.disabled = true;

          // CSRF header desde meta
          const csrfTokenEl = document.querySelector('meta[name="_csrf"]');
          const csrfHeaderEl = document.querySelector('meta[name="_csrf_header"]');
          const headers = { 'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8' };
          if (csrfTokenEl && csrfHeaderEl) {
            const token = csrfTokenEl.getAttribute('content');
            const headerName = csrfHeaderEl.getAttribute('content');
            if (token && headerName) headers[headerName] = token;
          }

          fetch(form.getAttribute('action') || '/servidor/servidores/crear-con-recursos', {
            method: 'POST',
            body: fd,
            headers,
            credentials: 'same-origin',
          })
            .then((resp) => {
              if (!resp.ok) return resp.text().then((t) => Promise.reject(new Error(t || 'Error al crear servidor')));
              if (resp.redirected && resp.url) {
                window.location.href = resp.url;
                return;
              }
              window.location.reload();
            })
            .catch((err) => {
              console.error('Error al enviar el formulario de creación', err);
              alert('No se pudo crear el servidor.');
            })
            .finally(() => { if (submitBtn) submitBtn.disabled = false; });
        }
      });
    },

    initEditar(container) {
      // Hacer idempotente para evitar doble binding al reabrir el modal
      if (container.dataset.initEditarDone === '1') return;
      container.dataset.initEditarDone = '1';
      const btnPrev = qs(container, '#btnWizardPrevEdit');
      const btnNext = qs(container, '#btnWizardNextEdit');
      const btnFinish = qs(container, '#btnWizardFinishEdit');
      const form = qs(container, '#formEditarServidor');
      const wizard = initWizard(container, ['#step-servidor-datos-edit', '#step-servidor-recursos-edit'], {
        onChange(current, total) {
          if (btnPrev) btnPrev.disabled = current === 0;
          if (btnNext) {
            const isLast = current >= (total - 1);
            btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar Cambios' : 'Siguiente';
            btnNext.setAttribute('aria-label', isLast ? 'Guardar Cambios' : 'Siguiente');
          }
        }
      });
      const recursos = initRecursos(container, true);

      if (typeof window.reinitializeChoices === 'function') {
        window.reinitializeChoices(container);
      }

      // botones ya definidos arriba

      if (btnPrev) btnPrev.addEventListener('click', (e) => { e.preventDefault(); wizard.prev(); });
      if (btnNext) btnNext.addEventListener('click', (e) => {
        e.preventDefault();
        const isLast = wizard.currentIndex() >= (wizard.count() - 1);
        if (!isLast) {
          const ok = validateRequiredFields(qs(container, '#step-servidor-datos-edit'));
          if (!ok) return;
          wizard.next();
          return;
        }
        // Last step acts as finish if no explicit finish button
        const data = recursos ? recursos.getData() : [];
        const modal = document.getElementById('modalEditarServidor');
        const servidorId = modal ? modal.getAttribute('data-open-servidor-id') : null;
        if (servidorId) {
          const submitBtn = form?.querySelector('[type="submit"], .btn-finish');
          if (submitBtn) submitBtn.disabled = true;
          postRecursosServidor(servidorId, data)
            .then((resp) => {
              if (!resp.ok) return resp.text().then((t) => Promise.reject(new Error(t || 'Error al guardar recursos')));
              if (form) form.submit();
            })
            .catch((err) => {
              console.error('Error al guardar recursos del servidor', err);
              alert('No se pudieron actualizar los recursos. Intente nuevamente.');
            })
            .finally(() => { if (submitBtn) submitBtn.disabled = false; });
        } else {
          if (form) form.submit();
        }
      });

      // Preload recursos existentes del servidor
      const modal = document.getElementById('modalEditarServidor');
      const servidorId = modal ? modal.getAttribute('data-open-servidor-id') : null;
      if (servidorId) {
        fetchRecursosServidor(servidorId).then((items) => {
          if (recursos && Array.isArray(items)) recursos.setData(items);
        });
      }

      if (btnFinish) btnFinish.addEventListener('click', (e) => {
        e.preventDefault();
        const data = recursos ? recursos.getData() : [];
        if (servidorId) {
          const submitBtn = form?.querySelector('[type="submit"], .btn-finish');
          if (submitBtn) submitBtn.disabled = true;
          postRecursosServidor(servidorId, data)
            .then((resp) => {
              if (!resp.ok) return resp.text().then((t) => Promise.reject(new Error(t || 'Error al guardar recursos')));
              if (form) form.submit();
            })
            .catch((err) => {
              console.error('Error al guardar recursos del servidor', err);
              alert('No se pudieron actualizar los recursos. Intente nuevamente.');
            })
            .finally(() => { if (submitBtn) submitBtn.disabled = false; });
        } else {
          if (form) form.submit();
        }
      });
    },
  };

  window.ServidorForm = ServidorForm;
})();