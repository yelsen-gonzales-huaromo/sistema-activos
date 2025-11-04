/**
 * Choices.js Initialization - Sistema Escalable
 * 
 * USO:
 * - Base: data-choices (select simple sin búsqueda)
 * - Modificadores opcionales:
 *   · data-choices-search: Activa búsqueda
 *   · data-choices-multiple: Activa selección múltiple
 * 
 * EJEMPLOS:
 * 1. Select simple: <select data-choices>
 * 2. Select con búsqueda: <select data-choices data-choices-search>
 * 3. Select múltiple: <select data-choices data-choices-multiple multiple>
 * 4. Select múltiple con búsqueda: <select data-choices data-choices-search data-choices-multiple multiple>
 */

// Función para verificar si Choices ya está inicializado
function isChoicesInitialized(element) {
  return element.classList.contains('choices__input') ||
    element.classList.contains('choices__inner') ||
    element.parentElement?.classList.contains('choices');
}

// Función para obtener textos en español
function getSpanishTexts(element) {
  const showSelectText = element && element.hasAttribute('data-show-select-text');

  return {
    itemSelectText: showSelectText ? 'Presiona para seleccionar' : '',
    noResultsText: 'No se encontraron resultados',
    noChoicesText: 'No hay opciones disponibles',
    loadingText: 'Cargando...',
    maxItemText: (maxItemCount) => `Solo puedes agregar ${maxItemCount} elementos`
  };
}

// Función para unificar el comportamiento del input de búsqueda
function unifySearchInputBehavior(element, instance) {
  if (!element || !instance) return;

  const container = element.parentElement?.closest('.choices') || element.closest('.choices');
  if (!container) return;

  // Aplicar clase unificada para todos los inputs de búsqueda
  const addUnifiedSearchClass = () => {
    const searchInputs = container.querySelectorAll('.choices__input, .choices__input--cloned');
    searchInputs.forEach(input => {
      if (input) {
        input.classList.add('choices-unified-search');
      }
    });
  };

  // Aplicar al inicializar y cuando se muestre el dropdown
  addUnifiedSearchClass();
  element.addEventListener('showDropdown', addUnifiedSearchClass);
}

