package pe.edu.unasam.activos.modules.licencias.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.LazyInitializationException;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.dto.LicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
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
        return licenciaRepository
                .findDisponiblesByAplicativo(idAplicativo, EstadoLicencia.ACTIVO)
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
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

        Activo activo = activoRepository.findById(request.getIdActivo())
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));

        var aplicativo = (request.getIdAplicativo() != null)
                ? aplicativoRepository.findById(request.getIdAplicativo())
                        .orElseThrow(() -> new NotFoundException(
                                "Aplicativo no encontrado con ID: " + request.getIdAplicativo()))
                : null;

        Licencia licencia = new Licencia();
        licencia.setClaveLicencia(request.getClaveLicencia());
        licencia.setCantidadLicencia(request.getCantidadLicencia());
        licencia.setCantidadDisponible(request.getCantidadLicencia());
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

        // Si no se envía idActivo desde el formulario, conservar el actual
        Activo activo = null;
        if (request.getIdActivo() != null) {
            activo = activoRepository.findById(request.getIdActivo())
                    .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));
        } else {
            activo = licencia.getActivo();
        }

        // Si no se envía idAplicativo, mantener el actual
        var aplicativo = (request.getIdAplicativo() != null)
                ? aplicativoRepository.findById(request.getIdAplicativo())
                        .orElseThrow(() -> new NotFoundException(
                                "Aplicativo no encontrado con ID: " + request.getIdAplicativo()))
                : licencia.getAplicativo();

        Integer nuevaCantidad = request.getCantidadLicencia();
        Integer disponibleActual = licencia.getCantidadDisponible() != null ? licencia.getCantidadDisponible() : 0;
        licencia.setClaveLicencia(request.getClaveLicencia());
        licencia.setCantidadLicencia(nuevaCantidad);
        licencia.setCantidadDisponible(Math.min(disponibleActual, nuevaCantidad));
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
        // Variables seguras para campos del activo que podrían lanzar EntityNotFound
        LocalDate fechaAdq = null;
        LocalDate fechaExp = null;
        BigDecimal precio = null;
        String rutaDoc = null;
        String observaciones = null;
        if (aplicativo != null) {
            nombreAplicativo = aplicativo.getNombreAplicativo();
            // Preferir la imagen del activo si existe; si no, usar la del aplicativo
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

        // Resolver oficina actual del activo (ASIGNADO y sin fecha de devolución)
        if (activo != null) {
            Integer idAct = null;
            try {
                idAct = activo.getIdActivo();
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                idAct = null;
            }
            if (idAct != null) {
                try {
                    var opt = asignacionActivoRepository
                            .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                                    idAct, pe.edu.unasam.activos.common.enums.EstadoAsignacion.ASIGNADO);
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
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                nombreOrigen = null;
            }
            try {
                if (activo.getProveedor() != null) {
                    nombreProveedor = activo.getProveedor().getNombreProveedor();
                }
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                nombreProveedor = null;
            }
            // Lectura segura de propiedades del activo que podrían inicializar el proxy
            try {
                fechaAdq = activo.getFechaAdquisicion();
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                fechaAdq = null;
            }
            try {
                fechaExp = activo.getFechaExpiracion();
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                fechaExp = null;
            }
            try {
                precio = activo.getPrecioActivo();
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                precio = null;
            }
            try {
                rutaDoc = activo.getRutaDocumento();
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                rutaDoc = null;
            }
            try {
                observaciones = activo.getObservaciones();
            } catch (LazyInitializationException | jakarta.persistence.EntityNotFoundException ignored) {
                observaciones = null;
            }
        }

        // La oficina actual se obtiene desde la última asignación del activo.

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
    public java.util.List<Licencia> listarTodasConRelaciones() {
        return licenciaRepository.findAllWithRelations();
    }

    @Transactional(readOnly = true)
    public java.util.Map<Integer, String> mapLicenciasPorAplicativoIds(java.util.Set<Integer> appIds) {
        if (appIds == null || appIds.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        var licencias = licenciaRepository.findAllWithRelations();
        return licencias.stream()
                .filter(l -> l.getAplicativo() != null && l.getTipoLicencia() != null
                        && appIds.contains(l.getAplicativo().getIdAplicativo()))
                .collect(java.util.stream.Collectors.toMap(
                        l -> l.getAplicativo().getIdAplicativo(),
                        l -> l.getTipoLicencia().getTipoLicencia(),
                        (a, b) -> a));
    }

    @Transactional(readOnly = true)
    public java.util.Map<Integer, String> mapLicenciasPorAplicativos(
            java.util.Collection<pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo> aplicativos) {
        if (aplicativos == null || aplicativos.isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        java.util.Set<Integer> appIds = aplicativos.stream()
                .map(pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo::getIdAplicativo)
                .collect(java.util.stream.Collectors.toSet());
        return mapLicenciasPorAplicativoIds(appIds);
    }
}
