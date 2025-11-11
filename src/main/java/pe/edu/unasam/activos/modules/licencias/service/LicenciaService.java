package pe.edu.unasam.activos.modules.licencias.service;

import lombok.RequiredArgsConstructor;

import org.hibernate.LazyInitializationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.service.AsignacionActivoService;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.dto.LicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.InstalacionAplicativoRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class LicenciaService {

    private final LicenciaRepository licenciaRepository;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final ActivoRepository activoRepository;
    private final AsignacionActivoService asignacionActivoService;
    private final AplicativoRepository aplicativoRepository;
    private final InstalacionAplicativoRepository instalacionAplicativoRepository;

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
            return Collections.emptyList();
        }

        List<Licencia> disponibles = licenciaRepository.findDisponiblesByAplicativo(idAplicativo,
                EstadoLicencia.ACTIVO);

        try {
            var appOpt = aplicativoRepository.findById(idAplicativo);
            if (appOpt.isPresent()) {
                var app = appOpt.get();
                Boolean requiereLicencia = null;
                try {
                    requiereLicencia = app.getTipoAplicativo() != null ? app.getTipoAplicativo().getRequiereLicencia()
                            : null;
                } catch (LazyInitializationException ex) {
                }

                if (Boolean.FALSE.equals(requiereLicencia)) {
                    Licencia libre = ensureLibrePorAplicativo(idAplicativo);
                    if (libre != null) {
                        boolean exists = disponibles.stream()
                                .anyMatch(l -> l.getIdLicencia().equals(libre.getIdLicencia()));
                        if (!exists) {
                            disponibles.add(libre);
                        }
                    }
                }
            }
        } catch (Exception e) {
        }

        return disponibles.stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LicenciaDTO.Response getLicenciaById(Integer id) {
        return licenciaRepository.findById(id).map(this::convertToDto)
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
        licencia.setActivo(activo);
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
        }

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

        boolean tieneInstalaciones = false;
        try {
            java.util.List<pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativo> instalaciones =
                    instalacionAplicativoRepository.findByLicencia_IdLicencia(licencia.getIdLicencia());
            tieneInstalaciones = instalaciones != null && !instalaciones.isEmpty();
        } catch (Exception ignored) {}

        // 1. Marcar siempre como INACTIVO y poner disponibles a 0
        licencia.setEstadoLicencia(EstadoLicencia.INACTIVO);
        licencia.setCantidadDisponible(0);
        licenciaRepository.save(licencia);

        // 2. Si tiene instalaciones, no se puede eliminar. Lanzar excepción.
        if (tieneInstalaciones) {
            throw new BusinessException("La licencia no se puede eliminar porque está instalada en uno o más equipos. Se ha marcado como INACTIVA.");
        }

        // 3. Si no tiene dependencias, realizar borrado lógico (deleted_at) via @SQLDelete
        if (!tieneInstalaciones) {
            licenciaRepository.deleteById(licencia.getIdLicencia());
        }
    }

    public LicenciaDTO.Response toggleEstado(Integer id, String observacion) {
        Licencia licencia = licenciaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + id));
        EstadoLicencia actual = licencia.getEstadoLicencia();
        licencia.setEstadoLicencia(actual == EstadoLicencia.ACTIVO ? EstadoLicencia.SUSPENDIDO : EstadoLicencia.ACTIVO);

        // Guardar la observación en el activo asociado
        if (licencia.getActivo() != null) {
            licencia.getActivo().setObservaciones(observacion);
        }

        return convertToDto(licenciaRepository.save(licencia));
    }

    public LicenciaDTO.Response consumirUnidad(Integer idLicencia) {
        if (idLicencia == null) {
            throw new BusinessException("Debe seleccionar una licencia para consumir.");
        }
        Licencia licencia = licenciaRepository.findByIdForUpdate(idLicencia)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + idLicencia));

        try {
            String tipoNombre = licencia.getTipoLicencia() != null ? licencia.getTipoLicencia().getTipoLicencia()
                    : null;
            if (tipoNombre != null && tipoNombre.equalsIgnoreCase("Open Source")) {
                return convertToDto(licencia);
            }
        } catch (LazyInitializationException ex) {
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

    public LicenciaDTO.Response liberarUnidad(Integer idLicencia) {
        if (idLicencia == null) {
            throw new BusinessException("Debe seleccionar una licencia para liberar.");
        }
        Licencia licencia = licenciaRepository.findByIdForUpdate(idLicencia)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada con ID: " + idLicencia));
        try {
            String tipoNombre = licencia.getTipoLicencia() != null ? licencia.getTipoLicencia().getTipoLicencia()
                    : null;
            if (tipoNombre != null && tipoNombre.equalsIgnoreCase("Open Source")) {
                return convertToDto(licencia);
            }
        } catch (LazyInitializationException ex) {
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

    public Licencia ensureLibrePorAplicativo(Integer idAplicativo) {
        if (idAplicativo == null)
            return null;
        var existente = licenciaRepository.findByAplicativoAndTipoNombre(idAplicativo, "Open Source");
        if (existente.isPresent())
            return existente.get();

        var tipoLibre = tipoLicenciaRepository.findByTipoLicencia("Open Source")
                .orElseThrow(() -> new NotFoundException("Tipo de licencia 'Open Source' no encontrado"));
        var app = aplicativoRepository.findById(idAplicativo)
                .orElseThrow(() -> new NotFoundException("Aplicativo no encontrado con ID: " + idAplicativo));

        Activo activoBase = activoRepository.findAll().stream()
                .filter(a -> "ACTIVO_BASE_LICENCIAS".equalsIgnoreCase(String.valueOf(a.getObservaciones())))
                .findFirst().orElse(app.getActivo());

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

        var responseBuilder = LicenciaDTO.Response.builder()
                .idLicencia(licencia.getIdLicencia())
                .claveLicencia(licencia.getClaveLicencia())
                .cantidadLicencia(licencia.getCantidadLicencia())
                .cantidadDisponible(licencia.getCantidadDisponible())
                .estadoLicencia(licencia.getEstadoLicencia());

        Optional.ofNullable(licencia.getTipoLicencia()).ifPresent(tipo -> {
            responseBuilder.tipoLicencia(tipo.getTipoLicencia());
        });

        Optional.ofNullable(licencia.getAplicativo()).ifPresent(app -> {
            responseBuilder.nombreAplicativo(app.getNombreAplicativo());
            Optional.ofNullable(app.getTipoAplicativo()).ifPresent(tipoApp -> {
                responseBuilder.nombreTipoAplicativo(tipoApp.getTipoAplicativo());
            });
        });

        Optional.ofNullable(licencia.getActivo()).ifPresent(activo -> {
            try {
                responseBuilder
                        .rutaImagenAplicativo(activo.getRutaImagen())
                        .rutaDocumentoActivo(activo.getRutaDocumento())
                        .fechaAdquisicionActivo(activo.getFechaAdquisicion())
                        .fechaExpiracionActivo(activo.getFechaExpiracion())
                        .precioActivo(activo.getPrecioActivo())
                        .observacionesActivo(activo.getObservaciones());

                Optional.ofNullable(activo.getOrigen()).ifPresent(origen -> {
                    responseBuilder.nombreOrigen(origen.getNombreOrigen());
                });

                Optional.ofNullable(activo.getProveedor()).ifPresent(proveedor -> {
                    responseBuilder.nombreProveedor(proveedor.getNombreProveedor());
                });

                Integer idActivo = activo.getIdActivo();
                if (idActivo != null) {
                    responseBuilder.idOficina(asignacionActivoService.obtenerIdOficinaActualPorActivo(idActivo));
                    responseBuilder
                            .nombreOficina(asignacionActivoService.obtenerNombreOficinaActualPorActivo(idActivo));
                }

            } catch (Exception e) {
            }
        });

        return responseBuilder.build();
    }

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