// Función principal de inicialización
function initializeChoices() {

  // Inicializar todos los elementos con data-choices
  document.querySelectorAll('[data-choices]').forEach(function (element) {
    if (isChoicesInitialized(element)) return;
    
    // Lógica profesional para placeholders: Si el select tiene un atributo 'placeholder'
    // y no tiene ya una opción vacía, la inyectamos dinámicamente.
    // Esta opción es necesaria para que la validación 'required' funcione.
    if (element.hasAttribute('placeholder') && !element.querySelector('option[value=""]')) {
      element.insertAdjacentHTML('afterbegin', '<option value=""></option>');
    }

    // Detectar modificadores
    const hasSearch = element.hasAttribute('data-choices-search');
    const isMultiple = element.hasAttribute('data-choices-multiple') || element.hasAttribute('multiple');
    // Nuevo modo: select múltiple profesional (no afecta los demás)
    const isProfessionalMulti = element.hasAttribute('data-choices-multi-pro');

    // Configuración base
    const placeholder = element.getAttribute('placeholder');
    const searchPlaceholder = element.dataset.searchPlaceholder || 'Buscar...';
    const maxItems = parseInt(element.dataset.maxItems) || -1;
    const removeButton = element.dataset.choicesRemoveButton === 'true' || isMultiple;
    const instance = new Choices(element, {
      allowHTML: true,
      removeItemButton: removeButton,
      // Para el modo profesional, el buscador sigue habilitado pero lo reubicamos al panel
      searchEnabled: hasSearch || isProfessionalMulti,
      searchChoices: hasSearch || isProfessionalMulti,
      searchFields: ['label', 'value'],
      searchPlaceholderValue: searchPlaceholder,
      shouldSort: false,
      placeholder: !!placeholder,
      placeholderValue: placeholder,
      maxItemCount: isMultiple ? maxItems : -1,
      itemSelectText: '',
      closeDropdownOnSelect: !isMultiple,
      ...getSpanishTexts(element),
    });
    // ADJUNTAR INSTANCIA PARA CONTROLAR ENABLE/DISABLE DESDE LA UI
    element.choices = instance;
    if (hasSearch || isProfessionalMulti) {
      unifySearchInputBehavior(element, instance);
    }

    // Asegurar que, al abrir el dropdown, se resalte la opción actualmente seleccionada
    element.addEventListener('showDropdown', function () {
      try {
        const container = element.closest('.choices');
        if (!container) return;
        const selectedValue = element.value;
        const choiceItems = container.querySelectorAll('[data-choice]');
        choiceItems.forEach(ci => ci.classList.remove('is-highlighted'));
        if (selectedValue !== undefined && selectedValue !== null && selectedValue !== '') {
          const selectedChoice = container.querySelector(`[data-choice][data-value="${selectedValue}"]`);
          if (selectedChoice) {
            selectedChoice.classList.add('is-highlighted');
          }
        }
      } catch (err) {
        // Evitar romper la UX si algo falla silenciosamente
        console.warn('Choices highlight sync warning:', err);
      }
    });

    // Multiselect con búsqueda: usar un input propio en el header y sincronizar con el interno de Choices
    if (isMultiple && (hasSearch || isProfessionalMulti)) {
      try {
        const container = element.closest('.choices');
        if (container) {
          container.classList.add('choices--multi', 'choices--panel');
        }

        const ensureDropdownHead = () => {
          const cont = element.closest('.choices');
          if (!cont) return null;
          const dropdown = cont.querySelector('.choices__list--dropdown, .choices__list[aria-expanded]');
          if (!dropdown) return null;
          let head = dropdown.querySelector('.choices__dropdown-head');
          if (!head) {
            head = document.createElement('div');
            head.className = 'choices__dropdown-head';
            dropdown.prepend(head);
          }
          return head;
        };

        const getInternalSearchInput = () => {
          const cont = element.closest('.choices');
          return cont?.querySelector('.choices__inner .choices__input') || null;
        };

        const ensureHeaderSearchInput = () => {
          const head = ensureDropdownHead();
          if (!head) return null;
          let headerInput = head.querySelector('.choices-search-input');
          if (!headerInput) {
            headerInput = document.createElement('input');
            headerInput.type = 'search';
            headerInput.className = 'choices-search-input';
            headerInput.placeholder = element.dataset.searchPlaceholder || 'Buscar...';
            head.appendChild(headerInput);
          }
          return headerInput;
        };

        const wireSync = () => {
          let internal = getInternalSearchInput();
          let header = ensureHeaderSearchInput();
          if (!header) return;

          // Reintentar obtener el input interno si aún no existe
          const ensureInternal = () => {
            internal = getInternalSearchInput();
            return !!internal;
          };

          // Sincronizar valor hacia el input interno y disparar eventos que Choices escucha
          const syncToInternal = () => {
            if (!ensureInternal()) return;
            try {
              internal.value = header.value;
              // Choices escucha 'input' y/o 'keyup' según el modo
              internal.dispatchEvent(new Event('input', { bubbles: true }));
              internal.dispatchEvent(new KeyboardEvent('keyup', { bubbles: true, key: 'Unidentified' }));
              // Algunos navegadores usan 'search' en inputs type=search
              internal.dispatchEvent(new Event('search', { bubbles: true }));
            } catch (_) {}

            // Filtro manual como respaldo: no interfiere con el select simple
            try {
              const cont = element.closest('.choices');
              const dropdown = cont?.querySelector('.choices__list--dropdown, .choices__list[aria-expanded]');
              const list = dropdown?.querySelector('.choices__list');
              if (dropdown && list) {
                const q = (header.value || '').toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '');
                let visibleCount = 0;
                dropdown.querySelectorAll('.choices__item--choice').forEach((node) => {
                  const text = (node.textContent || '').toLowerCase().normalize('NFD').replace(/\p{Diacritic}/gu, '');
                  const match = !q || text.includes(q);
                  node.style.display = match ? '' : 'none';
                  if (match) visibleCount++;
                });
                // Marcar estado de "sin resultados"
                cont?.classList.toggle('has-no-results', visibleCount === 0);
              }
            } catch (_) {}
          };

          header.addEventListener('input', syncToInternal);
          header.addEventListener('keyup', syncToInternal);

          // Sincronizar al abrir y enfocar
          element.addEventListener('showDropdown', () => {
            try {
              header = ensureHeaderSearchInput() || header;
              ensureInternal();
              if (header && internal) {
                header.value = internal.value || '';
                setTimeout(() => { try { header.focus(); } catch (_) {} }, 0);
              }
            } catch (_) {}
          });

          // Mantener placeholder visible cuando no hay chips seleccionados
          element.addEventListener('change', () => {
            const cont = element.closest('.choices');
            const listMultiple = cont?.querySelector('.choices__list--multiple');
            if (listMultiple) {
              const ph = element.getAttribute('placeholder') || 'Selecciona opciones';
              listMultiple.setAttribute('data-placeholder', ph);
            }
          });
        };

        wireSync();
      } catch (err) {
        console.warn('Multi profesional init warning:', err);
      }
    }
  });

  // Inicializar selects con colores (si los tienes)
  initializeChoicesWithColors();
}

