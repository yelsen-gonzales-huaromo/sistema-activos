// EquipoForm: inicialización de formulario Crear Equipo con Wizard (3 pasos)
(function () {
    function qs(root, sel) { return (root || document).querySelector(sel); }
    function qsa(root, sel) { return Array.from((root || document).querySelectorAll(sel)); }

    function createCardFromTemplate(tpl) {
        const clone = tpl.content ? tpl.content.cloneNode(true) : null;
        if (!clone) return null;
        return clone.firstElementChild;
    }

    const controllerRegistry = new WeakMap();

    // Función mejorada para actualizar Choices
    function updateChoices(selectEl, data, valueKey, labelKey, placeholder, setPlaceholder = true, emptyLabel = null, selectedValue = null) {
        if (!selectEl) return;
        
        const items = Array.isArray(data) ? data : [];
        const options = items.map(item => ({ 
            value: String(item[valueKey]), 
            label: item[labelKey] 
        }));
        
        const targetValue = selectedValue ?? selectEl.getAttribute('data-current');

        // Helper: aplica selección con reintentos breves para casos con filtro asincrónico
        function applySelectionWithRetry(instance, el, value) {
            if (!value) return;
            let attempts = 0;
            const maxAttempts = 6;
            const delayMs = 80;

            function tryApply() {
                try {
                    if (instance && typeof instance.setChoiceByValue === 'function') {
                        instance.setChoiceByValue(String(value));
                    } else {
                        el.value = String(value);
                    }
                } catch (_) {}

                // Verificar si quedó aplicado
                const applied = String(el.value || '') === String(value);
                if (applied) return;
                attempts++;
                if (attempts < maxAttempts) {
                    setTimeout(tryApply, delayMs);
                }
            }

            // Primer intento y programar reintentos si es necesario
            // Usamos rAF para asegurar que el DOM de Choices ya se montó
            requestAnimationFrame(tryApply);
        }

        // Si tiene Choices inicializado
        if (selectEl.choices && typeof selectEl.choices.clearChoices === 'function') {
            const choicesInstance = selectEl.choices;
            choicesInstance.clearChoices();
            
            const choices = [];
            if (setPlaceholder) {
                choices.push({ 
                    value: '', 
                    label: placeholder, 
                    placeholder: true, 
                    selected: !targetValue 
                });
            }
            
            choices.push(...options);
            
            if (options.length === 0 && emptyLabel) {
                choices.push({ 
                    value: '', 
                    label: emptyLabel, 
                    disabled: true,
                    selected: true
                });
            }
            
            choicesInstance.setChoices(choices, 'value', 'label', true);
            
            // Establecer valor seleccionado (con reintentos breves tras filtrar)
            if (targetValue && String(targetValue).trim()) {
                applySelectionWithRetry(choicesInstance, selectEl, targetValue);
            }
            
            // Limpiar atributo data-current
            selectEl.removeAttribute('data-current');
            return;
        }

        // Fallback sin Choices
        const base = setPlaceholder ? [{ value: '', label: placeholder, selected: !targetValue }] : [];
        const empty = (options.length === 0 && emptyLabel) ? [{ value: '', label: emptyLabel, disabled: true, selected: true }] : [];
        const dataForHtml = base.concat(options).concat(empty);
        
        selectEl.innerHTML = dataForHtml
            .map(d => `<option value="${String(d.value)}"${d.selected ? ' selected' : ''}${d.disabled ? ' disabled' : ''}>${String(d.label)}</option>`)
            .join('');
        
        if (targetValue && String(targetValue).trim()) {
            selectEl.value = String(targetValue);
        }
        
        selectEl.removeAttribute('data-current');
    }

    // Función principal para manejar el cambio de categoría (sin Unidad ni Valor)
    function handleCategoryChange(card) {
        const categorySelect = qs(card, 'select[name="idCategoriaComponente"], select[name*="idCategoriaComponente"]');
        const componentSelect = qs(card, 'select[name="idComponente"], select[name*="idComponente"]');
        
        if (!categorySelect || !componentSelect) {
            return;
        }

        async function fetchForCategory(categoryIdRaw) {
            const categoryId = (categoryIdRaw || '').trim();

            if (!categoryId) {
                updateChoices(componentSelect, [], 'value', 'label', 'Seleccione una categoría primero', true, null);
                componentSelect.disabled = true;
                return;
            }

            // Cancelar peticiones anteriores
            const prev = controllerRegistry.get(card);
            if (prev) {
                try { prev.comp?.abort(); } catch (_) { }
            }

            const compCtrl = new AbortController();
            controllerRegistry.set(card, { comp: compCtrl });

            // Deshabilitar mientras carga
            componentSelect.disabled = true;
            
            // Mostrar estado de carga
            updateChoices(componentSelect, [], 'value', 'label', 'Cargando componentes...', true);

            const catNum = parseInt(categoryId, 10);
            const compUrl = `/equipos/componentes/api/by-categoria/${catNum}`;

            const fetchJson = async (url, signal) => {
                const resp = await fetch(url, { 
                    signal, 
                    headers: { 'Accept': 'application/json' } 
                });
                if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
                return resp.json();
            };

            try {
                // Cargar componentes
                const compData = await fetchJson(compUrl, compCtrl.signal).catch(err => {
                    console.warn('Error al cargar componentes:', err);
                    return [];
                });

                console.log(`Categoría ${catNum} → componentes: ${compData?.length || 0}`);

                // Actualizar selectores con los datos
                const compCurrent = componentSelect.getAttribute('data-current');
                
                updateChoices(
                    componentSelect, 
                    compData, 
                    'idComponente', 
                    'nombreComponente', 
                    'Seleccione componente', 
                    true, 
                    compData.length === 0 ? 'No hay componentes disponibles' : null,
                    compCurrent
                );

                // Habilitar selector
                componentSelect.disabled = false;

            } catch (err) {
                if (err.name === 'AbortError') {
                    console.log('Petición cancelada');
                    return;
                }
                console.error('Error al cargar componentes:', err);
                updateChoices(componentSelect, [], 'value', 'label', 'Error al cargar', true, null);
                componentSelect.disabled = false;
            }
        }

        // Agregar listener al cambio de categoría
        categorySelect.addEventListener('change', function () {
            console.log('Categoría cambiada a:', this.value);
            fetchForCategory(this.value);
        });

        // Cargar inicial si ya hay una categoría seleccionada
        let initialCat = (categorySelect.value || '').trim();
        if (!initialCat) {
            // Intentar usar data-current si existe (caso edición)
            const dc = categorySelect.getAttribute('data-current');
            if (dc && String(dc).trim() !== '') {
                initialCat = String(dc).trim();
                try {
                    if (categorySelect.choices && typeof categorySelect.choices.setChoiceByValue === 'function') {
                        categorySelect.choices.setChoiceByValue(initialCat);
                    } else {
                        categorySelect.value = initialCat;
                    }
                } catch (_) { try { categorySelect.value = initialCat; } catch (_) {} }
                // Mantener data-current para consistencia, no lo removemos globalmente
            }
        }

        if (initialCat) {
            console.log('Cargando datos iniciales para categoría:', initialCat);
            fetchForCategory(initialCat);
        } else {
            // Sin categoría inicial: deshabilitar componentes
            componentSelect.disabled = true;
        }
    }

    // Filtrado Marca → Modelo estandarizado (similar a categoría → componente)
    const marcaModeloRegistry = new WeakMap();
    function handleMarcaModelo(container) {
        const marcaSelect = qs(container, 'select[name="idMarca"]');
        const modeloSelect = qs(container, 'select[name="idModelo"]');
        if (!marcaSelect || !modeloSelect) return;

        async function fetchJson(url, signal) {
            const resp = await fetch(url, { signal, headers: { 'Accept': 'application/json' } });
            if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
            return resp.json();
        }

        async function fetchForMarca(marcaIdRaw) {
            const idRaw = (marcaIdRaw || '').trim();
            if (!idRaw) {
                updateChoices(modeloSelect, [], 'value', 'label', 'Seleccione marca primero', true, null);
                modeloSelect.disabled = true;
                return;
            }

            const prev = marcaModeloRegistry.get(container);
            if (prev) {
                try { prev.models?.abort(); } catch (_) {}
            }
            const mmCtrl = new AbortController();
            marcaModeloRegistry.set(container, { models: mmCtrl });

            modeloSelect.disabled = true;
            updateChoices(modeloSelect, [], 'value', 'label', 'Cargando modelos...', true);

            const idNum = parseInt(idRaw, 10);
            const url = `/equipos/modelos/api/by-marca/${idNum}`;
            try {
                const modelos = await fetchJson(url, mmCtrl.signal).catch(err => {
                    console.warn('Error cargando modelos por marca:', err);
                    return [];
                });

                const current = modeloSelect.getAttribute('data-current');
                updateChoices(
                    modeloSelect,
                    modelos,
                    'idModelo',
                    'nombreModelo',
                    'Seleccione modelo',
                    true,
                    modelos.length === 0 ? 'No hay modelos disponibles' : null,
                    current
                );

                modeloSelect.disabled = false;
            } catch (err) {
                if (err.name === 'AbortError') {
                    console.log('Petición cancelada (modelos)');
                    return;
                }
                console.error('Error al cargar modelos:', err);
                updateChoices(modeloSelect, [], 'value', 'label', 'Error al cargar', true);
                modeloSelect.disabled = false;
            }
        }

        marcaSelect.addEventListener('change', function () {
            fetchForMarca(this.value);
        });

        let initialMarca = (marcaSelect.value || '').trim();
        if (!initialMarca) {
            // Intentar usar data-current si existe (caso edición)
            const dc = marcaSelect.getAttribute('data-current');
            if (dc && String(dc).trim() !== '') {
                initialMarca = String(dc).trim();
                try {
                    if (marcaSelect.choices && typeof marcaSelect.choices.setChoiceByValue === 'function') {
                        marcaSelect.choices.setChoiceByValue(initialMarca);
                    } else {
                        marcaSelect.value = initialMarca;
                    }
                } catch (_) { try { marcaSelect.value = initialMarca; } catch (_) {} }
            }
        }

        if (initialMarca) {
            fetchForMarca(initialMarca);
        } else {
            modeloSelect.disabled = true;
        }
    }

    // Función para inicializar tarjetas dinámicas
    function initDynamicCards({ container, addBtnSelector, listSelector, templateSelector, removeBtnSelector }) {
        const addBtn = qs(container, addBtnSelector);
        const listEl = qs(container, listSelector);
        const tpl = qs(container, templateSelector);
        
        if (!addBtn || !listEl || !tpl) {
            console.warn('No se encontraron elementos para inicializar tarjetas dinámicas');
            return;
        }

        function addCard() {
            const card = createCardFromTemplate(tpl);
            if (!card) return;
            
            listEl.appendChild(card);
            
            if (typeof window.reinitializeChoices === 'function') {
                window.reinitializeChoices(card);
            }

            handleCategoryChange(card);

            try {
                initAppCard(card);
            } catch (err) {
                console.warn('No se pudo inicializar insignias del aplicativo:', err);
            }
            
            // Agregar listener al botón de eliminar
            const removeBtn = card.querySelector(removeBtnSelector);
            if (removeBtn) {
                removeBtn.addEventListener('click', function () {
                    card.remove();
                });
            }
        }

        addBtn.addEventListener('click', function (e) {
            e.preventDefault();
            addCard();
        });
    }

    // Funciones para obtener datos de especificaciones y aplicativos
    function getSpecsData(container) {
        const cards = qsa(container, '[data-spec-list] [data-spec-item]');
        return cards.map(card => {
            const idComponente = ((qs(card, 'select[name="idComponente"], select[name*="idComponente"]') || {}).value || '').trim();
            return {
                idComponente: idComponente ? parseInt(idComponente, 10) : null
            };
        }).filter(it => it.idComponente);
    }

    function formatDateISO(d) {
        const y = d.getFullYear();
        const m = String(d.getMonth() + 1).padStart(2, '0');
        const day = String(d.getDate()).padStart(2, '0');
        return `${y}-${m}-${day}`;
    }

    // IDs de aplicativos seleccionados (para cálculos en edición)
    function getAppIds(container) {
        const cards = qsa(container, '#appList .app-card, [data-app-list] [data-app-item]');
        return cards.map(card => {
            const idAplicativo = ((qs(card, 'select[name="idAplicativo"], select[name*="idAplicativo"]') || {}).value || '').trim();
            return idAplicativo ? parseInt(idAplicativo, 10) : null;
        }).filter(Boolean);
    }

    function getAppsData(container, { mode } = {}) {
        const cards = qsa(container, '#appList .app-card, [data-app-list] [data-app-item]');
        const today = formatDateISO(new Date());
        return cards.map(card => {
            const idAplicativo = ((qs(card, 'select[name="idAplicativo"], select[name*="idAplicativo"]') || {}).value || '').trim();
            const version = ((qs(card, 'input[name="versionInstalacion"], input[name*="versionInstalacion"]') || {}).value || '').trim();
            const idLicencia = ((qs(card, 'select[name="idLicencia"], select[name*="idLicencia"]') || {}).value || '').trim();
            const licNum = idLicencia ? parseInt(idLicencia, 10) : null;

            // El frontend solo necesita enviar los IDs. El backend se encarga del resto.
            return {
                idAplicativo: idAplicativo ? parseInt(idAplicativo, 10) : null,
                idLicencia: licNum
            };
        })
        // Enviar solo instalaciones con licencia válida
        .filter(it => (it.idAplicativo && typeof it.idAplicativo === 'number' && !Number.isNaN(it.idAplicativo)));
    }

    // Inicializa badges de tipo, licencia y uso dentro de una tarjeta de aplicativo
    function initAppCard(card) {
        const select = qs(card, 'select[name="idAplicativo"], select[name*="idAplicativo"]');
        if (!select) return; // no es tarjeta de aplicativo

        const tipoBadge = qs(card, '[data-app-tipo-badge]');
        const licBadge = qs(card, '[data-app-lic-badge]');
        const usoBadge = qs(card, '[data-app-uso-badge]');
        const verHint = qs(card, '[data-app-version-hint]');
        const licBlock = qs(card, '[data-license-block]');
        const licSelect = qs(card, '[data-license-select]');

        function renderMeta() {
            const opt = select.selectedOptions && select.selectedOptions[0];
            const tipo = opt ? (opt.dataset.tipo || '') : '';
            const version = opt ? (opt.dataset.version || '') : '';
            const appIdStr = (select.value || '').trim();
            const appId = appIdStr ? parseInt(appIdStr, 10) : null;

            // Derivar licencia preferentemente desde el atributo del option
            let licTipo = opt ? (opt.dataset.licencia || '') : '';
            // Fallback al mapa global si existiera
            try {
                if ((!licTipo || licTipo === 'Sin licencia') && window.licenciasPorApp && appId) {
                    licTipo = window.licenciasPorApp[appId] || licTipo;
                }
            } catch (e) {}

            const isGratis = licTipo && /open\s*source|gratuito/i.test(String(licTipo));
            const licLabel = licTipo ? (isGratis ? 'Gratuito' : String(licTipo)) : 'Sin licencia';

            // Actualizar badges
            if (tipoBadge) {
                tipoBadge.textContent = tipo ? `Tipo: ${tipo}` : 'Tipo: —';
                tipoBadge.className = `badge rounded-pill ${tipo ? 'bg-info-soft text-info' : 'bg-secondary-soft text-secondary'}`;
            }
            if (licBadge) {
                let colorClass = 'bg-secondary-soft text-secondary';
                if (licTipo) {
                    colorClass = isGratis ? 'bg-success-soft text-success' : 'bg-warning-soft text-warning';
                }
                licBadge.textContent = `Licencia: ${licLabel}`;
                licBadge.className = `badge rounded-pill ${colorClass}`;
            }
            if (usoBadge) {
                const usoLabel = licLabel;
                let usoClass = 'bg-secondary-soft text-secondary';
                if (licTipo) {
                    usoClass = isGratis ? 'bg-success-soft text-success' : 'bg-warning-soft text-warning';
                }
                usoBadge.textContent = `Uso: ${usoLabel}`;
                usoBadge.className = `badge rounded-pill ${usoClass}`;
            }
            if (verHint) {
                verHint.textContent = version ? `Versión sugerida: ${version}` : '';
            }
            
            // Mostrar/ocultar bloque de licencia y poblar opciones (consistente con helper updateChoices)
            if (licBlock && licSelect) {
                const requiresLicense = !!licTipo && !isGratis && !/sin\s*licencia/i.test(String(licTipo));
                if (requiresLicense && appId) {
                    licBlock.style.display = '';
                    const star = qs(card, '[data-license-required-star]');
                    const help = qs(card, '[data-license-help]');
                    // Cargar licencias por aplicativo desde API (solo activas y libres/disponibles)
                    fetch(`/software/licencias/api/by-aplicativo/${appId}`, { headers: { 'Accept': 'application/json' } })
                        .then(resp => resp.ok ? resp.json() : [])
                        .then(list => {
                            const mapped = Array.isArray(list)
                                ? list.map(l => ({
                                    value: l.idLicencia,
                                    label: `${l.claveLicencia} (${l.tipoLicencia || '—'})${typeof l.cantidadDisponible === 'number' ? ` [disp: ${l.cantidadDisponible}]` : ''}`
                                  }))
                                : [];
                            licSelect.required = mapped.length > 0;
                            if (star) star.style.display = licSelect.required ? '' : 'none';
                            // No mostrar comentario dinámico de conteo de licencias
                            if (help) help.textContent = '';
                            try {
                                const licCurrent = licSelect.getAttribute('data-current');
                                updateChoices(licSelect, mapped, 'value', 'label', 'Seleccione clave de licencia', true, 'No hay licencias para este aplicativo', licCurrent);
                            } catch (e) {
                                console.warn('Fallo al actualizar opciones de licencia', e);
                            }
                        })
                        .catch(err => {
                            console.warn('No se pudo obtener licencias por aplicativo', appId, err);
                            licSelect.required = false;
                            if (star) star.style.display = 'none';
                            // Quitar comentario dinámico para evitar superposición con versión sugerida
                            if (help) help.textContent = '';
                            try {
                                const licCurrent = licSelect.getAttribute('data-current');
                                updateChoices(licSelect, [], 'value', 'label', 'Seleccione clave de licencia', true, 'No hay licencias para este aplicativo', licCurrent);
                            } catch (_) {}
                        });
                } else {
                    licBlock.style.display = 'none';
                    licSelect.required = false;
                    const star = qs(card, '[data-license-required-star]');
                    if (star) star.style.display = 'none';
                    const help = qs(card, '[data-license-help]');
                    // No mostrar texto para evitar interferir con la UI
                    if (help) help.textContent = '';
                    try {
                        updateChoices(licSelect, [], 'value', 'label', 'No requiere licencia', true);
                        licSelect.value = '';
                    } catch (_) {}

                    // Si es una licencia gratuita (Open Source), autoasignar la licencia libre
                    if (isGratis && appId) {
                        fetch(`/software/licencias/api/by-aplicativo/${appId}`, { headers: { 'Accept': 'application/json' } })
                            .then(resp => resp.ok ? resp.json() : [])
                            .then(list => {
                                if (Array.isArray(list) && list.length > 0) {
                                    // Seleccionar la primera coincidencia (debería ser la Open Source asegurada en backend)
                                    const first = list[0];
                                    if (first && typeof first.idLicencia === 'number') {
                                        licSelect.value = String(first.idLicencia);
                                    }
                                }
                            })
                            .catch(() => {});
                    }
                }
            }
        }

        select.addEventListener('change', renderMeta);
        // Render inicial
        renderMeta();
    }

    // Inicialización del Wizard
    function initWizard(container, stepSelectors, opts = {}) {
        const steps = stepSelectors.map(s => qs(container, s)).filter(Boolean);
        const headers = qsa(container, '.wizard-steps .wizard-step');
        const progressEl = qs(container, '.wizard-progress');
        const onChange = typeof opts.onChange === 'function' ? opts.onChange : null;
        let current = 0;

        function updateUI(index) {
            headers.forEach((h, i) => {
                h.classList.toggle('is-active', i === index);
                h.classList.toggle('is-done', i < index);
            });
            if (progressEl) {
                const total = steps.length;
                const pct = total > 1 ? Math.round((index / (total - 1)) * 100) : 100;
                progressEl.style.setProperty('--wp-progress', pct + '%');
            }
            if (onChange) onChange(current, steps.length);
        }

        function show(index) {
            steps.forEach((step, i) => { 
                step.style.display = i === index ? '' : 'none'; 
            });
            current = index;
            updateUI(index);
        }

        show(0);

        return {
            next() { if (current < steps.length - 1) show(current + 1); },
            prev() { if (current > 0) show(current - 1); },
            reset() { show(0); },
            currentIndex() { return current; },
            count() { return steps.length; },
            goto(i) { const idx = Math.max(0, Math.min(steps.length - 1, Number(i))); show(idx); }
        };
    }

    // Objeto principal EquipoForm
    const EquipoForm = {
        initCrear(modalEl) {
            const container = modalEl || document;
            if (container.dataset.initCrearEquipoDone === '1') return;
            container.dataset.initCrearEquipoDone = '1';

            console.log('Inicializando formulario de crear equipo');

            const btnPrev = qs(container, '#btnWizardPrevEquipo');
            const btnNext = qs(container, '#btnWizardNextEquipo');
            const form = qs(container, '#formCrearEquipo');

            const wizard = initWizard(form, [
                '#step-equipo-activo', 
                '#step-equipo-especificaciones', 
                '#step-equipo-aplicativos'
            ], {
                onChange(current, total) {
                    if (btnPrev) btnPrev.style.display = current > 0 ? '' : 'none';
                    if (btnNext) {
                        const isLast = current === total - 1;
                        btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar' : 'Siguiente';
                        btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
                    }
                }
            });

            // Reinicializar Choices
            if (typeof window.reinitializeChoices === 'function') {
                window.reinitializeChoices(container);
            }

            // Inicializar Dropzone si existe
            if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
                window.DropzoneHelper.initUploadInputs(form);
            }

            // Inicializar tarjetas dinámicas
            try {
                initDynamicCards({ 
                    container, 
                    addBtnSelector: '[data-add-spec]', 
                    listSelector: '#specList', 
                    templateSelector: '#specCardTpl', 
                    removeBtnSelector: '[data-remove-spec]' 
                });
                
                initDynamicCards({ 
                    container, 
                    addBtnSelector: '#btnAddApp', 
                    listSelector: '#appList', 
                    templateSelector: '#appCardTpl', 
                    removeBtnSelector: '.btn-remove-app' 
                });

                // CRÍTICO: Inicializar filtrado en tarjetas existentes
                console.log('Inicializando filtrado en tarjetas existentes...');
                qsa(container, '#specList .spec-card, [data-spec-list] [data-spec-item]').forEach(card => {
                    try { 
                        handleCategoryChange(card); 
                    } catch (err) { 
                        console.warn('Error al inicializar filtro en tarjeta:', err); 
                    }
                });
            } catch (err) {
                console.error('Error al inicializar tarjetas dinámicas:', err);
            }

            // Inicializar filtrado de Marca → Modelo
            try {
                handleMarcaModelo(form);
            } catch (err) {
                console.warn('Error al inicializar filtro Marca→Modelo (crear):', err);
            }

            // Botón anterior
            if (btnPrev) {
                btnPrev.addEventListener('click', (e) => { 
                    e.preventDefault(); 
                    wizard.prev(); 
                });
            }

            // Botón siguiente/guardar
            if (btnNext) {
                btnNext.addEventListener('click', (e) => {
                    e.preventDefault();
                    const currentStepEl = qsa(form, '.wizard-content > section')[wizard.currentIndex()];

                    // Validar campos requeridos del paso actual
                    const inputsInStep = qsa(currentStepEl, 'input[required], select[required], textarea[required]');
                    let stepIsValid = true;
                    inputsInStep.forEach(input => {
                        if (!input.checkValidity()) {
                            stepIsValid = false;
                        }
                    });

                    form.classList.add('was-validated');
                    
                    if (!stepIsValid) {
                        currentStepEl.querySelector(':invalid')?.focus();
                        return;
                    }

                    if (wizard.currentIndex() < wizard.count() - 1) {
                        wizard.next();
                    } else {
                        submitForm();
                    }
                });
            }

            function submitForm() {
                if (!form) return;
                if (btnNext) btnNext.disabled = true;

                const specsData = getSpecsData(form);
                const appsData = getAppsData(form, { mode: 'crear' });

                let specsInput = form.querySelector('input[name="especificacionesJson"]');
                if (!specsInput) {
                    specsInput = document.createElement('input');
                    specsInput.type = 'hidden';
                    specsInput.name = 'especificacionesJson';
                    form.appendChild(specsInput);
                }
                specsInput.value = specsData.length > 0 ? JSON.stringify(specsData) : '';

                let appsInput = form.querySelector('input[name="instalacionesJson"]');
                if (!appsInput) {
                    appsInput = document.createElement('input');
                    appsInput.type = 'hidden';
                    appsInput.name = 'instalacionesJson';
                    form.appendChild(appsInput);
                }
                appsInput.value = appsData.length > 0 ? JSON.stringify(appsData) : '';

                console.log('Enviando formulario con:', { specsData, appsData });
                form.submit();
            }
        },

        initEditar(modalEl) {
            const container = modalEl || document;
            const form = qs(container, 'form');
            if (!form) return;
            if (form.dataset.initEditarEquipoDone === '1') return;
            form.dataset.initEditarEquipoDone = '1';

            console.log('Inicializando formulario de editar equipo');

            const btnPrev = qs(container, '#btnWizardPrevEquipoEdit');
            const btnNext = qs(container, '#btnWizardNextEquipoEdit');
            
            const wizard = initWizard(form, [
                '#step-equipo-activo', 
                '#step-equipo-especificaciones', 
                '#step-equipo-aplicativos'
            ], {
                onChange(current, total) {
                    if (btnPrev) btnPrev.style.display = current > 0 ? '' : 'none';
                    if (btnNext) {
                        const isLast = current === total - 1;
                        btnNext.innerHTML = isLast ? '<i class="ti ti-device-floppy me-1"></i> Guardar Cambios' : 'Siguiente';
                        btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
                    }
                }
            });

            if (typeof window.reinitializeChoices === 'function') {
                try { window.reinitializeChoices(container); } catch (_) {}
            }

            // Inicializar tarjetas dinámicas también en edición
            try {
                initDynamicCards({ 
                    container, 
                    addBtnSelector: '[data-add-spec]', 
                    listSelector: '[data-spec-list]', 
                    templateSelector: '#specCardTpl', 
                    removeBtnSelector: '[data-remove-spec]' 
                });

                initDynamicCards({ 
                    container, 
                    addBtnSelector: '#btnAddApp', 
                    listSelector: '[data-app-list]', 
                    templateSelector: '#appCardTpl', 
                    removeBtnSelector: '.btn-remove-app' 
                });
            } catch (err) {
                console.warn('No se pudieron inicializar tarjetas dinámicas en edición:', err);
            }

            // Inicializar Dropzone para edición (imagen/documento)
            try {
                if (window.DropzoneHelper && typeof window.DropzoneHelper.initUploadInputs === 'function') {
                    const config = {
                        imagen: { acceptedFiles: 'image/*' },
                        documento: { acceptedFiles: '.pdf,.doc,.docx,.xlsx,.ppt,.pptx,image/*' }
                    };
                    window.DropzoneHelper.initUploadInputs(container, config);
                }
            } catch (err) {
                console.warn('Dropzone (editar equipo):', err);
            }

            // CRÍTICO: Inicializar filtrado en tarjetas existentes de edición
            console.log('Inicializando filtrado en tarjetas existentes (edición)...');
            qsa(container, '[data-spec-list] [data-spec-item]').forEach(card => {
                try { 
                    handleCategoryChange(card); 
                } catch (err) { 
                    console.warn('Error al inicializar filtro en tarjeta de edición:', err); 
                }
            });

            // Inicializar insignias en tarjetas de aplicativos existentes (edición)
            qsa(container, '[data-app-list] [data-app-item]').forEach(card => {
                try { initAppCard(card); } catch (err) { console.warn('Error al inicializar meta en app-card (edición):', err); }
            });

            // Capturar conjunto inicial para poder calcular eliminaciones al guardar
            const initialSpecIds = getSpecsData(form).map(s => s.idComponente);
            const initialAppIds = getAppIds(form);

            if (btnPrev) {
                btnPrev.addEventListener('click', (e) => { 
                    e.preventDefault(); 
                    wizard.prev(); 
                });
            }

            if (btnNext) {
                btnNext.addEventListener('click', (e) => {
                    e.preventDefault();
                    const currentStepEl = qsa(form, '.wizard-content > section')[wizard.currentIndex()];

                    // Validar campos requeridos del paso actual
                    const inputsInStep = qsa(currentStepEl, 'input[required], select[required], textarea[required]');
                    let stepIsValid = true;
                    inputsInStep.forEach(input => {
                        if (!input.checkValidity()) {
                            stepIsValid = false;
                        }
                    });

                    form.classList.add('was-validated');

                    if (!stepIsValid) {
                        currentStepEl.querySelector(':invalid')?.focus();
                        return;
                    }

                    if (wizard.currentIndex() < wizard.count() - 1) {
                        wizard.next();
                    } else {
                        submitFormEditar();
                    }
                });
            }

            function submitFormEditar() {
                if (!form) return;
                if (btnNext) btnNext.disabled = true;

                const specsData = getSpecsData(form);
                const appsData = getAppsData(form, { mode: 'editar' });

                let specsInput = form.querySelector('input[name="especificacionesJson"]');
                if (!specsInput) {
                    specsInput = document.createElement('input');
                    specsInput.type = 'hidden';
                    specsInput.name = 'especificacionesJson';
                    form.appendChild(specsInput);
                }
                specsInput.value = specsData.length > 0 ? JSON.stringify(specsData) : '';

                let appsInput = form.querySelector('input[name="instalacionesJson"]');
                if (!appsInput) {
                    appsInput = document.createElement('input');
                    appsInput.type = 'hidden';
                    appsInput.name = 'instalacionesJson';
                    form.appendChild(appsInput);
                }
                appsInput.value = appsData.length > 0 ? JSON.stringify(appsData) : '';

                console.log('Enviando formulario de edición con:', { specsData, appsData });
                form.submit();
            }

            // Inicializar filtrado de Marca → Modelo en edición
            try {
                handleMarcaModelo(form);
            } catch (err) {
                console.warn('Error al inicializar filtro Marca→Modelo (editar):', err);
            }
        }
    };

    window.EquipoForm = EquipoForm;
})();