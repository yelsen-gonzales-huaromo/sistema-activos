# Especificación de Casos de Uso Críticos

## Registrar Activo
- Actor: Administrador
- Precondiciones: Proveedor y Origen existentes.
- Flujo principal:
  1. El actor ingresa datos del activo.
  2. El sistema valida campos obligatorios y unicidad de código.
  3. Se persiste `Activo` y se audita la acción.
- Postcondición: Activo creado con estado `ACTIVO`.

## Asignar Activo a Responsable/Oficina
- Actor: Administrador
- Precondiciones: Activo `ACTIVO`, Oficina valida.
- Flujo principal:
  1. El actor selecciona activo y oficina.
  2. El sistema crea `AsignacionActivo` con `estadoAsignacion=ASIGNADO`.
  3. Se actualiza vista y se registra auditoría.
- Alternativas: Devolución crea fechaDevolucion y estado `DEVUELTO`.

## Instalar Aplicativo en Equipo
- Actor: Técnico
- Precondiciones: `Licencia` disponible y `Equipo` operativo.
- Flujo principal:
  1. El actor selecciona equipo, aplicativo y licencia.
  2. El sistema valida disponibilidad y compatibilidad.
  3. Se crea `InstalacionAplicativo` con estado `INSTALADO`.
- Postcondición: Relación persistida y auditoría.

## Emitir Licencia y asociar a Aplicativo
- Actor: Administrador
- Flujo principal:
  1. Registrar `Licencia` vinculada a `Aplicativo`.
  2. Ajustar cantidades disponibles.
  3. Auditoría de creación.

## Autenticación API (Login JWT)
- Actor: ClienteSPA/Usuario
- Flujo principal:
  1. Enviar credenciales a `/api/auth/login`.
  2. El sistema valida y genera `JWT` con expiración.
  3. Responder `TokenResponse` para uso en llamadas API.
- Postcondición: Sesión stateless para API y sesión MVC si aplica.