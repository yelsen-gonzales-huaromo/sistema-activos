(() => {
  'use strict';

  // Evitar redeclaraciones si el script se incluye dos veces
  if (window.__LicenciasUIInitialized) return;
  window.__LicenciasUIInitialized = true;

  const qs = (sel, root = document) => root.querySelector(sel);
  const qsa = (sel, root = document) => Array.from(root.querySelectorAll(sel));

  const state = {
    listController: null
  };

  // ---------- Utilidades de lista/paginación ----------
  function getPageKey() { return 'pageSize:/software/licencias'; }
  function getPreferredPageSize() {
    try {
      const raw = localStorage.getItem(getPageKey());
      const n = parseInt(raw, 10);
      return Number.isFinite(n) && n > 0 ? n : null;
    } catch (e) { return null; }
  }
  function setPreferredPageSize(size) {
    try {
      const n = parseInt(size, 10);
      if (Number.isFinite(n) && n > 0) localStorage.setItem(getPageKey(), String(n));
    } catch (e) { /* noop */ }
  }

  function toFragmentUrl(href) {
    const u = new URL(href, window.location.origin);
    u.searchParams.set('fragment', 'true');
    return u.pathname + '?' + u.searchParams.toString();
  }
  function sanitizeUrlForHistory(href) {
    const u = new URL(href, window.location.origin);
    u.searchParams.delete('fragment');
    const params = u.searchParams.toString();
    return u.pathname + (params ? ('?' + params) : '');
  }

  function buildHrefFromLocation(overrides = {}) {
    const u = new URL(window.location.href);
    if (!u.pathname.endsWith('/software/licencias')) u.pathname = '/software/licencias';

    // Buscar
    if (overrides.query !== undefined) {
      const q = (overrides.query || '').trim();
      if (q) u.searchParams.set('searchKey', q); else u.searchParams.delete('searchKey');
    }
    if (u.searchParams.has('searchKey')) {
      const v = u.searchParams.get('searchKey');
      u.searchParams.delete('searchKey');
      if (v) u.searchParams.set('query', v);
    }

    // Filtros
    if (overrides.tipoLicenciaId !== undefined) {
      const v = overrides.tipoLicenciaId;
      if (v) u.searchParams.set('tipoLicenciaId', v); else u.searchParams.delete('tipoLicenciaId');
    }
    if (overrides.estado !== undefined) {
      const v = overrides.estado;
      if (v) u.searchParams.set('estado', v); else u.searchParams.delete('estado');
    }

    // Paginación
    if (overrides.page !== undefined) u.searchParams.set('page', String(overrides.page));
    else if (!u.searchParams.has('page')) u.searchParams.set('page', '0');

    if (overrides.size !== undefined) u.searchParams.set('size', String(overrides.size));
    else if (!u.searchParams.has('size')) {
      const defaultSize = window.APP_CONFIG?.pagination?.defaultSize || 10;
      u.searchParams.set('size', String(defaultSize));
    }

    return u.href;
  }

  function fetchLicenciasByHref(href) {
    const listContainer = qs('#licencia-list-container');
    if (!listContainer) return Promise.resolve();
    if (state.listController) state.listController.abort();
    state.listController = new AbortController();

    listContainer.classList.add('loading');
    const fragmentUrl = toFragmentUrl(href);

    return fetch(fragmentUrl, {
      signal: state.listController.signal,
      headers: { 'X-Requested-With': 'XMLHttpRequest' }
    })
      .then(async (response) => {
        if (!response.ok) {
          const serverText = await response.text();
          throw new Error(serverText || ('Error ' + response.status + ': ' + response.statusText));
        }
        return response.text();
      })
      .then((html) => {
        listContainer.innerHTML = html;
        try { if (window.reinitializeChoices) window.reinitializeChoices(); } catch (_) { /* noop */ }
        try {
          const tooltipEls = qsa('[data-bs-toggle="tooltip"]', listContainer);
          tooltipEls.forEach(el => new window.bootstrap.Tooltip(el));
        } catch (_) { /* noop */ }
        history.pushState(null, '', sanitizeUrlForHistory(href));
      })
      .catch((error) => {
        if (error.name !== 'AbortError') {
          console.error('Error al cargar licencias:', error);
          listContainer.innerHTML = '<div class="alert alert-danger">Error al cargar las licencias. Por favor, recarga la página.</div>';
        }
      })
      .finally(() => {
        listContainer.classList.remove('loading');
      });
  }

  function wireListEvents() {
    const listContainer = qs('#licencia-list-container');
    const searchInput = qs('#searchInput');
    const tipoSelect = qs('#tipoLicenciaId');
    const estadoSelect = qs('#estado');

    let debounceTimer;

    // Aplicar tamaño almacenado al cargar
    (function applyStoredSizeOnLoad() {
      const stored = getPreferredPageSize();
      if (!stored) return;
      const url = new URL(window.location.href);
      let currentSize = parseInt(url.searchParams.get('size') || '', 10);
      if (!Number.isFinite(currentSize) || currentSize <= 0) {
        const selectEl = qs('#pageSizeSelect');
        currentSize = selectEl ? parseInt(selectEl.value, 10) : (window.APP_CONFIG?.pagination?.defaultSize || 10);
      }
      if (stored && stored !== currentSize) {
        const selectEl = qs('#pageSizeSelect');
        if (selectEl) selectEl.value = String(stored);
        const href = buildHrefFromLocation({ size: stored, page: 0 });
        fetchLicenciasByHref(href);
      }
    })();

    searchInput?.addEventListener('input', () => {
      clearTimeout(debounceTimer);
      debounceTimer = setTimeout(() => {
        const href = buildHrefFromLocation({ query: (searchInput.value || '').trim(), page: 0 });
        fetchLicenciasByHref(href);
      }, 350);
    });
    tipoSelect?.addEventListener('change', () => {
      const href = buildHrefFromLocation({ tipoLicenciaId: tipoSelect.value || '', page: 0 });
      fetchLicenciasByHref(href);
    });
    estadoSelect?.addEventListener('change', () => {
      const href = buildHrefFromLocation({ estado: estadoSelect.value || '', page: 0 });
      fetchLicenciasByHref(href);
    });

    listContainer?.addEventListener('click', (e) => {
      const pageLink = e.target.closest('a.page-link');
      if (pageLink && !pageLink.closest('.disabled')) {
        e.preventDefault();
        fetchLicenciasByHref(pageLink.href);
      }
    });
    listContainer?.addEventListener('change', (e) => {
      if (e.target && e.target.id === 'pageSizeSelect') {
        const newSize = parseInt(e.target.value, 10);
        if (Number.isFinite(newSize) && newSize > 0) setPreferredPageSize(newSize);
        const href = buildHrefFromLocation({ size: isNaN(newSize) ? undefined : newSize, page: 0 });
        fetchLicenciasByHref(href);
      }
    });

    // Exponer para uso externo (si fuese necesario)
    window.LicenciasTable = { fetchByUrl: fetchLicenciasByHref };
  }

  // ---------- Gestor de modales ----------
  function inertOnHide(modalEl) {
    modalEl.addEventListener('hide.bs.modal', function () {
      const active = document.activeElement;
      if (active && modalEl.contains(active)) {
        try { active.blur(); } catch (_) { /* noop */ }
      }
      modalEl.setAttribute('inert', '');
    });
    modalEl.addEventListener('hidden.bs.modal', function () { modalEl.setAttribute('inert', ''); });
    modalEl.addEventListener('shown.bs.modal', function () { modalEl.removeAttribute('inert'); });
  }

  function initModalCrear() {
    const modalCrearEl = qs('#modalCrearLicencia');
    if (!modalCrearEl) return;

    modalCrearEl.addEventListener('show.bs.modal', function () {
      modalCrearEl.removeAttribute('inert');
      (function loadLicenciaSelectOptions(modalEl) {
        const selAplicativo = modalEl.querySelector('select[name="idAplicativo"]');
        const selTipo = modalEl.querySelector('select[name="idTipoLicencia"]');
        const selOrigen = modalEl.querySelector('select[name="idOrigen"]');
        const selProveedor = modalEl.querySelector('select[name="idProveedor"]');
        if (!selAplicativo && !selTipo && !selOrigen && !selProveedor) return;

        function setOptions(selectEl, items, placeholder) {
          if (!selectEl) return;
          const prev = selectEl.value || '';
          const data = [{ value: '', label: placeholder, selected: !prev }]
            .concat((items || []).map(i => ({ value: String(i.id), label: i.label })));
          try {
            if (selectEl.choices && typeof selectEl.choices.clearChoices === 'function') {
              selectEl.choices.clearChoices();
              selectEl.choices.setChoices(data, 'value', 'label', true);
            } else {
              selectEl.innerHTML = data.map(d => `<option value="${d.value}"${d.selected ? ' selected' : ''}>${d.label}</option>`).join('');
            }
            if (prev) {
              if (selectEl.choices && typeof selectEl.choices.setChoiceByValue === 'function') selectEl.choices.setChoiceByValue(String(prev));
              else selectEl.value = String(prev);
            }
          } catch (e) { /* noop */ }
        }

        fetch('/software/licencias/options', { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
          .then(r => r.json())
          .then(json => {
            setOptions(selAplicativo, json?.aplicativos, 'Seleccione aplicativo');
            setOptions(selTipo, json?.tipoLicencias, 'Seleccione tipo');
            setOptions(selOrigen, json?.origenes, 'Seleccione origen');
            setOptions(selProveedor, json?.proveedores, 'Seleccione proveedor');
            try { if (window.reinitializeChoices) window.reinitializeChoices(modalEl); } catch (_) { /* noop */ }
          })
          .catch(() => { try { if (window.reinitializeChoices) window.reinitializeChoices(modalEl); } catch (_) { /* noop */ } });
      })(modalCrearEl);

      try { if (window.LicenciaForm && typeof window.LicenciaForm.initCrear === 'function') window.LicenciaForm.initCrear(modalCrearEl); } catch (_) { /* noop */ }

    });

    inertOnHide(modalCrearEl);
  }

  function initModalEditar() {
    const modalEditarEl = qs('#modalEditarLicencia');
    if (!modalEditarEl) return;

    modalEditarEl.addEventListener('show.bs.modal', function (event) {
      modalEditarEl.removeAttribute('inert');
      const button = event.relatedTarget;
      const id = button?.getAttribute('data-id') || modalEditarEl.getAttribute('data-open-licencia-id');
      const cont = qs('#editar-licencia-contenido');
      if (!id || !cont) return;
      cont.innerHTML = `<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>`;
      const url = `/software/licencias/editar/${id}`;
      fetch(toFragmentUrl(url), { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
        .then(async (response) => {
          if (!response.ok) { const serverText = await response.text(); throw new Error(serverText || ('Error ' + response.status)); }
          return response.text();
        })
        .then(html => {
          cont.innerHTML = html;
          try { if (window.reinitializeChoices) window.reinitializeChoices(cont); } catch (_) { /* noop */ }
          try { if (window.LicenciaForm && typeof window.LicenciaForm.initEditar === 'function') window.LicenciaForm.initEditar(modalEditarEl); } catch (_) { /* noop */ }
          // Inicializar Dropzone una vez que el contenido dinámico esté inyectado
          try {
            if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
              window.DropzoneHelper.initUploadInputs(modalEditarEl, {
                documento: { acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }
              });
            }
          } catch (_) { /* noop */ }
        })
        .catch(error => {
          console.error('Error al cargar edición de licencia:', error);
          cont.innerHTML = `<div class="alert alert-danger">No se pudo cargar el formulario de edición.</div>`;
        });
    });

    inertOnHide(modalEditarEl);
  }

  function initModalAsignar() {
    const modalAsignarEl = qs('#modalAsignarLicencia');
    if (!modalAsignarEl) return;

    modalAsignarEl.addEventListener('show.bs.modal', function (event) {
      modalAsignarEl.removeAttribute('inert');
      const button = event.relatedTarget;
      const id = button?.getAttribute('data-id');
      const cont = qs('#asignar-licencia-contenido');
      if (!id || !cont) return;
      cont.innerHTML = `<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>`;
      const url = `/software/licencias/asignar/${id}`;
      fetch(toFragmentUrl(url), { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
        .then(async (response) => {
          if (!response.ok) { const serverText = await response.text(); throw new Error(serverText || ('Error ' + response.status)); }
          return response.text();
        })
        .then(html => {
          cont.innerHTML = html;
          try { if (window.reinitializeChoices) window.reinitializeChoices(cont); } catch (_) { /* noop */ }
        })
        .catch(error => {
          console.error('Error al cargar asignación de licencia:', error);
          cont.innerHTML = `<div class="alert alert-danger">No se pudo cargar el formulario de asignación.</div>`;
        });
    });

    inertOnHide(modalAsignarEl);
  }

  function initModalEliminar() {
    const modalEliminarEl = qs('#modalEliminarLicencia');
    if (!modalEliminarEl) return;

    modalEliminarEl.addEventListener('show.bs.modal', function (event) {
      modalEliminarEl.removeAttribute('inert');
      const button = event.relatedTarget;
      const id = button?.getAttribute('data-id') || modalEliminarEl.getAttribute('data-open-licencia-id');
      const clave = button?.getAttribute('data-licencia-clave') || modalEliminarEl.getAttribute('data-open-licencia-nombre');
      const claveSpan = qs('#claveLicenciaEliminar', modalEliminarEl);
      const form = qs('#formEliminarLicencia', modalEliminarEl);
      if (claveSpan) claveSpan.textContent = clave || '[licencia]';
      if (form && id) form.action = `/software/licencias/delete/${id}`;
    });

    inertOnHide(modalEliminarEl);
  }

  function initModalDetalle() {
    const modalDetalleEl = qs('#modalDetalleLicencia');
    if (!modalDetalleEl) return;

    inertOnHide(modalDetalleEl);

    const detalleContenido = qs('#detalle-licencia-contenido');
    modalDetalleEl.addEventListener('show.bs.modal', function (event) {
      modalDetalleEl.removeAttribute('inert');
      const button = event.relatedTarget;
      const licenciaId = button?.getAttribute('data-id');
      if (!licenciaId || !detalleContenido) return;
      detalleContenido.innerHTML = `<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>`;
      fetch(`/software/licencias/detalle/${licenciaId}?fragment=true`, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
        .then(async (response) => {
          if (!response.ok) { const serverText = await response.text(); throw new Error(serverText || ('Error ' + response.status)); }
          return response.text();
        })
        .then(html => {
          detalleContenido.innerHTML = html;
          try { if (window.reinitializeChoices) window.reinitializeChoices(detalleContenido); } catch (_) { /* noop */ }
          // Enlazar acciones de detalle (copiar y preview)
          wireDetalleActions(detalleContenido);
          // Inicializar previsualización inline dentro del tab "Activo"
          try { initInlinePreview(detalleContenido); } catch (_) { /* noop */ }
        })
        .catch(error => {
          console.error('Error al cargar detalle de licencia:', error);
          detalleContenido.innerHTML = `<div class="alert alert-danger">No se pudo cargar el detalle.</div>`;
        });
    });
  }

  // Inicializa la previsualización inline (imagen / documento) dentro del modal de detalle
  function initInlinePreview(root) {
    const container = root.querySelector('#licenciaInlinePreviewContainer');
    if (!container) return;

    const zoomOut = root.querySelector('#inlinePreviewZoomOut');
    const zoomIn = root.querySelector('#inlinePreviewZoomIn');
    const fitBtn = root.querySelector('#inlinePreviewFit');
    const rotateBtn = root.querySelector('#inlinePreviewRotate');
    const openNew = root.querySelector('#inlinePreviewOpenNew');
    const download = root.querySelector('#inlinePreviewDownload');

    let scale = 1;
    let rotation = 0;
    let currentType = null; // 'image' | 'doc'

    function clear() { container.innerHTML = ''; }
    function setToolbarFor(type) {
      const enableImage = type === 'image';
      [zoomOut, zoomIn, fitBtn, rotateBtn].forEach(btn => { if (btn) btn.disabled = !enableImage; });
    }

    function renderImage(url) {
      clear();
      const wrap = document.createElement('div');
      wrap.className = 'd-flex justify-content-center align-items-center p-3';
      const img = document.createElement('img');
      img.src = url;
      img.alt = 'Previsualización';
      img.className = 'img-fluid rounded shadow-sm';
      img.style.transition = 'transform 0.15s ease-in-out';
      wrap.appendChild(img);
      container.appendChild(wrap);

      // Controles
      scale = 1; rotation = 0;
      function applyTransform() { img.style.transform = `scale(${scale}) rotate(${rotation}deg)`; }
      zoomIn && (zoomIn.onclick = () => { scale = Math.min(scale + 0.1, 5); applyTransform(); });
      zoomOut && (zoomOut.onclick = () => { scale = Math.max(scale - 0.1, 0.2); applyTransform(); });
      fitBtn && (fitBtn.onclick = () => { scale = 1; rotation = 0; applyTransform(); });
      rotateBtn && (rotateBtn.onclick = () => { rotation = (rotation + 90) % 360; applyTransform(); });
    }

    function renderDoc(url) {
      clear();
      const isPdf = /\.pdf($|\?)/i.test(url);
      const src = isPdf ? url : ('https://view.officeapps.live.com/op/view.aspx?src=' + encodeURIComponent(new URL(url, window.location.origin).href));
      const ratio = document.createElement('div');
      ratio.className = 'ratio ratio-16x9';
      const iframe = document.createElement('iframe');
      iframe.className = 'w-100 h-100 border-0';
      iframe.src = src;
      iframe.setAttribute('allowfullscreen', '');
      ratio.appendChild(iframe);
      container.appendChild(ratio);

      // Desactivar controles de imagen para documentos
      [zoomOut, zoomIn, fitBtn, rotateBtn].forEach(btn => { if (btn) btn.onclick = null; });
    }

    function render(type, url) {
      currentType = type;
      setToolbarFor(type);
      if (openNew) openNew.href = url || '#';
      if (download) download.href = url || '#';
      if (type === 'image') renderImage(url); else renderDoc(url);
    }

    // Carga automática (prioriza documento, luego imagen) desde data-attributes
    const defaultUrlImage = container.getAttribute('data-img-url');
    const defaultUrlDoc = container.getAttribute('data-doc-url');
    if (defaultUrlDoc) render('doc', defaultUrlDoc);
    else if (defaultUrlImage) render('image', defaultUrlImage);
    else {
      clear();
      container.innerHTML = '<div class="text-muted p-4">Sin contenido para previsualizar.</div>';
      setToolbarFor(null);
    }

    // También inicializar al cambiar al tab "Activo"
    const tabBtn = root.querySelector('#tab-activo-btn');
    if (tabBtn) {
      tabBtn.addEventListener('shown.bs.tab', function () {
        const hasContent = container.children.length > 0;
        if (!hasContent) {
          if (defaultUrlDoc) render('doc', defaultUrlDoc);
          else if (defaultUrlImage) render('image', defaultUrlImage);
        }
      });
    }
  }

  // Función reutilizable para abrir el visor de archivos (imagen / documento)
  function openPreviewUrl(url) {
    if (!url) return;
    const modal = qs('#licenciaPreviewModal');
    const cont = qs('#licenciaPreviewContainer');
    const openNew = qs('#previewOpenNew');
    const download = qs('#licenciaPreviewDownload');
    const zoomIn = qs('#previewZoomIn');
    const zoomOut = qs('#previewZoomOut');
    const fit = qs('#previewFit');
    const rotate = qs('#previewRotate');

    if (!modal || !cont) {
      // Si el modal no existe, abrir en nueva pestaña
      try { window.open(url, '_blank'); } catch (_) { }
      return;
    }

    cont.innerHTML = '';
    let scale = 1;
    let rotation = 0;
    function applyTransform(el) { el.style.transform = `scale(${scale}) rotate(${rotation}deg)`; }

    const isPdf = /\.pdf($|\?)/i.test(url);
    if (!isPdf) {
      const img = new Image();
      img.src = url;
      img.className = 'img-fluid d-block mx-auto';
      img.style.transition = 'transform 0.15s ease-in-out';
      cont.appendChild(img);
      zoomIn?.addEventListener('click', () => { scale = Math.min(scale + 0.1, 3); applyTransform(img); });
      zoomOut?.addEventListener('click', () => { scale = Math.max(scale - 0.1, 0.2); applyTransform(img); });
      fit?.addEventListener('click', () => { scale = 1; rotation = 0; applyTransform(img); });
      rotate?.addEventListener('click', () => { rotation = (rotation + 90) % 360; applyTransform(img); });
    } else {
      const iframe = document.createElement('iframe');
      iframe.src = url;
      iframe.style.width = '100%';
      iframe.style.height = '70vh';
      iframe.style.border = '0';
      cont.appendChild(iframe);
    }

    if (openNew) openNew.href = url;
    if (download) download.href = url;
    try { window.bootstrap.Modal.getOrCreateInstance(modal).show(); } catch (_) { /* noop */ }
  }

  function wireDetalleActions(root) {
    // Copiar clave
    root.addEventListener('click', (e) => {
      const btnCopy = e.target.closest('[data-action="copy"]');
      if (btnCopy) {
        const text = btnCopy.getAttribute('data-copy-text') || '';
        if (!text) return;
        navigator.clipboard?.writeText(text).then(() => {
          try { new window.bootstrap.Toast(document.getElementById('globalToastSuccess'))?.show(); } catch (_) { /* noop */ }
        }).catch(() => { });
      }
    });

    // Preview (imagen / documento)
    root.addEventListener('click', (e) => {
      const link = e.target.closest('[data-preview]');
      if (!link) return;
      e.preventDefault();
      const url = link.getAttribute('data-url');
      openPreviewUrl(url);
    });
  }

  // ---------- Mensajes flash ----------
  function initFlashTriggers() {
    const flashContainer = qs('#flash-messages');
    if (!flashContainer) return;

    const errorLicenciaId = flashContainer.dataset.errorLicenciaId;
    const modalCrearError = flashContainer.dataset.modalCrearError;
    const errorLicenciaDeleteId = flashContainer.dataset.errorLicenciaDeleteId;
    const errorLicenciaDeleteNombre = flashContainer.dataset.errorLicenciaDeleteNombre;

    const modalEditarEl = qs('#modalEditarLicencia');
    if (errorLicenciaId && modalEditarEl) {
      modalEditarEl.setAttribute('data-open-licencia-id', errorLicenciaId);
      try { window.bootstrap.Modal.getOrCreateInstance(modalEditarEl).show(); } catch (_) { /* noop */ }
    }

    const modalCrearEl = qs('#modalCrearLicencia');
    if (modalCrearError && modalCrearEl) {
      try { window.bootstrap.Modal.getOrCreateInstance(modalCrearEl).show(); } catch (_) { /* noop */ }
    }

    const modalEliminarEl = qs('#modalEliminarLicencia');
    if (errorLicenciaDeleteId && errorLicenciaDeleteNombre && modalEliminarEl) {
      modalEliminarEl.setAttribute('data-open-licencia-id', errorLicenciaDeleteId);
      modalEliminarEl.setAttribute('data-open-licencia-nombre', errorLicenciaDeleteNombre);
      try { window.bootstrap.Modal.getOrCreateInstance(modalEliminarEl).show(); } catch (_) { /* noop */ }
    }
  }

  function init() {
    wireListEvents();
    initModalCrear();
    initModalEditar();
    initModalAsignar();
    initModalEliminar();
    initModalDetalle();
    initFlashTriggers();

    // Limpieza defensiva de backdrops y clase modal-open para modales anidados
    document.addEventListener('hidden.bs.modal', function () {
      const anyOpen = document.querySelector('.modal.show');
      const body = document.body;
      const backs = Array.from(document.querySelectorAll('.modal-backdrop'));
      if (anyOpen) {
        body.classList.add('modal-open');
        if (backs.length > 1) backs.slice(1).forEach(b => { try { b.remove(); } catch (_) { } });
      } else {
        backs.forEach(b => { try { b.remove(); } catch (_) { } });
        body.classList.remove('modal-open');
        body.style.removeProperty('padding-right');
      }
    });

    document.addEventListener('shown.bs.modal', function () {
      document.body.classList.add('modal-open');
    });
  }

  document.addEventListener('DOMContentLoaded', init);

  // Exponer API mínima
  window.LicenciasUI = {
    fetchByUrl: fetchLicenciasByHref,
    buildHrefFromLocation,
    openPreview: openPreviewUrl
  };

})();