// Utilidades para mejorar Dropzone sin auto-inicializaciones globales
(function () {
  if (typeof window === 'undefined') return;
  if (typeof Dropzone !== 'undefined') {
    Dropzone.autoDiscover = false;
  }

  // Helpers públicos para aplicar pequeñas mejoras visuales
  window.ModernDropzone = {
    enhanceRemoveLink(previewEl) {
      try {
        const removeBtn = previewEl?.querySelector?.('[data-dz-remove]');
        if (removeBtn) {
          removeBtn.classList.add('btn', 'btn-outline-danger', 'btn-sm');
        }
      } catch (_) { /* noop */ }
    },
    wireBasicLogging(dz) {
      if (!dz) return;
      dz.on('addedfile', (file) => { /* console.log('Añadido:', file.name); */ });
      dz.on('removedfile', (file) => { /* console.log('Quitado:', file?.name); */ });
      dz.on('success', (file) => { /* console.log('Subido:', file?.name); */ });
    }
  };
})();
