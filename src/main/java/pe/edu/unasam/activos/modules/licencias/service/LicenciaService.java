package pe.edu.unasam.activos.modules.licencias.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.LazyInitializationException;

import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.dto.LicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class LicenciaService {

    private final LicenciaRepository licenciaRepository;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final ActivoRepository activoRepository;
    private final pe.edu.unasam.activos.modules.activos.repository.AsignacionActivoRepository asignacionActivoRepository;
    private final AplicativoRepository aplicativoRepository;

    @Transactional(readOnly = true)
    public Page<LicenciaDTO.Response> getAllLicencias(Pageable pageable) {
        return licenciaRepository.findAll(pageable).map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public Page<LicenciaDTO.Response> getAllLicencias(String query, EstadoLicencia estado, Pageable pageable) {
        return licenciaRepository.findAllWithFilters(query, estado, null, pageable).map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public Page<LicenciaDTO.Response> getAllLicencias(String query, EstadoLicencia estado, Integer tipoLicenciaId,
            Pageable pageable) {
        return licenciaRepository.findAllWithFilters(query, estado, tipoLicenciaId, pageable).map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public List<LicenciaDTO.Response> getDisponiblesByAplicativoId(Integer idAplicativo) {
        if (idAplicativo == null) {
            return java.util.Collections.emptyList();
        }
        // Obtener licencias disponibles para el aplicativo
        List<Licencia> disponibles = licenciaRepository
                .findDisponiblesByAplicativo(idAplicativo, EstadoLicencia.ACTIVO);

        // Si el aplicativo no requiere licencia, garantizar una licencia Open Source de
        // referencia
        try {
            var appOpt = aplicativoRepository.findById(idAplicativo);
            if (appOpt.isPresent()) {
                var app = appOpt.get();
                Boolean requiereLicencia = null;
                try {
                    requiereLicencia = app.getTipoAplicativo() != null ? app.getTipoAplicativo().getRequiereLicencia()
                            : null;
                } catch (org.hibernate.LazyInitializationException ex) {
                    // ignorar y tratar como no requiere si no cargó
                }
                if (Boolean.FALSE.equals(requiereLicencia)) {
                    Licencia libre = ensureLibrePorAplicativo(idAplicativo);
                    if (libre != null) {
                        // Evitar duplicados
                        boolean exists = disponibles.stream()
                                .anyMatch(l -> l.getIdLicencia().equals(libre.getIdLicencia()));
                        if (!exists) {
                            disponibles.add(libre);
                        }
                    }
                }
            }
        } catch (Exception e) {
            // No bloquear la respuesta si hay error en asegurar licencia libre
        }

        return disponibles.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LicenciaDTO.Response getLicenciaById(Integer id) {
        return licenciaRepository.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + id));
    }

    public LicenciaDTO.Response createLicencia(LicenciaDTO.Request request) {
        TipoLicencia tipoLicencia = tipoLicenciaRepository.findById(request.getIdTipoLicencia())
                .orElseThrow(() -> new NotFoundException(
                        "Tipo de licencia no encontrado con ID: " + request.getIdTipoLicencia()));

        var aplicativo = (request.getIdAplicativo() != null)
                ? aplicativoRepository.findById(request.getIdAplicativo())
                        .orElseThrow(() -> new NotFoundException(
                                "Aplicativo no encontrado con ID: " + request.getIdAplicativo()))
                : null;

        boolean esLibre = tipoLicencia.getTipoLicencia() != null
                && tipoLicencia.getTipoLicencia().equalsIgnoreCase("Open Source");

        Activo activo = null;
        if (!esLibre) {
            activo = activoRepository.findById(request.getIdActivo())
                    .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));
        }

        Licencia licencia = new Licencia();
        // Clave: si es libre y no se envía, usar simbólica SIN-CLAVE-{idAplicativo}
        String claveReq = request.getClaveLicencia();
        if (esLibre && (claveReq == null || claveReq.trim().isEmpty())) {
            String sufijo = (aplicativo != null && aplicativo.getIdAplicativo() != null)
                    ? aplicativo.getIdAplicativo().toString()
                    : "GEN";
            claveReq = "SIN-CLAVE-" + sufijo;
        }
        licencia.setClaveLicencia(claveReq);

        if (esLibre) {
            licencia.setCantidadLicencia(0);
            licencia.setCantidadDisponible(0);
        } else {
            licencia.setCantidadLicencia(request.getCantidadLicencia());
            licencia.setCantidadDisponible(request.getCantidadLicencia());
        }

        licencia.setTipoLicencia(tipoLicencia);
        licencia.setActivo(activo); // nulo si es libre
        licencia.setAplicativo(aplicativo);
        licencia.setEstadoLicencia(EstadoLicencia.ACTIVO);

        return convertToDto(licenciaRepository.save(licencia));
    }

    public LicenciaDTO.Response updateLicencia(Integer id, LicenciaDTO.Request request) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + id));

        TipoLicencia tipoLicencia = tipoLicenciaRepository.findById(request.getIdTipoLicencia())
                .orElseThrow(() -> new NotFoundException(
                        "Tipo de licencia no encontrado con ID: " + request.getIdTipoLicencia()));

        // Si no se envía idActivo desde el formulario, conservar el actual
        boolean esLibre = tipoLicencia.getTipoLicencia() != null
                && tipoLicencia.getTipoLicencia().equalsIgnoreCase("Open Source");

        Activo activo = null;
        if (!esLibre) {
            if (request.getIdActivo() != null) {
                activo = activoRepository.findById(request.getIdActivo())
                        .orElseThrow(
                                () -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));
            } else {
                activo = licencia.getActivo();
            }
        } // si es libre, mantener activo en null

        // Si no se envía idAplicativo, mantener el actual
        var aplicativo = (request.getIdAplicativo() != null)
                ? aplicativoRepository.findById(request.getIdAplicativo())
                        .orElseThrow(() -> new NotFoundException(
                                "Aplicativo no encontrado con ID: " + request.getIdAplicativo()))
                : licencia.getAplicativo();

        Integer nuevaCantidad = request.getCantidadLicencia();
        Integer disponibleActual = licencia.getCantidadDisponible() != null ? licencia.getCantidadDisponible() : 0;
        String claveReq = request.getClaveLicencia();
        if (esLibre && (claveReq == null || claveReq.trim().isEmpty())) {
            String sufijo = (aplicativo != null && aplicativo.getIdAplicativo() != null)
                    ? aplicativo.getIdAplicativo().toString()
                    : "GEN";
            claveReq = "SIN-CLAVE-" + sufijo;
        }
        licencia.setClaveLicencia(claveReq);
        if (esLibre) {
            licencia.setCantidadLicencia(0);
            licencia.setCantidadDisponible(0);
        } else {
            licencia.setCantidadLicencia(nuevaCantidad);
            licencia.setCantidadDisponible(Math.min(disponibleActual, nuevaCantidad));
        }
        licencia.setTipoLicencia(tipoLicencia);
        licencia.setActivo(activo);
        licencia.setAplicativo(aplicativo);
        licencia.setEstadoLicencia(EstadoLicencia.ACTIVO);

        return convertToDto(licenciaRepository.save(licencia));
    }

    public void deleteLicencia(Integer id) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + id));
        licenciaRepository.deleteById(licencia.getIdLicencia());
    }

    public LicenciaDTO.Response toggleEstado(Integer id) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + id));
        EstadoLicencia actual = licencia.getEstadoLicencia();
        licencia.setEstadoLicencia(actual == EstadoLicencia.ACTIVO ? EstadoLicencia.SUSPENDIDO : EstadoLicencia.ACTIVO);
        return convertToDto(licenciaRepository.save(licencia));
    }

    /**
     * Consume una unidad disponible de la licencia indicada. Si la disponibilidad
     * llega a 0, cambia el estado a SUSPENDIDO.
     * Usa bloqueo pesimista para evitar condiciones de carrera.
     */
    public LicenciaDTO.Response consumirUnidad(Integer idLicencia) {
        if (idLicencia == null) {
            throw new BusinessException("Debe seleccionar una licencia para consumir.");
        }
        Licencia licencia = licenciaRepository.findByIdForUpdate(idLicencia)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + idLicencia));

        // No consumir unidades para licencias de tipo Open Source (gratuitas)
        try {
            String tipoNombre = licencia.getTipoLicencia() != null ? licencia.getTipoLicencia().getTipoLicencia()
                    : null;
            if (tipoNombre != null && tipoNombre.equalsIgnoreCase("Open Source")) {
                return convertToDto(licencia);
            }
        } catch (org.hibernate.LazyInitializationException ex) {
            // si no está disponible el tipo, continuar con la lógica estándar
        }

        if (licencia.getEstadoLicencia() != EstadoLicencia.ACTIVO) {
            throw new BusinessException("La licencia no está activa.");
        }
        Integer disponible = licencia.getCantidadDisponible() != null ? licencia.getCantidadDisponible() : 0;
        if (disponible <= 0) {
            throw new BusinessException("No hay unidades disponibles para la licencia seleccionada.");
        }

        int nuevoDisponible = disponible - 1;
        licencia.setCantidadDisponible(nuevoDisponible);
        if (nuevoDisponible == 0) {
            licencia.setEstadoLicencia(EstadoLicencia.SUSPENDIDO);
        }
        return convertToDto(licenciaRepository.save(licencia));
    }

    /**
     * Libera (devuelve) una unidad de la licencia indicada. Si la disponibilidad
     * pasa a ser mayor que 0, asegura que el estado quede en ACTIVO.
     * Usa bloqueo pesimista para evitar condiciones de carrera.
     */
    public LicenciaDTO.Response liberarUnidad(Integer idLicencia) {
        if (idLicencia == null) {
            throw new BusinessException("Debe seleccionar una licencia para liberar.");
        }
        Licencia licencia = licenciaRepository.findByIdForUpdate(idLicencia)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + idLicencia));

        // No alterar disponibilidad para licencias de tipo Open Source (gratuitas)
        try {
            String tipoNombre = licencia.getTipoLicencia() != null ? licencia.getTipoLicencia().getTipoLicencia()
                    : null;
            if (tipoNombre != null && tipoNombre.equalsIgnoreCase("Open Source")) {
                return convertToDto(licencia);
            }
        } catch (org.hibernate.LazyInitializationException ex) {
            // si no está disponible el tipo, continuar con la lógica estándar
        }

        Integer disponible = licencia.getCantidadDisponible() != null ? licencia.getCantidadDisponible() : 0;
        Integer total = licencia.getCantidadLicencia() != null ? licencia.getCantidadLicencia() : 0;

        int nuevoDisponible = disponible + 1;
        if (total > 0 && nuevoDisponible > total) {
            nuevoDisponible = total;
        }
        licencia.setCantidadDisponible(nuevoDisponible);

        if (nuevoDisponible > 0) {
            licencia.setEstadoLicencia(EstadoLicencia.ACTIVO);
        }

        return convertToDto(licenciaRepository.save(licencia));
    }

    /**
     * Asegura que exista una licencia de tipo "Open Source" para el aplicativo
     * indicado.
     * Si no existe, la crea con clave sintética y estado ACTIVO.
     * Para evitar interferir con disponibilidad, se guarda sin activo asociado.
     */
    public Licencia ensureLibrePorAplicativo(Integer idAplicativo) {
        if (idAplicativo == null)
            return null;
        // Si ya existe, devolverla
        var existente = licenciaRepository.findByAplicativoAndTipoNombre(idAplicativo, "Open Source");
        if (existente.isPresent())
            return existente.get();

        // Obtener tipo "Open Source"
        var tipoLibre = tipoLicenciaRepository.findByTipoLicencia("Open Source")
                .orElseThrow(() -> new NotFoundException("Tipo de licencia 'Open Source' no encontrado"));
        var app = aplicativoRepository.findById(idAplicativo)
                .orElseThrow(() -> new NotFoundException("Aplicativo no encontrado con ID: " + idAplicativo));

        // Para crear una licencia libre, necesitamos un activo base.
        // Usamos el del aplicativo como fallback si no hay uno específico para licencias.
        Activo activoBase = activoRepository.findAll().stream()
                .filter(a -> "ACTIVO_BASE_LICENCIAS".equalsIgnoreCase(String.valueOf(a.getObservaciones())))
                .findFirst().orElse(app.getActivo());

        // Clave simbólica (no requiere derivación del nombre)
        String clave = "SIN-CLAVE-" + idAplicativo;

        Licencia nueva = Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(0)
                .cantidadDisponible(0)
                .estadoLicencia(EstadoLicencia.ACTIVO)
                .aplicativo(app)
                .tipoLicencia(tipoLibre)
                .activo(activoBase)
                .build();
        return licenciaRepository.save(nueva);
    }

    private LicenciaDTO.Response convertToDto(Licencia licencia) {

        final var aplicativo = licencia.getAplicativo();
        final var activo = licencia.getActivo();
        final var tipoLicencia = licencia.getTipoLicencia();

        String nombreAplicativo = null;
        String rutaImagenAplicativo = null;
        String nombreTipoAplicativo = null;
        String nombreOficina = null;
        String nombreOrigen = null;
        String nombreProveedor = null;
        LocalDate fechaAdq = null;
        LocalDate fechaExp = null;
        BigDecimal precio = null;
        String rutaDoc = null;
        String observaciones = null;
        if (aplicativo != null) {
            nombreAplicativo = aplicativo.getNombreAplicativo();
            try {
                if (activo != null) {
                    rutaImagenAplicativo = activo.getRutaImagen();
                }
            } catch (LazyInitializationException ex) {

            }
            try {
                var tipoApl = aplicativo.getTipoAplicativo();
                if (tipoApl != null) {
                    nombreTipoAplicativo = tipoApl.getTipoAplicativo();
                }
            } catch (LazyInitializationException ex) {
                nombreTipoAplicativo = null;
            }
        }

        if (activo != null) {
            Integer idAct = null;
            try {
                idAct = activo.getIdActivo();
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                idAct = null;
            }
            if (idAct != null) {
                try {
                    var opt = asignacionActivoRepository
                            .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                                    idAct, EstadoAsignacion.ASIGNADO);
                    if (opt.isPresent() && opt.get().getOficina() != null) {
                        nombreOficina = opt.get().getOficina().getNombreOficina();
                    }
                } catch (Exception ignored) {
                    nombreOficina = null;
                }
            }
            try {
                if (activo.getOrigen() != null) {
                    nombreOrigen = activo.getOrigen().getNombreOrigen();
                }
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                nombreOrigen = null;
            }
            try {
                if (activo.getProveedor() != null) {
                    nombreProveedor = activo.getProveedor().getNombreProveedor();
                }
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                nombreProveedor = null;
            }
            // Lectura segura de propiedades del activo que podrían inicializar el proxy
            try {
                fechaAdq = activo.getFechaAdquisicion();
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                fechaAdq = null;
            }
            try {
                fechaExp = activo.getFechaExpiracion();
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                fechaExp = null;
            }
            try {
                precio = activo.getPrecioActivo();
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                precio = null;
            }
            try {
                rutaDoc = activo.getRutaDocumento();
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                rutaDoc = null;
            }
            try {
                observaciones = activo.getObservaciones();
            } catch (LazyInitializationException | EntityNotFoundException ignored) {
                observaciones = null;
            }
        }

        return LicenciaDTO.Response.builder()
                .idLicencia(licencia.getIdLicencia())
                .claveLicencia(licencia.getClaveLicencia())
                .cantidadLicencia(licencia.getCantidadLicencia())
                .cantidadDisponible(licencia.getCantidadDisponible())
                .tipoLicencia(tipoLicencia != null ? tipoLicencia.getTipoLicencia() : null)
                .nombreAplicativo(nombreAplicativo)
                .rutaImagenAplicativo(rutaImagenAplicativo)
                .nombreTipoAplicativo(nombreTipoAplicativo)
                .nombreOrigen(nombreOrigen)
                .nombreProveedor(nombreProveedor)
                .fechaAdquisicionActivo(fechaAdq)
                .fechaExpiracionActivo(fechaExp)
                .precioActivo(precio)
                .rutaDocumentoActivo(rutaDoc)
                .observacionesActivo(observaciones)
                .estadoLicencia(licencia.getEstadoLicencia())
                .nombreOficina(nombreOficina)
                .build();
    }

    // Helpers para controladores: listado y agregaciones reutilizables
    @Transactional(readOnly = true)
    public List<Licencia> listarTodasConRelaciones() {
        return licenciaRepository.findAllWithRelations();
    }

    @Transactional(readOnly = true)
    public Map<Integer, String> mapLicenciasPorAplicativoIds(Set<Integer> appIds) {
        if (appIds == null || appIds.isEmpty()) {
            return Collections.emptyMap();
        }
        var licencias = licenciaRepository.findAllWithRelations();
        return licencias.stream()
                .filter(l -> l.getAplicativo() != null && l.getTipoLicencia() != null
                        && appIds.contains(l.getAplicativo().getIdAplicativo()))
                .collect(Collectors.toMap(
                        l -> l.getAplicativo().getIdAplicativo(),
                        l -> l.getTipoLicencia().getTipoLicencia(),
                        (a, b) -> a));
    }

    @Transactional(readOnly = true)
    public Map<Integer, String> mapLicenciasPorAplicativos(
            Collection<Aplicativo> aplicativos) {
        if (aplicativos == null || aplicativos.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Integer> appIds = aplicativos.stream()
                .map(Aplicativo::getIdAplicativo)
                .collect(Collectors.toSet());
        return mapLicenciasPorAplicativoIds(appIds);
    }
}
