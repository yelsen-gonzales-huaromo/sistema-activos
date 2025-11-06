// Helper reutilizable para Dropzone con UI moderna y contenedor único
// Evita uso de `return` a nivel superior (causa Illegal return statement)
if (typeof window === 'undefined') { /* no-op in non-browser env */ }

// URL de respaldo same-origin para satisfacer el constructor de Dropzone
const DEFAULT_UPLOAD_URL = (function () {
  try { return (window.location && (window.location.pathname || '/')) || '/'; } catch (_) { return '/'; }
})();

// Inyecta estilos oscuros/transparentes una sola vez para previews
function injectModernStylesOnce() {
  try {
    const id = 'dz-modern-styles';
    if (document.getElementById(id)) return;
    const style = document.createElement('style');
    style.id = id;
      style.textContent = `
        .dropzone-modern { border: 1px dashed rgba(255,255,255,0.15); border-radius: .5rem; padding: .75rem; }
        .dropzone-modern .dz-image { background: transparent !important; background-image: none !important; border: 0 !important; min-height: 160px; display:flex; align-items:center; justify-content:center; }
        .dropzone-modern .dz-image img { max-width: 100%; max-height: 160px; object-fit: contain; background: transparent !important; box-shadow: none !important; }
        .dropzone-modern .dz-preview { display: flex; flex-direction: column; gap: .25rem; }
        .dropzone-modern .dz-image { order: 0; }
        .dropzone-modern .dz-details { position: static !important; order: 1; text-align: center; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; margin-top: .5rem; }
        .dropzone-modern .dz-details .dz-filename { display: block; font-size: .925rem; line-height: 1.2; margin-bottom: .15rem; }
        .dropzone-modern .dz-details .dz-filename span { display: block; max-width: 100%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
        .dropzone-modern .dz-details .dz-size { display: inline-block; font-size: .8rem; opacity: .85; }
        .dropzone-modern .dz-progress { order: 2; margin-top: .5rem; height: 6px; }
        .dropzone-modern .dz-remove { order: 3; margin-top: .5rem; align-self: center; }
        .dropzone-modern .dz-file-preview { background-color: rgba(255,255,255,0.05); border-radius: .5rem; }
        .dropzone-modern .dz-details { color: var(--bs-secondary-color, #8b8b8b); }
        .dropzone-modern .dz-file-icon { display:flex; align-items:center; justify-content:center; height: 100%; font-size: 46px; color: var(--bs-secondary-color, #8b8b8b); }
        .dropzone-modern .dz-remove { margin-top: .5rem; }
        .dropzone-modern .dz-previews-grid { display:grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 12px; }
      `;
    document.head.appendChild(style);
  } catch (_) { /* noop */ }
}

// Obtiene encabezados CSRF desde <meta> globales o desde el formulario más cercano
function getCsrfHeaders(fromContainer) {
  const headers = {};
  try {
    const metaToken = document.querySelector('meta[name="_csrf"]');
    const metaHeader = document.querySelector('meta[name="_csrf_header"]');
    const token = metaToken?.content || '';
    const headerName = metaHeader?.content || 'X-CSRF-TOKEN';
    if (token) headers[headerName] = token;
  } catch (_) { /* noop */ }

  // Fallback: buscar input hidden del formulario dentro del contenedor/modal
  if (!Object.keys(headers).length && fromContainer) {
    try {
      const nearestForm = fromContainer.closest('form') || document.getElementById('formCrearLicencia');
      const hiddenCsrf = nearestForm?.querySelector('input[type="hidden"][name="_csrf"], input[name="_csrf"]');
      const val = hiddenCsrf?.value || '';
      if (val) headers['X-CSRF-TOKEN'] = val;
    } catch (_) { /* noop */ }
  }

  // Fallback adicional: cookie XSRF-TOKEN (si se usa CookieCsrfTokenRepository)
  if (!Object.keys(headers).length) {
    try {
      const m = document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
      if (m && m[1]) headers['X-CSRF-TOKEN'] = decodeURIComponent(m[1]);
    } catch (_) { /* noop */ }
  }

  return headers;
}

