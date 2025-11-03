"use strict";
function elementExists(e) {
  return null !== document.querySelector(e);
}

// Verificar si Stepper está disponible (en window o global)
var StepperCtor = (typeof window !== 'undefined' && (window.Stepper || window.bsStepper)) || (typeof Stepper !== 'undefined' ? Stepper : null);
if (StepperCtor) {
  var stepperForm;
  if (elementExists("#stepperForm")) {
    document.addEventListener("DOMContentLoaded", function () {
      stepperForm = new StepperCtor(document.querySelector("#stepperForm"), {
        linear: !1,
        animation: !0,
      });
      // Exponer globalmente para reutilizar desde otros scripts
      if (typeof window !== 'undefined') {
        window.stepperForm = stepperForm;
      }
    });
  } else {
    console.info('Elemento #stepperForm no encontrado. Saltando inicialización.');
  }
} else {
  console.warn('Stepper no está cargado. Saltando inicialización.');
}