function initializeChoicesWithColors() {
  document.querySelectorAll('[data-choices-innertext]').forEach(function (element) {
    if (isChoicesInitialized(element)) return;

    const removeButton = element.dataset.choicesRemoveitembutton === 'true';
    const placeholder = element.getAttribute('placeholder') || 'Selecciona una opción';

    const instance = new Choices(element, {
      allowHTML: true,
      removeItemButton: removeButton,
      searchEnabled: false,
      shouldSort: false,
      placeholder: true,
      placeholderValue: placeholder,
      itemSelectText: '',
      ...getSpanishTexts(element),
      callbackOnCreateTemplates: function (template) {
        return {
          item: function (classNames, data) {
            const option = element.querySelector(`option[value="${data.value}"]`);
            const color = option?.dataset.color || '';
            return template(
              `<div class="${classNames.item} ${data.highlighted ? classNames.highlightedState : classNames.itemSelectable}" data-item data-id="${data.id}" data-value="${data.value}" ${data.active ? 'aria-selected="true"' : ''} ${data.disabled ? 'aria-disabled="true"' : ''}>
                ${color ? `<span class="rounded-circle ${color} p-1 me-2 icon-shape" style="width:8px; height:8px"></span>` : ''}
                ${data.label}
              </div>`
            );
          },
          choice: function (classNames, data) {
            const option = element.querySelector(`option[value="${data.value}"]`);
            const color = option?.dataset.color || '';
            return template(
              `<div class="${classNames.item} ${classNames.itemChoice} ${data.disabled ? classNames.itemDisabled : classNames.itemSelectable}" data-select-text="${this.config.itemSelectText}" data-choice ${data.disabled ? 'data-choice-disabled aria-disabled="true"' : 'data-choice-selectable'} data-id="${data.id}" data-value="${data.value}">
                ${color ? `<span class="rounded-circle ${color} p-1 me-2 icon-shape" style="width:8px; height:8px"></span>` : ''}
                ${data.label}
              </div>`
            );
          },
        };
      },
    });
    // ADJUNTAR INSTANCIA TAMBIÉN EN SELECTS CON COLORES
    element.choices = instance;
  });
}

// Inicializar cuando el DOM esté listo
if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', initializeChoices);
} else {
  // El DOM ya está cargado
  initializeChoices();
}

// Función global para reinicializar Choices en contenido dinámico
window.reinitializeChoices = initializeChoices;