const DZNS = {
  waitForDropzone(timeout = 4000) {
    return new Promise((resolve) => {
      const start = Date.now();
      (function check() {
        if (typeof window.Dropzone !== 'undefined') return resolve(true);
        if (Date.now() - start > timeout) return resolve(false);
        setTimeout(check, 50);
      })();
    });
  },

  // Contenedor moderno (panel blanco, mensaje e interfaz de previews)
  buildModernContainer(inputEl) {
    injectModernStylesOnce();
    const dzContainer = document.createElement('div');
    dzContainer.className = 'dropzone dropzone-modern dz-clickable';
    dzContainer.id = `dz-${inputEl.name}-${Math.random().toString(36).slice(2)}`;
    dzContainer.innerHTML = `
        <div class="dz-message">
          <div class="d-flex align-items-center gap-2">
            <i class="ti ti-cloud-upload"></i>
            <span>Arrastra y suelta o haz clic para seleccionar</span>
          </div>
          <small class="text-secondary">Máx 10MB · Imágenes y documentos comunes</small>
        </div>
        <div class="dz-previews dz-previews-grid"></div>
      `;
    // Ocultamos el input textual que guarda la ruta/nombre
    inputEl.style.display = 'none';
    inputEl.insertAdjacentElement('beforebegin', dzContainer);
    return dzContainer;
  },

  // Inicializa una zona moderna para un input de texto (rutaDocumento/rutaImagen)
  createModernZone(inputEl, opts) {
    if (!inputEl) return null;
    if (inputEl.dataset.dzInitialized === 'true') return null; // Evita duplicados
    inputEl.dataset.dzInitialized = 'true';

    const dzContainer = DZNS.buildModernContainer(inputEl);

    const uploadUrl = (opts && opts.url) || inputEl.dataset.uploadUrl || '';

    function isSameOrigin(url) {
      if (!url) return false;
      try { const u = new URL(url, window.location.origin); return u.origin === window.location.origin; } catch (_) { return false; }
    }
    const hasRealUpload = isSameOrigin(uploadUrl);

    const config = Object.assign({
      url: uploadUrl || DEFAULT_UPLOAD_URL,
      maxFiles: 1,
      maxFilesize: opts?.maxFilesize || 10,
      // Usa prioridad: opción explícita > atributo del input > indefinido
      acceptedFiles: (opts?.acceptedFiles || inputEl.dataset.acceptedFiles || undefined),
      addRemoveLinks: false,
      autoProcessQueue: hasRealUpload,
      previewsContainer: dzContainer.querySelector('.dz-previews'),
      thumbnailWidth: 512,
      thumbnailHeight: 512,
      thumbnailMethod: 'contain',
      dictRemoveFile: 'Quitar',
      dictCancelUpload: 'Cancelar subida',
      dictUploadCanceled: 'Subida cancelada',
      dictDefaultMessage: 'Arrastra archivos aquí para subir',
      previewTemplate: `
          <div class="dz-file-preview dz-preview">
            <div class="dz-image"><img data-dz-thumbnail /></div>
            <div class="dz-details">
              <div class="dz-filename"><span data-dz-name></span></div>
              <div class="dz-size"><span data-dz-size></span></div>
            </div>
            <div class="dz-progress"><span class="dz-upload" data-dz-uploadprogress></span></div>
            <a class="dz-remove" href="javascript:void(0)" data-dz-remove>Quitar</a>
            <div class="dz-error-message"><span data-dz-errormessage></span></div>
          </div>`
    }, opts || {});

    // Adjuntar encabezados CSRF si están disponibles
    try {
      const csrfHeaders = getCsrfHeaders(dzContainer);
      if (Object.keys(csrfHeaders).length) {
        config.headers = Object.assign({}, config.headers || {}, csrfHeaders);
      }
    } catch (_) { /* noop */ }

    // Evitar pasar previewTemplate undefined: Dropzone aplica .replace sobre este valor
    if (config.previewTemplate == null) delete config.previewTemplate;

    const dz = new Dropzone(dzContainer, config);

    function openPreview(url) {
      if (!url) return;
      try {
        if (window.LicenciasUI && typeof window.LicenciasUI.openPreview === 'function') {
          window.LicenciasUI.openPreview(url);
        } else {
          window.open(url, '_blank');
        }
      } catch (_) { window.open(url, '_blank'); }
    }

    function attachViewButton(file) {
      try {
        const previewEl = file?.previewElement;
        if (!previewEl || previewEl.querySelector('.dz-view-btn')) return;
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'btn btn-outline-secondary btn-sm dz-view-btn';
        btn.textContent = 'Ver';
        btn.addEventListener('click', (ev) => {
          ev.preventDefault();
          const current = (inputEl.value || '').trim();
          const guess = current || (file?.dataURL || '');
          openPreview(guess);
        });
        // Insertar antes del botón Quitar
        const removeBtn = previewEl.querySelector('[data-dz-remove]');
        if (removeBtn && removeBtn.parentNode) removeBtn.parentNode.insertBefore(btn, removeBtn);
        else previewEl.appendChild(btn);
      } catch (_) { /* noop */ }
    }

    const setValue = (val) => { inputEl.value = val || ''; };

    // Oculta la barra de progreso al completar
    function hideProgress(file) {
      try {
        const el = file?.previewElement?.querySelector('.dz-progress');
        if (el) el.style.display = 'none';
      } catch (_) { /* noop */ }
    }

    // Ícono grande para PDF (si no hay miniatura)
    function ensurePdfIconIfNeeded(file) {
      try {
        const isPDF = /pdf$/i.test(file.type) || /\.pdf$/i.test(file.name || '');
        if (!isPDF) return;
        const previewEl = file?.previewElement;
        if (!previewEl) return;
        const imgEl = previewEl.querySelector('img[data-dz-thumbnail]');
        const imageWrap = previewEl.querySelector('.dz-image');
        if (imgEl) imgEl.remove();
        if (imageWrap) {
          imageWrap.innerHTML = '<div class="dz-file-icon" aria-hidden="true"><i class="ti ti-file-type-pdf"></i></div>';
        }
        previewEl.classList.add('dz-is-pdf');
      } catch (_) { /* noop */ }
    }

    // Determina si es imagen
    function isImageFile(file) {
      try { return /^image\//i.test(file?.type || '') || /\.(png|jpe?g|gif|webp|bmp)$/i.test(file?.name || ''); } catch (_) { return false; }
    }

    // Clic en miniatura: abre vista para no-imagen
    function attachPreviewClick(file) {
      try {
        const previewEl = file?.previewElement;
        const imageWrap = previewEl?.querySelector('.dz-image');
        if (!previewEl || !imageWrap) return;
        const clickable = !isImageFile(file);
        imageWrap.style.cursor = clickable ? 'pointer' : 'default';
        imageWrap.onclick = null;
        if (clickable) {
          imageWrap.onclick = (ev) => {
            ev.preventDefault();
            const current = (inputEl.value || '').trim();
            const guess = current || (file?.dataURL || '');
            if (guess) {
              openPreview(guess);
            }
          };
        }
      } catch (_) { /* noop */ }
    }

    // Fijar ícono grande para PDF incluso si Dropzone no genera miniatura
    function ensurePdfIconIfNeeded(file) {
      try {
        const isPDF = /pdf$/i.test(file.type) || /\.pdf$/i.test(file.name || '');
        if (!isPDF) return;
        const previewEl = file?.previewElement;
        if (!previewEl) return;
        const imgEl = previewEl.querySelector('img[data-dz-thumbnail]');
        const imageWrap = previewEl.querySelector('.dz-image');
        if (imgEl) imgEl.remove();
        if (imageWrap) {
          imageWrap.innerHTML = '<div class="dz-file-icon" aria-hidden="true"><i class="ti ti-file-type-pdf"></i></div>';
        }
        previewEl.classList.add('dz-is-pdf');
      } catch (_) { /* noop */ }
    }

    dz.on('addedfile', (file) => {
      // Mostrar estado iniciado en el contenedor moderno
      dzContainer.classList.add('dz-started');
      if (!hasRealUpload) {
        setValue(file?.name || '');
        // Simular progreso local cuando no hay backend real
        try {
          let p = 0;
          const step = () => {
            p = Math.min(p + 15, 100);
            dz.emit('uploadprogress', file, p, p);
            if (p >= 100) {
              dz.emit('success', file, { storedPath: file?.name || '' });
              dz.emit('complete', file);
            } else {
              setTimeout(step, 120);
            }
          };
          setTimeout(step, 120);
        } catch (_) { /* noop */ }
      }

      // Mejoras de botón Quitar
      try {
        const removeBtn = file?.previewElement?.querySelector('[data-dz-remove]');
        if (removeBtn) removeBtn.classList.add('btn', 'btn-outline-danger', 'btn-sm');
      } catch (_) { }

      // Asegurar vista de PDF sin miniatura con ícono grande
      ensurePdfIconIfNeeded(file);

      // Vista por clic en miniatura (solo documentos)
      ensurePdfIconIfNeeded(file);
      attachPreviewClick(file);
    });

    // Visual para PDF: ícono en lugar de miniatura vacía
    dz.on('thumbnail', (file, dataUrl) => {
      const isPDF = /pdf$/i.test(file.type) || /\.pdf$/i.test(file.name);
      if (!isPDF) return;
      const previewEl = file.previewElement;
      if (!previewEl) return;
      const imgEl = previewEl.querySelector('img[data-dz-thumbnail]');
      const imageWrap = previewEl.querySelector('.dz-image');
      if (imgEl) imgEl.remove();
      if (imageWrap) {
        imageWrap.innerHTML = '<div class="dz-file-icon" aria-hidden="true"><i class="ti ti-file-type-pdf"></i></div>';
      }
      previewEl.classList.add('dz-is-pdf');
    });

    dz.on('success', (file, response) => {
      try {
        let path = '';
        if (typeof response === 'string') {
          // Algunos servidores devuelven string JSON; intentamos parsear
          try { const parsed = JSON.parse(response); response = parsed; } catch (_) { }
        }
        if (response && typeof response === 'object') {
          path = response.path || response.url || response.storedPath || '';
          // Compatibilidad con httpbin.org
          if (!path && response.files && typeof response.files === 'object') {
            path = response.files.file || '';
          }
        }
        setValue(path || (file?.name || ''));
        // Actualizar vista al tener URL definitivo
        ensurePdfIconIfNeeded(file);
        attachPreviewClick(file);
        hideProgress(file);
      } catch (_) { setValue(file?.name || ''); }
    });

    dz.on('complete', (file) => { hideProgress(file); });

    dz.on('removedfile', () => {
      setValue('');
      if (dz.files.length === 0) dzContainer.classList.remove('dz-started');
    });

    return dz;
  },

  // Inicialización: detecta inputs de ruta y los convierte en zonas modernas
  initUploadInputs(container, options) {
    if (!container) return;
    const imagenInput = container.querySelector('input[name="rutaImagen"]');
    const docInput = container.querySelector('input[name="rutaDocumento"]');
    if (!imagenInput && !docInput) return;

    if (typeof window.Dropzone !== 'undefined') { window.Dropzone.autoDiscover = false; }

    DZNS.waitForDropzone(3000).then(function (ok) {
      if (!ok) { console.warn('Dropzone no cargado. Saltando inicialización.'); return; }
      const dzImg = imagenInput ? DZNS.createModernZone(imagenInput, Object.assign({ acceptedFiles: 'image/*' }, options?.imagen)) : null;
      const dzDoc = docInput ? DZNS.createModernZone(docInput, Object.assign({ acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }, options?.documento)) : null;

      // Precarga de valores existentes en edición: muestra preview si hay ruta guardada
      function guessTypeFromUrl(url) {
        try {
          const lower = url.split('?')[0].toLowerCase();
          if (lower.endsWith('.pdf')) return 'application/pdf';
          if (/(\.png|\.jpg|\.jpeg|\.gif|\.webp|\.bmp)$/.test(lower)) return 'image/*';
          return '';
        } catch (_) { return ''; }
      }
      function preload(dz, input) {
        if (!dz || !input) return;
        // Fallback robusto: algunos contenidos inyectados pueden tener el atributo pero no la propiedad en el primer tick
        const existing = ((input.value || input.getAttribute('value') || '').trim());
        if (!existing) return;
        try {
          const name = existing.split('/').pop() || 'archivo';
          const mock = { name, size: 12345, type: guessTypeFromUrl(existing) };
          dz.emit('addedfile', mock);
          dz.files.push(mock);
          const dzContainerEl = dz.element; // contenedor raíz de la instancia
          if (dzContainerEl) dzContainerEl.classList.add('dz-started');
          const previewEl = mock.previewElement;
          if (previewEl) {
            const isPDF = /pdf$/i.test(mock.type) || /\.pdf$/i.test(name);
            const imgEl = previewEl.querySelector('img[data-dz-thumbnail]');
            const imageWrap = previewEl.querySelector('.dz-image');
            if (isPDF) {
              if (imgEl) imgEl.remove();
              if (imageWrap) {
                imageWrap.innerHTML = '<div class="dz-file-icon" aria-hidden="true"><i class="ti ti-file-type-pdf"></i></div>';
              }
              previewEl.classList.add('dz-is-pdf');
            } else if (imgEl) {
              imgEl.src = existing;
            }
          }
          // Marca como completo para que se habilite el botón Quitar
          dz.emit('success', mock, { url: existing });
          dz.emit('complete', mock);
          ensurePdfIconIfNeeded(mock);
          attachPreviewClick(mock);
          hideProgress(mock);
        } catch (e) { /* no-op: si falla la precarga, continuamos sin preview */ }
      }
      preload(dzImg, imagenInput);
      preload(dzDoc, docInput);
    });
  }
};

window.DropzoneHelper = DZNS;