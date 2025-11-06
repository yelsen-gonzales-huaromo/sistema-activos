// Inicialización reutilizable de Dropzone para modales de Licencias (crear/editar)
// Evita return a nivel superior (Illegal return statement)
if (typeof window === 'undefined') { /* no-op in non-browser env */ }

function initForModal(modalId) {
  const modalEl = document.getElementById(modalId);
  if (!modalEl) return;

  const onShow = function () {
    if (!window.DropzoneHelper || typeof window.DropzoneHelper.initUploadInputs !== 'function') {
      console.warn('DropzoneHelper no está disponible.');
      return;
    }

    window.DropzoneHelper.initUploadInputs(modalEl, {
      documento: { acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }
    });
  };
  modalEl.addEventListener('show.bs.modal', onShow, { once: true });
}

document.addEventListener('DOMContentLoaded', function () {
  initForModal('modalCrearLicencia');
  initForModal('modalEditarLicencia');
});