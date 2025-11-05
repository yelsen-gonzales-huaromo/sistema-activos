// Helper reutilizable para Dropzone con UI moderna y contenedor único
(function () {
  if (typeof window === 'undefined') return;

  // URL de respaldo same-origin para satisfacer el constructor de Dropzone
  const DEFAULT_UPLOAD_URL = (function(){
    try { return (window.location && (window.location.pathname || '/')) || '/'; } catch(_) { return '/'; }
  })();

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
        acceptedFiles: opts?.acceptedFiles,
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

      // Evitar pasar previewTemplate undefined: Dropzone aplica .replace sobre este valor
      if (config.previewTemplate == null) delete config.previewTemplate;

      const dz = new Dropzone(dzContainer, config);

      const setValue = (val) => { inputEl.value = val || ''; };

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
        } catch (_) { setValue(file?.name || ''); }
      });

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
        if (imagenInput) DZNS.createModernZone(imagenInput, Object.assign({ acceptedFiles: 'image/*' }, options?.imagen));
        if (docInput) DZNS.createModernZone(docInput, Object.assign({ acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }, options?.documento));
      });
    }
  };

  window.DropzoneHelper = DZNS;
})();