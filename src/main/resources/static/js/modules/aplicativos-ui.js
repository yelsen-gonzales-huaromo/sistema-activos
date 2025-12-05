(() => {
    'use strict';

    if (window.__AplicativosUIInitialized) return;
    window.__AplicativosUIInitialized = true;

    const qs = (sel, root = document) => root.querySelector(sel);
    const qsa = (sel, root = document) => Array.from(root.querySelectorAll(sel));

    const state = {
        listController: null,
        debounceTimer: null
    };

    if (typeof window.reinitializeChoices !== 'function') {
        window.reinitializeChoices = function () { /* noop */ };
    }

    const PAGE_SIZE_STORAGE_PREFIX = 'pageSize:';
    function getPageKey() { return window.location.pathname; }
    function getPreferredPageSize() {
        const v = localStorage.getItem(PAGE_SIZE_STORAGE_PREFIX + getPageKey());
        const n = parseInt(v, 10);
        return isNaN(n) ? null : n;
    }
    function setPreferredPageSize(size) {
        const n = parseInt(size, 10);
        if (!isNaN(n) && n > 0) localStorage.setItem(PAGE_SIZE_STORAGE_PREFIX + getPageKey(), String(n));
    }

    function sanitizeUrlForHistory(href) {
        const url = new URL(href, window.location.origin);
        url.searchParams.delete('fragment');
        return url.href;
    }

    function toFragmentUrl(href) {
        const u = new URL(href, window.location.origin);
        u.searchParams.set('fragment', 'true');
        return u.pathname + '?' + u.searchParams.toString();
    }

    function inertOnHide(modalEl) {
        if (!modalEl) return;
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

    function buildHref(overrides = {}) {
        const u = new URL(window.location.href);
        if (!u.pathname.endsWith('/software/aplicativos')) u.pathname = '/software/aplicativos';
        const searchInput = qs('#searchInputAplicativos');
        const selectTipo = qs('#tipoAplicativoSelect');
        const selectEstado = qs('#estadoAplicativoSelect');

        const q = overrides.query !== undefined ? overrides.query : (searchInput ? searchInput.value : '');
        const tipo = overrides.tipo !== undefined ? overrides.tipo : (selectTipo ? selectTipo.value : '');
        const estado = overrides.estado !== undefined ? overrides.estado : (selectEstado ? selectEstado.value : '');
        const page = overrides.page !== undefined ? overrides.page : 0;
        let size = overrides.size !== undefined ? overrides.size : (getPreferredPageSize() || (window.APP_CONFIG?.pagination?.defaultSize || 10));

        if ((q || '').trim()) u.searchParams.set('query', (q || '').trim()); else u.searchParams.delete('query');
        if ((estado || '').trim() && estado !== 'todos') u.searchParams.set('estado', estado); else u.searchParams.delete('estado');
        if ((tipo || '').trim() && tipo !== 'todos') u.searchParams.set('tipo', tipo); else u.searchParams.delete('tipo');
        u.searchParams.set('page', String(page));
        u.searchParams.set('size', String(size));
        return u.href;
    }

    function fetchAplicativos(href) {
        const listContainer = qs('#aplicativo-list-container');
        if (!listContainer) return;
        if (state.listController) state.listController.abort();
        state.listController = new AbortController();

        listContainer.classList.add('loading');
        const url = new URL(href, window.location.origin);
        url.searchParams.set('fragment', 'true');

        fetch(url.href, {
            signal: state.listController.signal,
            headers: { 'X-Requested-With': 'XMLHttpRequest' }
        })
            .then(res => { if (!res.ok) throw new Error('Respuesta no OK'); return res.text(); })
            .then(html => {
                listContainer.innerHTML = html;
                if (window.reinitializeChoices) window.reinitializeChoices(listContainer);
                const tooltipEls = listContainer.querySelectorAll('[data-tooltip="true"]');
                [...tooltipEls].forEach(el => new bootstrap.Tooltip(el));
                history.pushState(null, '', sanitizeUrlForHistory(href));
            })
            .catch(e => {
                if (e.name !== 'AbortError') {
                    console.error('Error al cargar aplicativos:', e);
                    listContainer.innerHTML = '<div class="alert alert-danger">Error al cargar los aplicativos. Recarga la página.</div>';
                }
            })
            .finally(() => listContainer.classList.remove('loading'));
    }

    function wireListEvents() {
        const wrapper = qs('#aplicativo-content-wrapper');
        if (!wrapper) return;

        const searchInput = qs('#searchInputAplicativos', wrapper);
        const selectTipo = qs('#tipoAplicativoSelect', wrapper);
        const selectEstado = qs('#estadoAplicativoSelect', wrapper);

        searchInput?.addEventListener('input', () => {
            clearTimeout(state.debounceTimer);
            state.debounceTimer = setTimeout(() => {
                const href = buildHref({ query: searchInput.value, page: 0 });
                fetchAplicativos(href);
            }, 350);
        });

        [selectEstado, selectTipo].forEach(sel => sel?.addEventListener('change', (e) => {
            const isTipo = e.target.id === 'tipoAplicativoSelect';
            const override = { page: 0 };
            override[isTipo ? 'tipo' : 'estado'] = e.target.value;
            const href = buildHref(override);
            fetchAplicativos(href);
        }));

        const listContainer = qs('#aplicativo-list-container', wrapper);
        listContainer?.addEventListener('click', e => {
            const pageLink = e.target.closest('a.page-link');
            if (pageLink && !pageLink.closest('.disabled')) {
                e.preventDefault();
                fetchAplicativos(pageLink.href);
                return;
            }

            const editBtn = e.target.closest('button.btn-edit-aplicativo[data-id]');
            if (editBtn) {
                e.preventDefault();
                const id = editBtn.dataset.id;
                const modalEl = qs('#modalEditarAplicativo');
                const contentEl = qs('#editar-aplicativo-contenido', modalEl);
                if (!id || !modalEl || !contentEl) return;
                contentEl.innerHTML = '<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>';
                fetch(`/software/aplicativos/editar/${id}`, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                    .then(resp => { if (!resp.ok) throw new Error('Error HTTP ' + resp.status); return resp.text(); })
                    .then(html => {
                        contentEl.innerHTML = html;
                        if (window.AplicativoForm?.initEditar) window.AplicativoForm.initEditar(modalEl);
                        const m = bootstrap.Modal.getOrCreateInstance(modalEl);
                        m.show();
                    })
                    .catch(err => {
                        console.error('Error al cargar formulario de edición:', err);
                        contentEl.innerHTML = '<div class="alert alert-danger">No se pudo cargar el formulario de edición.</div>';
                    });
            }

            const deleteBtn = e.target.closest('button.btn-delete-aplicativo[data-id]');
            if (deleteBtn) {
                const id = deleteBtn.dataset.id;
                const nombre = deleteBtn.dataset.nombre || '';
                const form = qs('#formEliminarAplicativo');
                if (!form) return;
                if (form) form.action = `/software/aplicativos/delete/${id}`;
                if (qs('#nombreAplicativoEliminar')) qs('#nombreAplicativoEliminar').textContent = nombre;
            }

            const changeStateBtn = e.target.closest('button.btn-change-state-aplicativo[data-id]');
            if (changeStateBtn) {
                const id = changeStateBtn.dataset.id;
                const nombre = changeStateBtn.dataset.nombre || '';
                const estadoActual = changeStateBtn.dataset.estado || '';

                const modal = qs('#modalCambiarEstadoAplicativo');
                if (!modal) return;

                const form = qs('#formCambiarEstadoAplicativo', modal);
                const header = qs('#cambiarEstadoHeader', modal);
                const icon = qs('#cambiarEstadoIcon', modal);
                const title = qs('#cambiarEstadoAplicativoLabel', modal);
                const subtitle = qs('#cambiarEstadoSubtitulo', modal);
                const message = qs('#cambiarEstadoMensaje', modal);
                const btnConfirmar = qs('#btnConfirmarCambioEstado', modal);
                const observacion = qs('#observacionCambio', modal);

                form.action = `/software/aplicativos/cambiar-estado/${id}`;
                if (observacion) observacion.value = '';

                if (estadoActual === 'INACTIVO') {
                    // Configurar para ACTIVAR
                    header.className = 'modal-header bg-success text-white position-relative modal-shape-header';
                    icon.className = 'ti ti-player-play fs-2';
                    title.textContent = 'Activar Aplicativo';
                    subtitle.textContent = `Confirma la activación de ${nombre}.`;
                    message.innerHTML = `Vas a reactivar el aplicativo <strong class="text-success-emphasis">${nombre}</strong>. Pasará a estado <span class="badge bg-success-subtle text-success-emphasis">ACTIVO</span>.`;
                    btnConfirmar.className = 'btn btn-success';
                    btnConfirmar.innerHTML = `<i class="ti ti-check me-1"></i> Activar Aplicativo`;
                } else {
                    // Configurar para DESACTIVAR
                    header.className = 'modal-header bg-warning text-dark position-relative modal-shape-header';
                    icon.className = 'ti ti-player-pause fs-2';
                    title.textContent = 'Desactivar Aplicativo';
                    subtitle.textContent = `Confirma la desactivación de ${nombre}.`;
                    message.innerHTML = `Estás a punto de desactivar el aplicativo <strong class="text-warning-emphasis">${nombre}</strong>. Pasará a estado <span class="badge bg-danger-subtle text-danger-emphasis">INACTIVO</span>.`;
                    btnConfirmar.className = 'btn btn-danger';
                    btnConfirmar.innerHTML = `<i class="ti ti-archive me-1"></i> Confirmar Desactivación`;
                }
                bootstrap.Modal.getOrCreateInstance(modal).show();
            }

            const reportarMantBtn = e.target.closest('button.dropdown-item[data-bs-target="#modalReportarMantenimientoAplicativo"][data-id]');
            if (reportarMantBtn) {
                const id = reportarMantBtn.dataset.id;
                const nombre = reportarMantBtn.dataset.aplicativoNombre || '';
                const version = reportarMantBtn.dataset.aplicativoVersion || '';
                const tipo = reportarMantBtn.dataset.aplicativoTipo || '';
                const url = reportarMantBtn.dataset.aplicativoUrl || '';
                const estado = reportarMantBtn.dataset.aplicativoEstado || '';

                const modal = qs('#modalReportarMantenimientoAplicativo');
                if (!modal) return;

                const form = qs('#formReportarMantenimientoAplicativo', modal);
                const idInput = qs('#reportIdAplicativo', modal);
                const nombreEl = qs('#reportAplicativoNombre', modal);
                const versionEl = qs('#reportAplicativoVersion', modal);
                const tipoEl = qs('#reportAplicativoTipo', modal);
                const urlEl = qs('#reportAplicativoUrl', modal);
                const estadoEl = qs('#reportAplicativoEstado', modal);
                const selectTipoMant = qs('#reportTipoApp', modal);
                const fechaEl = qs('#reportFechaApp', modal);
                const motivoEl = qs('#reportMotivoApp', modal);
                const countEl = qs('#reportMotivoAppCount', modal);
                const entornoEl = qs('#reportEntornoApp', modal);
                const severidadEl = qs('#reportSeveridadApp', modal);
                const urlAfectadaEl = qs('#reportUrlAfectadaApp', modal);
                const moduloEl = qs('#reportModuloApp', modal);
                const navegadorEl = qs('#reportNavegadorApp', modal);
                const soEl = qs('#reportSOApp', modal);
                const pasosEl = qs('#reportPasosApp', modal);
                const pasosCountEl = qs('#reportPasosAppCount', modal);

                if (idInput) idInput.value = id;
                if (nombreEl) nombreEl.textContent = nombre;
                if (versionEl) versionEl.textContent = version;
                if (tipoEl) tipoEl.textContent = tipo;
                if (urlEl) {
                    urlEl.textContent = url || '';
                    if (url) urlEl.href = url; else urlEl.removeAttribute('href');
                }
                if (estadoEl) estadoEl.textContent = estado ? `Estado · ${estado}` : '';
                if (selectTipoMant) { try { selectTipoMant.value = ''; if (selectTipoMant.choices) selectTipoMant.choices.setChoiceByValue(''); } catch(_){} }
                if (fechaEl) fechaEl.value = '';
                if (motivoEl) motivoEl.value = '';
                if (countEl) countEl.textContent = '0';
                if (entornoEl) { try { entornoEl.value = ''; if (entornoEl.choices) entornoEl.choices.setChoiceByValue(''); } catch(_){} }
                if (severidadEl) { try { severidadEl.value = ''; if (severidadEl.choices) severidadEl.choices.setChoiceByValue(''); } catch(_){} }
                if (urlAfectadaEl) urlAfectadaEl.value = '';
                if (moduloEl) moduloEl.value = '';
                if (navegadorEl) navegadorEl.value = '';
                if (soEl) soEl.value = '';
                if (pasosEl) pasosEl.value = '';
                if (pasosCountEl) pasosCountEl.textContent = '0';

                try { bootstrap.Modal.getOrCreateInstance(modal).show(); } catch(_) { /* noop */ }
            }
        });

        listContainer?.addEventListener('change', e => {
            if (e.target.id === 'pageSizeSelect') {
                const newSize = parseInt(e.target.value, 10);
                if (!isNaN(newSize) && newSize > 0) {
                    setPreferredPageSize(newSize);
                    const href = buildHref({ size: newSize, page: 0 });
                    fetchAplicativos(href);
                }
            }
        });
    }

    function init() {
        wireListEvents();

        const modalDetalleEl = qs('#modalDetalleAplicativo');
        if (modalDetalleEl) {
            inertOnHide(modalDetalleEl);
            modalDetalleEl.addEventListener('show.bs.modal', function (event) {
                modalDetalleEl.removeAttribute('inert');
                const button = event.relatedTarget;
                const id = button?.getAttribute('data-id') || button?.dataset?.id || modalDetalleEl.getAttribute('data-open-aplicativo-id');
                const cont = qs('#detalle-aplicativo-contenido', modalDetalleEl);
                if (!id || !cont) return;
                cont.innerHTML = '<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>';
                const url = `/software/aplicativos/detalle/${id}`;
                fetch(url, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                    .then(async (response) => {
                        if (!response.ok) { const serverText = await response.text(); throw new Error(serverText || ('Error ' + response.status)); }
                        return response.text();
                    })
                    .then(html => {
                        cont.innerHTML = html;
                        try { if (window.initPreviewer) window.initPreviewer(modalDetalleEl, 'aplicativo'); } catch (_) { /* noop */ }
                    })
                    .catch(error => {
                        console.error('Error al cargar detalle de aplicativo:', error);
                        cont.innerHTML = '<div class="alert alert-danger">No se pudo cargar el detalle del aplicativo.</div>';
                    });
            });
        }

        const modalCrearEl = qs('#modalCrearAplicativo');
        if (modalCrearEl) {
            qs('#btnOpenCrearAplicativo')?.addEventListener('click', () => {
                bootstrap.Modal.getOrCreateInstance(modalCrearEl).show();
            });
            modalCrearEl.addEventListener('show.bs.modal', function () {
                if (window.AplicativoForm?.initCrear) {
                    window.AplicativoForm.initCrear(modalCrearEl);
                }
            });
        }

        const modalEditarEl = qs('#modalEditarAplicativo');
        if (modalEditarEl) {
            inertOnHide(modalEditarEl);
            // Asegurar render correcto de selects y dropzones al finalizar la animación
            modalEditarEl.addEventListener('shown.bs.modal', function () {
                try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(modalEditarEl); } catch (_) { /* noop */ }
                try { if (window.DropzoneHelper?.initUploadInputs) window.DropzoneHelper.initUploadInputs(modalEditarEl); } catch (_) { /* noop */ }
            });
        }
        const modalEliminarEl = qs('#modalEliminarAplicativo');
        if (modalEliminarEl) {
            inertOnHide(modalEliminarEl);
        }

        const modalReportarMantEl = qs('#modalReportarMantenimientoAplicativo');
        if (modalReportarMantEl) {
            inertOnHide(modalReportarMantEl);
            const btnSubmit = qs('#btnReportarMantAppSubmit', modalReportarMantEl);
            const form = qs('#formReportarMantenimientoAplicativo', modalReportarMantEl);
            const motivoEl = qs('#reportMotivoApp', modalReportarMantEl);
            const countEl = qs('#reportMotivoAppCount', modalReportarMantEl);
            const pasosEl = qs('#reportPasosApp', modalReportarMantEl);
            const pasosCountEl = qs('#reportPasosAppCount', modalReportarMantEl);
            motivoEl?.addEventListener('input', function(){ if(countEl) countEl.textContent = String((motivoEl.value||'').length); });
            pasosEl?.addEventListener('input', function(){ if(pasosCountEl) pasosCountEl.textContent = String((pasosEl.value||'').length); });
            try { if (window.DropzoneHelper?.initUploadInputs) window.DropzoneHelper.initUploadInputs(modalReportarMantEl); } catch (_) { /* noop */ }
            btnSubmit?.addEventListener('click', function(){
                if (!form) return;
                if (!form.checkValidity()) { form.reportValidity(); return; }
                const m = bootstrap.Modal.getOrCreateInstance(modalReportarMantEl);
                m.hide();
            });
        }

        // Manejo de apertura de modales desde flash attributes
        const flashContainer = qs('#flash-messages');
        if (flashContainer) {
            if (flashContainer.dataset.modalCrearError) {
                const modal = qs('#modalCrearAplicativo');
                if (modal) bootstrap.Modal.getOrCreateInstance(modal).show();
            }
            const errorId = flashContainer.dataset.errorAplicativoId;
            if (errorId) {
                const modal = qs('#modalEditarAplicativo');
                if (modal) {
                    const contentEl = qs('#editar-aplicativo-contenido', modal);
                    fetch(`/software/aplicativos/editar/${errorId}`, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                        .then(r => r.ok ? r.text() : Promise.reject('Error'))
                        .then(html => {
                            contentEl.innerHTML = html;
                            if (window.AplicativoForm?.initEditar) window.AplicativoForm.initEditar(modal);
                            bootstrap.Modal.getOrCreateInstance(modal).show();
                        });
                }
            }
            const deleteErrorId = flashContainer.dataset.errorAplicativoDeleteId;
            if (deleteErrorId) {
                const modal = qs('#modalEliminarAplicativo');
                if (modal) {
                    const form = qs('#formEliminarAplicativo', modal);
                    const nameEl = qs('#nombreAplicativoEliminar', modal);
                    if (!form || !nameEl) return;
                    form.action = `/software/aplicativos/delete/${deleteErrorId}`;
                    nameEl.textContent = flashContainer.dataset.errorAplicativoDeleteNombre || `ID ${deleteErrorId}`;
                    bootstrap.Modal.getOrCreateInstance(modal).show();
                }
            }
        }
    }

    document.addEventListener('DOMContentLoaded', init);

    (function applyStoredSizeOnLoad() {
        try {
            const controls = document.querySelector('.pagination-controls');
            const stored = getPreferredPageSize();
            const currentStr = controls?.dataset?.currentSize;
            const current = currentStr ? parseInt(currentStr, 10) : null;
            if (stored && (!current || stored !== current)) {
                const href = buildHref({ size: stored, page: 0 });
                fetchAplicativos(href);
            }
        } catch (_) { /* noop */ }
    })();

    window.addEventListener('popstate', function () {
        try {
            fetchAplicativos(window.location.href);
        } catch (_) { /* noop */ }
    });
})();