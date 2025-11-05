// Inicialización reutilizable de Dropzone para modales de Licencias (crear/editar)
(function () {
  if (typeof window === 'undefined') return;

  function initForModal(modalId) {
    const modalEl = document.getElementById(modalId);
    if (!modalEl) return;

    const onShow = function () {
      if (!window.DropzoneHelper || typeof window.DropzoneHelper.initUploadInputs !== 'function') {
        console.warn('DropzoneHelper no está disponible.');
        return;
      }

      window.DropzoneHelper.initUploadInputs(modalEl, {
        imagen: { acceptedFiles: 'image/*' },
        documento: { acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }
      });
    };
    modalEl.addEventListener('show.bs.modal', onShow, { once: true });
  }
  
  document.addEventListener('DOMContentLoaded', function () {
    initForModal('modalCrearLicencia');
    initForModal('modalEditarLicencia');
  });
})();