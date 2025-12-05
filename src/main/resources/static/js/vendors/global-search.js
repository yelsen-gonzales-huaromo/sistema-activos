document.addEventListener('DOMContentLoaded', function () {
    const searchInput = document.getElementById('globalSearchInput');
    const resultsContainer = document.getElementById('searchResultsContainer');
    const searchModal = document.getElementById('searchModal');

    if (!searchInput || !resultsContainer || !searchModal) {
        return;
    }

    let debounceTimer;

    const performSearch = async () => {
        const query = searchInput.value.trim();

        // Spinner más discreto
        resultsContainer.innerHTML = `
            <div class="d-flex justify-content-center align-items-center py-4">
                <div class="spinner-border spinner-border-sm text-primary" role="status">
                    <span class="visually-hidden">Cargando...</span>
                </div>
            </div>`;

        try {
            const response = await fetch(`/search/modules?q=${encodeURIComponent(query)}`, {
                headers: { 'Accept': 'application/json' }
            });
            
            if (!response.ok) {
                throw new Error('Error en la respuesta del servidor');
            }
            
            const contentType = response.headers.get('content-type');
            if (!contentType || !contentType.includes('application/json')) {
                // Si no es JSON (ej. redirección a login), mostrar vacío
                displayResults([]);
                return;
            }

            const items = await response.json();
            displayResults(Array.isArray(items) ? items : []);
        } catch (error) {
            console.error('Error al realizar la búsqueda:', error);
            resultsContainer.innerHTML = `<div class="text-center text-muted py-4 small">No se pudieron cargar los resultados.</div>`;
        }
    };

    const displayResults = (items) => {
        if (items.length === 0) {
            resultsContainer.innerHTML = `
                <div class="text-center text-muted py-5">
                    <svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round" class="icon icon-tabler icons-tabler-outline icon-tabler-search mb-2 opacity-50">
                        <path stroke="none" d="M0 0h24v24H0z" fill="none" />
                        <path d="M10 10m-7 0a7 7 0 1 0 14 0a7 7 0 1 0 -14 0" />
                        <path d="M21 21l-6 -6" />
                    </svg>
                    <p class="small mb-0">No se encontraron resultados.</p>
                </div>`;
            return;
        }

        // Agrupar por categoría
        const grouped = items.reduce((acc, item) => {
            const cat = item.categoria || 'Otros';
            if (!acc[cat]) acc[cat] = [];
            acc[cat].push(item);
            return acc;
        }, {});

        // Orden definido de categorías (coincidiendo con sidebar)
        const categoryOrder = [
            'Reportes',
            'Gestión Principal',
            'Infraestructura',
            'Operaciones',
            'Organización',
            'Administración',
            'Otros'
        ];

        let html = '';

        categoryOrder.forEach(cat => {
            if (grouped[cat] && grouped[cat].length > 0) {
                html += `
                    <div class="mb-2">
                        <div class="px-3 py-2 text-uppercase text-muted fw-bold fs-6 small bg-light-subtle border-bottom border-light">
                            ${cat}
                        </div>
                        <div class="list-group list-group-flush">
                            ${grouped[cat].map(item => `
                                <a href="${item.ruta}" class="list-group-item list-group-item-action px-3 py-2 border-0 d-flex align-items-center">
                                    <div class="me-3 text-secondary">
                                        <i class="ti ${item.icono || 'ti-circle'} fs-4"></i>
                                    </div>
                                    <div class="flex-grow-1 min-width-0">
                                        <div class="d-flex justify-content-between align-items-center">
                                            <h6 class="mb-0 text-truncate">${item.nombre}</h6>
                                        </div>
                                        <small class="text-muted text-truncate d-block" style="max-width: 90%;">${item.descripcion || ''}</small>
                                    </div>
                                </a>
                            `).join('')}
                        </div>
                    </div>
                `;
            }
        });

        resultsContainer.innerHTML = html;
    };

    searchInput.addEventListener('input', () => {
        clearTimeout(debounceTimer);
        debounceTimer = setTimeout(performSearch, 250);
    });

    searchModal.addEventListener('shown.bs.modal', () => {
        searchInput.value = '';
        searchInput.focus();
        performSearch();
    });
    
    // Limpieza al cerrar
    searchModal.addEventListener('hidden.bs.modal', () => {
        searchInput.value = '';
        resultsContainer.innerHTML = '';
    });
});
