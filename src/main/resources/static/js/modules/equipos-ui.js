(() => {
    'use strict';

    if (window.__EquiposUIInitialized) return;
    window.__EquiposUIInitialized = true;

    const qs = (sel, root = document) => root.querySelector(sel);
    const qsa = (sel, root = document) => Array.from(root.querySelectorAll(sel));

    const state = {
        listController: null,
        debounceTimer: null
    };

    // Fallback suave: si no existe reinitializeChoices, definimos un no-op
    if (typeof window.reinitializeChoices !== 'function') {
        window.reinitializeChoices = function () { /* noop */ };
    }

    // --- Utilidades de Paginación y URL ---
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

    // Asegura que las peticiones de fragmento incluyan el flag correspondiente
    function toFragmentUrl(href) {
        const u = new URL(href, window.location.origin);
        u.searchParams.set('fragment', 'true');
        return u.pathname + '?' + u.searchParams.toString();
    }

    // Manejo de accesibilidad: evitar foco en elementos dentro del modal al ocultarse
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
        if (!u.pathname.endsWith('/equipos/equipos')) u.pathname = '/equipos/equipos';
        const searchInput = qs('#searchInput');
        const selectOficina = qs('#oficina');
        const selectOrigen = qs('#origen');
        const selectEstado = qs('#estado');

        const q = overrides.query !== undefined ? overrides.query : (searchInput ? searchInput.value : '');
        const oficina = overrides.oficina !== undefined ? overrides.oficina : (selectOficina ? selectOficina.value : '');
        const origen = overrides.origen !== undefined ? overrides.origen : (selectOrigen ? selectOrigen.value : '');
        const estado = overrides.estado !== undefined ? overrides.estado : (selectEstado ? selectEstado.value : '');
        const page = overrides.page !== undefined ? overrides.page : 0;
        let size = overrides.size !== undefined ? overrides.size : (getPreferredPageSize() || (window.APP_CONFIG?.pagination?.defaultSize || 10));

        if ((q || '').trim()) u.searchParams.set('query', (q || '').trim()); else u.searchParams.delete('query');
        if ((oficina || '').trim() && oficina !== 'oficinas') u.searchParams.set('oficina', oficina); else u.searchParams.delete('oficina');
        if ((origen || '').trim() && origen !== 'origenes') u.searchParams.set('origen', origen); else u.searchParams.delete('origen');
        if ((estado || '').trim() && estado !== 'estados') u.searchParams.set('estado', estado); else u.searchParams.delete('estado');
        u.searchParams.set('page', String(page));
        u.searchParams.set('size', String(size));
        return u.href;
    }

    // --- Lógica de Carga Dinámica ---
    function fetchEquipos(href) {
        const listContainer = qs('#equipo-list-container');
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
                    console.error('Error al cargar equipos:', e);
                    listContainer.innerHTML = '<div class="alert alert-danger">Error al cargar los equipos. Recarga la página.</div>';
                }
            })
            .finally(() => listContainer.classList.remove('loading'));
    }

    // --- Inicialización de Eventos ---
    function wireListEvents() {
        const wrapper = qs('#equipo-content-wrapper');
        if (!wrapper) return;

        // Búsqueda y filtros
        const searchInput = qs('#searchInput', wrapper);
        const selectOficina = qs('#oficina', wrapper);
        const selectOrigen = qs('#origen', wrapper);
        const selectEstado = qs('#estado', wrapper);
        const resetBtn = qs('#resetFiltersBtn', wrapper);

        searchInput?.addEventListener('input', () => {
            clearTimeout(state.debounceTimer);
            state.debounceTimer = setTimeout(() => {
                const href = buildHref({ query: searchInput.value, page: 0 });
                fetchEquipos(href);
            }, 350);
        });

        [selectOficina, selectOrigen, selectEstado].forEach(sel => {
            sel?.addEventListener('change', () => {
                const href = buildHref({ page: 0 });
                fetchEquipos(href);
            });
        });

        // Helper para sincronizar selects con Choices sin disparar múltiples fetch
        function setSelectToDefault(selectEl, defaultValue) {
            if (!selectEl) return;
            try {
                // Actualiza el valor del <select>
                selectEl.value = defaultValue;
                // Si está mejorado por Choices, reflejar visualmente
                if (selectEl.choices && typeof selectEl.choices.setChoiceByValue === 'function') {
                    selectEl.choices.setChoiceByValue(String(defaultValue));
                }
            } catch (_) { /* noop */ }
        }

        resetBtn?.addEventListener('click', () => {
            if (searchInput) searchInput.value = '';
            // Restablecer selects a sus placeholders sin disparar change individual
            setSelectToDefault(selectOficina, 'oficinas');
            setSelectToDefault(selectOrigen, 'origenes');
            setSelectToDefault(selectEstado, 'estados');
            // Un único refresh con página 0 y parámetros limpios
            const href = buildHref({ query: '', oficina: 'oficinas', origen: 'origenes', estado: 'estados', page: 0 });
            fetchEquipos(href);
        });

        // Paginación y acciones delegadas
        const listContainer = qs('#equipo-list-container', wrapper);
        listContainer?.addEventListener('click', e => {
            // Paginación
            const pageLink = e.target.closest('a.page-link');
            if (pageLink && !pageLink.closest('.disabled')) {
                e.preventDefault();
                fetchEquipos(pageLink.href);
                return;
            }

            // Eliminado: la apertura del modal detalle se gestiona en el evento show.bs.modal

            // Modal Editar
            const editBtn = e.target.closest('button.dropdown-item[data-bs-target="#modalEditarEquipo"][data-id]');
            if (editBtn) {
                e.preventDefault();
                const id = editBtn.dataset.id;
                const modalEl = qs('#modalEditarEquipo');
                const contentEl = qs('#editar-equipo-contenido', modalEl);
                if (!id || !modalEl || !contentEl) return;
                contentEl.innerHTML = '<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>';
                fetch(`/equipos/equipos/editar/${id}`, { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                    .then(resp => { if (!resp.ok) throw new Error('Error HTTP ' + resp.status); return resp.text(); })
                    .then(html => {
                        contentEl.innerHTML = html;
                        if (window.EquipoForm?.initEditar) window.EquipoForm.initEditar(modalEl);
                        const m = bootstrap.Modal.getOrCreateInstance(modalEl);
                        m.show();
                    })
                    .catch(err => {
                        console.error('Error al cargar formulario de edición:', err);
                        contentEl.innerHTML = '<div class="alert alert-danger">No se pudo cargar el formulario de edición.</div>';
                    });
            }

            // Modal Eliminar
            const deleteBtn = e.target.closest('button.dropdown-item[data-bs-target="#modalEliminarEquipo"][data-id]');
            if (deleteBtn) {
                const id = deleteBtn.dataset.id;
                const codigo = deleteBtn.dataset.equipoCodigo || '';
                const categoria = deleteBtn.dataset.equipoCategoria || '—';
                const marca = deleteBtn.dataset.equipoMarca || '—';
                const modelo = deleteBtn.dataset.equipoModelo || '—';

                const form = qs('#formEliminarEquipo');
                if (form) form.action = `/equipos/equipos/delete/${id}`;
                if (qs('#deleteEquipoCodigo')) qs('#deleteEquipoCodigo').textContent = codigo;
                if (qs('#deleteEquipoCategoria')) qs('#deleteEquipoCategoria').textContent = categoria;
                if (qs('#deleteEquipoMarca')) qs('#deleteEquipoMarca').textContent = marca;
                if (qs('#deleteEquipoModelo')) qs('#deleteEquipoModelo').textContent = modelo;
            }

            // Modal Unificado: Cambiar Estado
            const cambiarEstadoBtn = e.target.closest('button.dropdown-item[data-bs-target="#modalCambiarEstadoEquipo"][data-id]');
            if (cambiarEstadoBtn) {
                const id = cambiarEstadoBtn.dataset.id;
                const codigo = cambiarEstadoBtn.dataset.equipoCodigo || '';
                const estadoActual = cambiarEstadoBtn.dataset.equipoEstado || '';

                const modal = qs('#modalCambiarEstadoEquipo');
                if (!modal) return;

                const form = qs('#formCambiarEstadoEquipo', modal);
                const header = qs('#cambiarEstadoHeader', modal);
                const icon = qs('#cambiarEstadoIcon', modal);
                const title = qs('#cambiarEstadoEquipoLabel', modal);
                const subtitle = qs('#cambiarEstadoSubtitulo', modal);
                const message = qs('#cambiarEstadoMensaje', modal);
                const btnConfirmar = qs('#btnConfirmarCambioEstado', modal);
                const observacion = qs('#observacionCambio', modal);

                form.action = `/equipos/equipos/cambiar-estado/${id}`;
                if (observacion) observacion.value = '';

                if (estadoActual === 'INOPERATIVO') {
                    // Configurar para DAR DE ALTA
                    header.className = 'modal-header bg-success text-white position-relative modal-shape-header';
                    icon.className = 'ti ti-thumb-up fs-2';
                    title.textContent = 'Reactivar Equipo';
                    subtitle.textContent = `Confirma la reactivación del equipo ${codigo}.`;
                    message.innerHTML = `Vas a reactivar el equipo <strong class="text-success-emphasis">${codigo}</strong>. Pasará a estado <span class="badge bg-success-subtle text-success-emphasis">OPERATIVO</span>.`;
                    btnConfirmar.className = 'btn btn-success';
                    btnConfirmar.innerHTML = `<i class="ti ti-check me-1"></i> Reactivar Equipo`;
                } else {
                    // Configurar para DAR DE BAJA
                    header.className = 'modal-header bg-warning text-dark position-relative modal-shape-header';
                    icon.className = 'ti ti-archive fs-2';
                    title.textContent = 'Dar de Baja Equipo';
                    subtitle.textContent = `Confirma la baja del equipo ${codigo}.`;
                    message.innerHTML = `Estás a punto de dar de baja el equipo <strong class="text-warning-emphasis">${codigo}</strong>. Pasará a estado <span class="badge bg-danger-subtle text-danger-emphasis">INOPERATIVO</span>.`;
                    btnConfirmar.className = 'btn btn-danger';
                    btnConfirmar.innerHTML = `<i class="ti ti-archive me-1"></i> Confirmar Baja`;
                }

                // Apertura robusta de la modal incluso si falta el atributo data-bs-toggle
                try {
                    const m = bootstrap.Modal.getOrCreateInstance(modal);
                    m.show();
                } catch (_) { /* noop */ }
            }
        });

        listContainer?.addEventListener('change', e => {
            if (e.target.id === 'pageSizeSelect') {
                const newSize = parseInt(e.target.value, 10);
                if (!isNaN(newSize) && newSize > 0) {
                    setPreferredPageSize(newSize);
                    const href = buildHref({ size: newSize, page: 0 });
                    fetchEquipos(href);
                }
            }
        });
    }

    function init() {
        wireListEvents();

        // Inicializar modal Detalle con patrón consistente con licencias
        const modalDetalleEl = qs('#modalDetalleEquipo');
        if (modalDetalleEl) {
            inertOnHide(modalDetalleEl);
            modalDetalleEl.addEventListener('show.bs.modal', function (event) {
                modalDetalleEl.removeAttribute('inert');
                const button = event.relatedTarget;
                const id = button?.getAttribute('data-id') || modalDetalleEl.getAttribute('data-open-equipo-id');
                const cont = qs('#detalle-equipo-contenido', modalDetalleEl);
                if (!id || !cont) return;
                cont.innerHTML = '<div class="d-flex justify-content-center p-5"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Cargando...</span></div></div>';
                const url = `/equipos/equipos/detalle/${id}`;
                fetch(toFragmentUrl(url), { headers: { 'X-Requested-With': 'XMLHttpRequest' } })
                    .then(async (response) => {
                        if (!response.ok) { const serverText = await response.text(); throw new Error(serverText || ('Error ' + response.status)); }
                        return response.text();
                    })
                    .then(html => {
                        cont.innerHTML = html;
                        try { if (window.initPreviewer) window.initPreviewer(modalDetalleEl); } catch (_) { /* noop */ }
                    })
                    .catch(error => {
                        console.error('Error al cargar detalle de equipo:', error);
                        cont.innerHTML = '<div class="alert alert-danger">No se pudo cargar el detalle del equipo.</div>';
                    });
            });
        }

        // Inicializa el wizard de CREACIÓN al mostrar el modal
        const modalCrearEl = qs('#modalCrearEquipo');
        if (modalCrearEl) {
            modalCrearEl.addEventListener('show.bs.modal', function () {
                if (window.EquipoForm?.initCrear) {
                    window.EquipoForm.initCrear(modalCrearEl);
                }
            });
        }

        // Inicializar modal Cambiar Estado para accesibilidad
        const modalCambiarEstadoEl = qs('#modalCambiarEstadoEquipo');
        if (modalCambiarEstadoEl) {
            inertOnHide(modalCambiarEstadoEl);
        }
    }

    document.addEventListener('DOMContentLoaded', init);

    // Aplicar tamaño de página guardado en primera carga si difiere
    (function applyStoredSizeOnLoad() {
        try {
            const controls = document.querySelector('.pagination-controls');
            const stored = getPreferredPageSize();
            const currentStr = controls?.dataset?.currentSize;
            const current = currentStr ? parseInt(currentStr, 10) : null;
            if (stored && (!current || stored !== current)) {
                const href = buildHref({ size: stored, page: 0 });
                fetchEquipos(href);
            }
        } catch (_) { /* noop */ }
    })();

    // Soporte de historial del navegador: recuperar lista al usar atrás/adelante
    window.addEventListener('popstate', function () {
        try {
            // Re-renderizar la lista acorde a la URL actual (se agregará fragment internamente)
            fetchEquipos(window.location.href);
        } catch (_) { /* noop */ }
    });
})();