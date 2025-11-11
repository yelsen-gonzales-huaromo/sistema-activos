// Licencias UI: filtros con paginación dinámica y persistencia de tamaño
(function () {
    const listContainer = document.getElementById('licencia-list-container');
    const filterForm = document.getElementById('filterForm');
    const flashContainer = document.getElementById('flash-messages');

    let choicesInstances = {};
    let debounceTimer;

    // ===== Choices helpers =====
    function initializeChoices(container = document) {
        try {
            for (const key in choicesInstances) {
                if (choicesInstances[key] && typeof choicesInstances[key].destroy === 'function') {
                    choicesInstances[key].destroy();
                }
            }
            choicesInstances = {};
        } catch (_) { }

        container.querySelectorAll('[data-choices]').forEach((el) => {
            if (!el.id) el.id = 'choices-' + Math.random().toString(36).substr(2, 9);
            try {
                choicesInstances[el.id] = new Choices(el, {
                    allowHTML: true,
                    searchEnabled: el.hasAttribute('data-choices-search'),
                    removeItemButton: el.hasAttribute('data-choices-multi-pro'),
                    placeholder: false,
                    shouldSort: false,
                    shouldSortItems: false,
                });
            } catch (_) { }
        });
    }

    // Exponer reinitializeChoices para reutilizar desde otros módulos
    window.reinitializeChoices = function (container) {
        initializeChoices(container || document);
    };

    // ===== Page size persistence =====
    const PAGE_SIZE_STORAGE_PREFIX = 'pageSize:';
    function getPageKey() {
        return window.location.pathname || '/software/licencias';
    }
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
        try {
            const url = new URL(href, window.location.origin);
            url.searchParams.delete('fragment');
            return url.href;
        } catch (_) {
            return href;
        }
    }

    // ===== URL builder con filtros actuales =====
    function buildHrefFromLocation(overrides = {}) {
        const u = new URL(window.location.href);
        if (!u.pathname.endsWith('/software/licencias')) {
            u.pathname = '/software/licencias';
        }

        const searchInput = document.getElementById('searchInput');
        const tipoSelect = document.getElementById('tipoLicenciaId');
        const estadoSelect = document.getElementById('estado');

        // query
        if (overrides.query !== undefined) {
            const q = (overrides.query || '').trim();
            if (q) u.searchParams.set('query', q); else u.searchParams.delete('query');
        } else if (searchInput) {
            const q = (searchInput.value || '').trim();
            if (q) u.searchParams.set('query', q); else u.searchParams.delete('query');
        }

        // tipoLicenciaId (placeholder: 'licencias')
        if (overrides.tipoLicenciaId !== undefined) {
            const t = (String(overrides.tipoLicenciaId) || '').trim();
            if (t && t !== 'licencias') u.searchParams.set('tipoLicenciaId', t); else u.searchParams.delete('tipoLicenciaId');
        } else if (tipoSelect) {
            const t = (tipoSelect.value || '').trim();
            if (t && t !== 'licencias') u.searchParams.set('tipoLicenciaId', t); else u.searchParams.delete('tipoLicenciaId');
        }

        // estado (placeholder: 'estados')
        if (overrides.estado !== undefined) {
            const e = (String(overrides.estado) || '').trim();
            if (e && e !== 'estados') u.searchParams.set('estado', e); else u.searchParams.delete('estado');
        } else if (estadoSelect) {
            const e = (estadoSelect.value || '').trim();
            if (e && e !== 'estados') u.searchParams.set('estado', e); else u.searchParams.delete('estado');
        }

        // page
        if (overrides.page !== undefined) {
            u.searchParams.set('page', String(overrides.page));
        } else if (!u.searchParams.has('page')) {
            u.searchParams.set('page', '0');
        }

        // size
        if (overrides.size !== undefined) {
            const s = parseInt(overrides.size, 10);
            if (!isNaN(s)) setPreferredPageSize(s);
            u.searchParams.set('size', String(overrides.size));
        } else if (!u.searchParams.has('size')) {
            const stored = getPreferredPageSize();
            if (stored) {
                u.searchParams.set('size', String(stored));
            } else {
                const defaultSize = window.APP_CONFIG?.pagination?.defaultSize || 10;
                u.searchParams.set('size', String(defaultSize));
            }
        }
        return u.href;
    }

    // ===== Fetch y render de fragmento =====
    function fetchLicenciasByHref(href) {
        if (!listContainer) return;
        listContainer.classList.add('loading');
        const finalHref = href + (href.includes('?') ? '&' : '?') + 'fragment=true';
        return fetch(finalHref, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
            .then(async (response) => {
                if (!response.ok) {
                    const serverText = await response.text();
                    throw new Error(serverText || ('Error ' + response.status + ': ' + response.statusText));
                }
                return response.text();
            })
            .then((html) => {
                listContainer.innerHTML = html;
                initializeLicenciaPageLogic(listContainer);
                try { if (typeof window.reinitializeChoices === 'function') window.reinitializeChoices(listContainer); } catch (_) { }
                history.pushState(null, '', sanitizeUrlForHistory(href));
            })
            .catch((error) => {
                console.error('Error al cargar licencias:', error);
                listContainer.innerHTML = '<div class="alert alert-danger">Error al cargar las licencias. Por favor, recarga la página.</div>';
            })
            .finally(() => listContainer.classList.remove('loading'));
    }

    // ===== Lógica por fragmento (paginación y acciones delegadas) =====
    function initializeLicenciaPageLogic(container = document) {
        // Tooltips
        try {
            const tooltipTriggerList = container.querySelectorAll('[data-bs-toggle="tooltip"]');
            [...tooltipTriggerList].forEach((el) => new bootstrap.Tooltip(el, { trigger: 'hover' }));
        } catch (_) { }

        if (listContainer) {
            listContainer.removeEventListener('click', handleListContainerClick);
            listContainer.removeEventListener('change', handleListContainerChange);
            listContainer.addEventListener('click', handleListContainerClick);
            listContainer.addEventListener('change', handleListContainerChange);
        }
    }

    function handleListContainerClick(e) {
        const pageLink = e.target.closest('a.page-link');
        if (pageLink && !pageLink.closest('.disabled')) {
            e.preventDefault();
            const url = new URL(pageLink.href, window.location.origin);
            const page = parseInt(url.searchParams.get('page') || '0', 10);
            const size = parseInt(url.searchParams.get('size') || '10', 10);
            const href = buildHrefFromLocation({ page, size });
            fetchLicenciasByHref(href);
            return;
        }

        // Modal Cambiar Estado
        const changeStateBtn = e.target.closest('button[data-bs-target="#modalCambiarEstadoLicencia"]');
        if (changeStateBtn) {
            const id = changeStateBtn.dataset.id;
            const clave = changeStateBtn.dataset.licenciaClave || '';
            const estadoActual = changeStateBtn.dataset.licenciaEstado || '';

            const modal = document.getElementById('modalCambiarEstadoLicencia');
            if (!modal) return;

            const form = modal.querySelector('#formCambiarEstadoLicencia');
            const header = modal.querySelector('#cambiarEstadoHeader');
            const icon = modal.querySelector('#cambiarEstadoIcon');
            const title = modal.querySelector('#cambiarEstadoLicenciaLabel');
            const subtitle = modal.querySelector('#cambiarEstadoSubtitulo');
            const message = modal.querySelector('#cambiarEstadoMensaje');
            const btnConfirmar = modal.querySelector('#btnConfirmarCambioEstado');
            const observacion = modal.querySelector('#observacionCambioLicencia');

            form.action = `/software/licencias/${id}/cambiar-estado`;
            if (observacion) observacion.value = '';

            if (estadoActual === 'SUSPENDIDO' || estadoActual === 'EXPIRADA') {
                // Configurar para REACTIVAR
                header.className = 'modal-header bg-success text-white position-relative modal-shape-header';
                icon.className = 'ti ti-player-play fs-2';
                title.textContent = 'Reactivar Licencia';
                subtitle.textContent = `Confirma la reactivación de ${clave}.`;
                message.innerHTML = `Vas a reactivar la licencia <strong class="text-success-emphasis">${clave}</strong>. Pasará a estado <span class="badge bg-success-subtle text-success-emphasis">VIGENTE</span>.`;
                btnConfirmar.className = 'btn btn-success';
                btnConfirmar.innerHTML = `<i class="ti ti-check me-1"></i> Reactivar Licencia`;
            } else {
                // Configurar para SUSPENDER
                header.className = 'modal-header bg-warning text-dark position-relative modal-shape-header';
                icon.className = 'ti ti-player-pause fs-2';
                title.textContent = 'Suspender Licencia';
                subtitle.textContent = `Confirma la suspensión de ${clave}.`;
                message.innerHTML = `Estás a punto de suspender la licencia <strong class="text-warning-emphasis">${clave}</strong>. Pasará a estado <span class="badge bg-warning-subtle text-warning-emphasis">SUSPENDIDO</span>.`;
                btnConfirmar.className = 'btn btn-warning';
                btnConfirmar.innerHTML = `<i class="ti ti-archive me-1"></i> Confirmar Suspensión`;
            }

            // No es necesario abrir el modal aquí, data-bs-toggle lo hace.
        }
    }

    function handleListContainerChange(e) {
        if (e.target && e.target.id === 'pageSizeSelect') {
            const newSize = parseInt(e.target.value, 10);
            if (!isNaN(newSize)) setPreferredPageSize(newSize);
            const href = buildHrefFromLocation({ size: isNaN(newSize) ? undefined : newSize, page: 0 });
            fetchLicenciasByHref(href);
        }
    }

    // ===== Inicialización global =====
    document.addEventListener('DOMContentLoaded', function () {
        if (filterForm) initializeChoices(filterForm);

        const searchInput = document.getElementById('searchInput');
        const tipoSelect = document.getElementById('tipoLicenciaId');
        const estadoSelect = document.getElementById('estado');

        if (searchInput) {
            searchInput.addEventListener('input', () => {
                clearTimeout(debounceTimer);
                debounceTimer = setTimeout(() => fetchLicenciasByHref(buildHrefFromLocation({ page: 0 })), 350);
            });
        }
        if (tipoSelect) tipoSelect.addEventListener('change', () => fetchLicenciasByHref(buildHrefFromLocation({ page: 0 })));
        if (estadoSelect) estadoSelect.addEventListener('change', () => fetchLicenciasByHref(buildHrefFromLocation({ page: 0 })));

        // Si hubo operación exitosa (crear/actualizar/eliminar), recargar fragmento con filtros/tamaño
        if (flashContainer && flashContainer.dataset.success) {
            fetchLicenciasByHref(buildHrefFromLocation({}));
        }

        // Inicializa lógica sobre la lista inicial renderizada
        initializeLicenciaPageLogic(document);
    });
})();
// Helpers para fragment URLs y manejo de modales/licencias
(function () {
    function toFragmentUrl(url) {
        const u = new URL(url, window.location.origin);
        u.searchParams.set('fragment', 'true');
        return u.toString();
    }

    function inertOnHide(modalEl) {
        if (!modalEl) return;
        modalEl.addEventListener('hidden.bs.modal', () => {
            const spinners = modalEl.querySelectorAll('[data-loading-spinner]');
            spinners.forEach((el) => (el.style.display = ''));
        });
    }

    function setupCrearModal() {
        const modal = document.getElementById('modalCrearLicencia');
        if (!modal) return;
        inertOnHide(modal);
        modal.addEventListener('shown.bs.modal', () => {
            try {
                if (window.LicenciaForm && typeof window.LicenciaForm.initCrear === 'function') {
                    window.LicenciaForm.initCrear(modal);
                }
                if (typeof window.reinitializeChoices === 'function') {
                    window.reinitializeChoices(modal);
                }
            } catch (e) {
                console.error('Error inicializando wizard de creación de licencia:', e);
            }
        });
    }

    function setupDetalleModal() {
        const modal = document.getElementById('modalDetalleLicencia');
        if (!modal) return;
        inertOnHide(modal);
        modal.addEventListener('show.bs.modal', (ev) => {
            const trigger = ev.relatedTarget;
            const id = trigger?.getAttribute('data-id') || modal.getAttribute('data-id');
            const cont = modal.querySelector('#detalle-licencia-contenido');
            if (!id || !cont) return;
            cont.innerHTML = '<div class="d-flex justify-content-center p-4" data-loading-spinner><div class="spinner-border text-primary" role="status"></div></div>';
            fetch(toFragmentUrl(`/software/licencias/detalle/${id}`), { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                .then((r) => r.text())
                .then((html) => {
                    cont.innerHTML = html;
                    if (typeof window.initPreviewer === 'function') {
                        window.initPreviewer(cont);
                    }
                })
                .catch((err) => {
                    console.error('Error cargando detalle de licencia:', err);
                    cont.innerHTML = '<div class="alert alert-danger">No se pudo cargar el detalle.</div>';
                });
        });
    }

    function setupListActions() {
        const list = document.getElementById('licencia-list-container');
        if (!list) return;
        list.addEventListener('click', (e) => {
            const target = e.target.closest('[data-id]');
            if (!target) return;

            // Editar
            if (target.matches('[data-bs-target="#modalEditarLicencia"]')) {
                // Evitar que el data-bs-toggle de Bootstrap abra el modal automáticamente
                e.preventDefault();
                e.stopPropagation();
                const id = target.getAttribute('data-id');
                const modal = document.getElementById('modalEditarLicencia');
                const cont = modal?.querySelector('#editar-licencia-contenido');
                if (!modal || !cont || !id) return;
                cont.innerHTML = '<div class="d-flex justify-content-center p-4" data-loading-spinner><div class="spinner-border text-primary" role="status"></div></div>';
                fetch(toFragmentUrl(`/software/licencias/editar/${id}`), { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                    .then((r) => r.text())
                    .then((html) => {
                        cont.innerHTML = html;
                        try {
                            if (window.LicenciaForm && typeof window.LicenciaForm.initEditar === 'function') {
                                window.LicenciaForm.initEditar(modal);
                            }
                            if (typeof window.reinitializeChoices === 'function') {
                                window.reinitializeChoices(modal);
                            }
                        } catch (e2) {
                            console.error('Error inicializando edición de licencia:', e2);
                        }
                        if (window.bootstrap && window.bootstrap.Modal) {
                            // Usar una única instancia para evitar múltiples backdrops y estados corruptos
                            window.bootstrap.Modal.getOrCreateInstance(modal).show();
                        }
                    })
                    .catch((err) => {
                        console.error('Error cargando edición de licencia:', err);
                    });
                return;
            }

            // Eliminar
            if (target.matches('[data-bs-target="#modalEliminarLicencia"]')) {
                const id = target.getAttribute('data-id');
                const clave = target.getAttribute('data-licencia-clave') || '[sin clave]';
                const aplicativo = target.getAttribute('data-licencia-aplicativo') || '—';
                const tipo = target.getAttribute('data-licencia-tipo') || '—';

                const modal = document.getElementById('modalEliminarLicencia');
                const form = modal?.querySelector('#formEliminarLicencia');
                const claveEl = modal?.querySelector('#claveLicenciaEliminar');
                const aplicativoEl = modal?.querySelector('#aplicativoLicenciaEliminar');
                const tipoEl = modal?.querySelector('#tipoLicenciaEliminar');

                if (form) form.setAttribute('action', `/software/licencias/delete/${id}`);
                if (claveEl) claveEl.textContent = clave;
                if (aplicativoEl) aplicativoEl.textContent = aplicativo;
                if (tipoEl) tipoEl.textContent = tipo;
                return;
            }
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        setupCrearModal();
        setupDetalleModal();
        setupListActions();
    });
})();