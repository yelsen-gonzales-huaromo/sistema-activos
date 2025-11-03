// WizardPro: controlador de pasos sin dependencias con progress bar continuo
// Uso: new WizardPro('#wizardPro', { steps: ['step-a','step-b'], onBeforeNext: (index) => true, onChange: (index)=>{} })
(function (global) {
  function qs(el) { return (typeof el === 'string') ? document.querySelector(el) : el; }

  function WizardPro(container, opts) {
    this.el = qs(container);
    this.opts = opts || {};
    this.items = Array.from(this.el.querySelectorAll('[data-target]'));
    this.steps = this.opts.steps || this.items.map(function (li) { return li.getAttribute('data-target'); });
    this.contentEls = this.steps.map(function (id) { return document.getElementById(id); });
    this.index = 0;

    // Accesibilidad básica
    if (this.el) this.el.setAttribute('role', 'navigation');
    var self = this;
    this.items.forEach(function (li, i) {
      li.setAttribute('role', 'tab');
      li.setAttribute('aria-controls', self.steps[i]);
      li.setAttribute('tabindex', i === 0 ? '0' : '-1');
    });

    this.items.forEach(function (li, i) {
      li.addEventListener('click', function (e) {
        e.preventDefault();
        self.goTo(i);
      });
    });

    // Navegación por teclado
    this.el.addEventListener('keydown', function (e) {
      if (e.key === 'ArrowRight') { e.preventDefault(); self.next(); }
      else if (e.key === 'ArrowLeft') { e.preventDefault(); self.prev(); }
      else if (e.key === 'Home') { e.preventDefault(); self.goTo(0); }
      else if (e.key === 'End') { e.preventDefault(); self.goTo(self.steps.length - 1); }
    });

    this.refresh();
  }

  WizardPro.prototype.goTo = function (i) {
    if (i < 0 || i >= this.steps.length) return;
    // Validación al avanzar
    if (i > this.index && typeof this.opts.onBeforeNext === 'function') {
      var ok = this.opts.onBeforeNext(this.index);
      if (!ok) return;
    }
    this.index = i;
    this.refresh();
    if (typeof this.opts.onChange === 'function') this.opts.onChange(this.index);
    // Enfocar el paso activo
    try { this.items[this.index].focus(); } catch { }
  };

  WizardPro.prototype.next = function () { this.goTo(this.index + 1); };
  WizardPro.prototype.prev = function () { this.goTo(this.index - 1); };
  WizardPro.prototype.getIndex = function () { return this.index; };
  WizardPro.prototype.getTotalSteps = function () { return this.steps.length; };
  WizardPro.prototype.reset = function () {
    this.index = 0;
    this.items.forEach(function (li) { li.classList.remove('is-done'); });
    this.refresh();
  };

  WizardPro.prototype.refresh = function () {
    var self = this;
    var stepsContainer = this.el.querySelector('.wizard-steps');

    // Actualizar clases de los pasos
    this.items.forEach(function (li, i) {
      li.classList.toggle('is-active', i === self.index);
      li.classList.toggle('is-done', i < self.index);

      if (i === self.index) {
        li.setAttribute('aria-current', 'step');
        li.setAttribute('tabindex', '0');
      } else {
        li.removeAttribute('aria-current');
        li.setAttribute('tabindex', '-1');
      }
    });

    // Mostrar/ocultar contenido
    this.contentEls.forEach(function (c, i) {
      if (!c) return;
      c.style.display = (i === self.index) ? 'block' : 'none';
      c.setAttribute('aria-hidden', i === self.index ? 'false' : 'true');
    });

    // Calcular progreso para la barra continua
    if (stepsContainer) {
      var totalSteps = this.steps.length;

      if (totalSteps <= 1) {
        // Caso trivial: mostrar gradiente completo para consistencia visual
        stepsContainer.style.setProperty('--wp-green', '0%');
        stepsContainer.style.setProperty('--wp-gradient', '100%');
      } else {
        // Ancho total disponible para la barra (descontando los nodos de inicio y fin)
        var totalWidth = 100; // porcentaje
        
        // Ancho de cada segmento entre nodos
        var segmentWidth = totalWidth / (totalSteps - 1);

        if (this.index === 0) {
          // Primer paso: sin progreso
          stepsContainer.style.setProperty('--wp-green', '0%');
          stepsContainer.style.setProperty('--wp-gradient', '0%');
        } else if (this.index === totalSteps - 1) {
          // Último paso: gradiente completo de verde a azul
          stepsContainer.style.setProperty('--wp-green', '0%');
          stepsContainer.style.setProperty('--wp-gradient', totalWidth + '%');
        } else {
          // Pasos intermedios: verde hasta el paso anterior + gradiente hasta el actual
          var greenWidth = segmentWidth * (this.index - 1);
          var gradientWidth = segmentWidth;

          stepsContainer.style.setProperty('--wp-green', greenWidth + '%');
          stepsContainer.style.setProperty('--wp-gradient', gradientWidth + '%');
        }
      }
    }
  };

  global.WizardPro = WizardPro;
})(window);