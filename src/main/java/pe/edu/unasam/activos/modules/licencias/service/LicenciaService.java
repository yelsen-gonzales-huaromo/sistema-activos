package pe.edu.unasam.activos.modules.licencias.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

        Activo activo = activoRepository.findById(request.getIdActivo())
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));

        var aplicativo = (request.getIdAplicativo() != null)
                ? aplicativoRepository.findById(request.getIdAplicativo())
                        .orElseThrow(() -> new NotFoundException(
                                "Aplicativo no encontrado con ID: " + request.getIdAplicativo()))
                : null;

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
        String nombreTipoAplicativo = null;
        String nombreOficina = null;
        if (aplicativo != null) {
            nombreAplicativo = aplicativo.getNombreAplicativo();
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
        if (activo != null && activo.getIdActivo() != null) {
            try {
                var opt = asignacionActivoRepository
                        .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                                activo.getIdActivo(), pe.edu.unasam.activos.common.enums.EstadoAsignacion.ASIGNADO);
                if (opt.isPresent() && opt.get().getOficina() != null) {
                    nombreOficina = opt.get().getOficina().getNombreOficina();
                }
            } catch (Exception ignored) {
                nombreOficina = null;
            }
        }

        return LicenciaDTO.Response.builder()
                .idLicencia(licencia.getIdLicencia())
                .claveLicencia(licencia.getClaveLicencia())
                .cantidadLicencia(licencia.getCantidadLicencia())
                .cantidadDisponible(licencia.getCantidadDisponible())
                .tipoLicencia(tipoLicencia != null ? tipoLicencia.getTipoLicencia() : null)
                .nombreAplicativo(nombreAplicativo)
                .nombreTipoAplicativo(nombreTipoAplicativo)
                .fechaAdquisicionActivo(activo != null ? activo.getFechaAdquisicion() : null)
                .fechaExpiracionActivo(activo != null ? activo.getFechaExpiracion() : null)
                .estadoLicencia(licencia.getEstadoLicencia())
                .nombreOficina(nombreOficina)
                .build();
    }
}
