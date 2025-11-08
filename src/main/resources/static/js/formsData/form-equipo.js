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
            
            // Establecer valor seleccionado
            if (targetValue && String(targetValue).trim()) {
                try { 
                    choicesInstance.setChoiceByValue(String(targetValue)); 
                } catch (e) { 
                    console.warn('No se pudo establecer el valor:', targetValue, e);
                }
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

    // Función principal para manejar el cambio de categoría
    function handleCategoryChange(card) {
        // Buscar los selectores dentro de la tarjeta
        const categorySelect = qs(card, 'select[name="idCategoriaComponente"], select[name*="idCategoriaComponente"]');
        const componentSelect = qs(card, 'select[name="idComponente"], select[name*="idComponente"]');
        const unitSelect = qs(card, 'select[name="idUnidad"], select[name*="idUnidad"]');

        if (!categorySelect || !componentSelect || !unitSelect) {
            console.warn('No se encontraron todos los selectores necesarios en la tarjeta');
            return;
        }

        console.log('Inicializando filtrado para tarjeta:', card);

        // Función para cargar componentes y unidades por categoría
        async function fetchForCategory(categoryIdRaw) {
            const categoryId = (categoryIdRaw || '').trim();

            if (!categoryId) {
                // Sin categoría: limpiar y deshabilitar
                updateChoices(componentSelect, [], 'value', 'label', 'Seleccione una categoría primero', true, null);
                updateChoices(unitSelect, [], 'value', 'label', 'Seleccione una categoría primero', true, null);
                componentSelect.disabled = true;
                unitSelect.disabled = true;
                return;
            }

            // Cancelar peticiones anteriores
            const prev = controllerRegistry.get(card);
            if (prev) {
                try { prev.comp?.abort(); } catch (_) { }
                try { prev.unit?.abort(); } catch (_) { }
            }

            const compCtrl = new AbortController();
            const unitCtrl = new AbortController();
            controllerRegistry.set(card, { comp: compCtrl, unit: unitCtrl });

            // Deshabilitar mientras carga
            componentSelect.disabled = true;
            unitSelect.disabled = true;
            
            // Mostrar estado de carga
            updateChoices(componentSelect, [], 'value', 'label', 'Cargando componentes...', true);
            updateChoices(unitSelect, [], 'value', 'label', 'Cargando unidades...', true);

            const catNum = parseInt(categoryId, 10);
            const compUrl = `/equipos/componentes/api/by-categoria/${catNum}`;
            const unitUrl = `/equipos/unidades/api/by-categoria/${catNum}`;

            const fetchJson = async (url, signal) => {
                const resp = await fetch(url, { 
                    signal, 
                    headers: { 'Accept': 'application/json' } 
                });
                if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
                return resp.json();
            };

            try {
                // Cargar ambos en paralelo
                const [compData, unitData] = await Promise.all([
                    fetchJson(compUrl, compCtrl.signal).catch(err => {
                        console.warn('Error al cargar componentes:', err);
                        return [];
                    }),
                    fetchJson(unitUrl, unitCtrl.signal).catch(err => {
                        console.warn('Error al cargar unidades:', err);
                        return [];
                    })
                ]);

                console.log(`Categoría ${catNum} → componentes: ${compData?.length || 0}, unidades: ${unitData?.length || 0}`);

                // Actualizar selectores con los datos
                const compCurrent = componentSelect.getAttribute('data-current');
                const unitCurrent = unitSelect.getAttribute('data-current');
                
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
                
                updateChoices(
                    unitSelect, 
                    unitData, 
                    'idUnidad', 
                    'nombreUnidad', 
                    'Seleccione unidad', 
                    true, 
                    unitData.length === 0 ? 'No hay unidades disponibles' : null,
                    unitCurrent
                );

                // Habilitar selectores
                componentSelect.disabled = false;
                unitSelect.disabled = false;

            } catch (err) {
                if (err.name === 'AbortError') {
                    console.log('Petición cancelada');
                    return;
                }
                console.error('Error al cargar opciones:', err);
                updateChoices(componentSelect, [], 'value', 'label', 'Error al cargar', true, null);
                updateChoices(unitSelect, [], 'value', 'label', 'Error al cargar', true, null);
                componentSelect.disabled = false;
                unitSelect.disabled = false;
            }
        }

        // Agregar listener al cambio de categoría
        categorySelect.addEventListener('change', function () {
            console.log('Categoría cambiada a:', this.value);
            fetchForCategory(this.value);
        });

        // Cargar inicial si ya hay una categoría seleccionada
        const initialCat = (categorySelect.value || '').trim();
        if (initialCat) {
            console.log('Cargando datos iniciales para categoría:', initialCat);
            fetchForCategory(initialCat);
        } else {
            // Sin categoría inicial: deshabilitar componentes y unidades
            componentSelect.disabled = true;
            unitSelect.disabled = true;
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
            
            // Reinicializar Choices en la nueva tarjeta
            if (typeof window.reinitializeChoices === 'function') {
                window.reinitializeChoices(card);
            }
            
            // IMPORTANTE: Inicializar el filtrado de categoría para la nueva tarjeta
            handleCategoryChange(card);
            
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
        const cards = qsa(container, '#specList .spec-card, [data-spec-list] [data-spec-item]');
        return cards.map(card => {
            const idComponente = ((qs(card, 'select[name="idComponente"], select[name*="idComponente"]') || {}).value || '').trim();
            const valor = ((qs(card, 'input[name="valorEspecificacion"], input[name*="valorEspecificacion"]') || {}).value || '').trim();
            const idUnidad = ((qs(card, 'select[name="idUnidad"], select[name*="idUnidad"]') || {}).value || '').trim();
            return {
                idComponente: idComponente ? parseInt(idComponente, 10) : null,
                valorEspecificacion: valor || null,
                idUnidad: idUnidad ? parseInt(idUnidad, 10) : null
            };
        }).filter(it => it.idComponente && it.valorEspecificacion);
    }

    function getAppsData(container) {
        const cards = qsa(container, '#appList .app-card, [data-app-list] [data-app-item]');
        return cards.map(card => {
            const idAplicativo = ((qs(card, 'select[name="idAplicativo"], select[name*="idAplicativo"]') || {}).value || '').trim();
            const version = ((qs(card, 'input[name="versionInstalacion"], input[name*="versionInstalacion"]') || {}).value || '').trim();
            return {
                idAplicativo: idAplicativo ? parseInt(idAplicativo, 10) : null,
                versionInstalacion: version || null
            };
        }).filter(it => it.idAplicativo);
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
                        btnNext.textContent = isLast ? 'Guardar' : 'Siguiente';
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
                const appsData = getAppsData(form);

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

            const btnPrev = qs(container, '#btnWizardPrevEquipo');
            const btnNext = qs(container, '#btnWizardNextEquipo');
            
            const wizard = initWizard(form, [
                '#step-equipo-activo', 
                '#step-equipo-especificaciones', 
                '#step-equipo-aplicativos'
            ], {
                onChange(current, total) {
                    if (btnPrev) btnPrev.style.display = current > 0 ? '' : 'none';
                    if (btnNext) {
                        const isLast = current === total - 1;
                        btnNext.textContent = isLast ? 'Guardar' : 'Siguiente';
                        btnNext.setAttribute('aria-label', isLast ? 'Guardar' : 'Siguiente');
                    }
                }
            });

            if (typeof window.reinitializeChoices === 'function') {
                try { window.reinitializeChoices(container); } catch (_) {}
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
                const appsData = getAppsData(form);
                
                let specsInput = form.querySelector('input[name="especificacionesJson"]');
                if (!specsInput) {
                    specsInput = document.createElement('input');
                    specsInput.type = 'hidden';
                    specsInput.name = 'especificacionesJson';
                    form.appendChild(specsInput);
                }
                specsInput.value = specsData.length ? JSON.stringify(specsData) : '';
                
                let appsInput = form.querySelector('input[name="instalacionesJson"]');
                if (!appsInput) {
                    appsInput = document.createElement('input');
                    appsInput.type = 'hidden';
                    appsInput.name = 'instalacionesJson';
                    form.appendChild(appsInput);
                }
                appsInput.value = appsData.length ? JSON.stringify(appsData) : '';
                
                console.log('Enviando formulario de edición con:', { specsData, appsData });
                form.submit();
            }
        }
    };

    window.EquipoForm = EquipoForm;
})();