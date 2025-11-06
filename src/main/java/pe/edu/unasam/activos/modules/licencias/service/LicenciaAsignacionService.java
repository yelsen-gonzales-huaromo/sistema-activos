package pe.edu.unasam.activos.modules.licencias.service;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.domain.AsignacionActivo;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.activos.repository.AsignacionActivoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;
import org.springframework.stereotype.Service;

@Service
@Transactional
@RequiredArgsConstructor
public class LicenciaAsignacionService {

    private final LicenciaRepository licenciaRepository;
    private final OficinaRepository oficinaRepository;
    private final AsignacionActivoRepository asignacionActivoRepository;

    public AsignacionActivo asignar(Integer licenciaId, Integer oficinaId, Integer cantidad, String observacion) {
        if (cantidad == null || cantidad <= 0) {
            throw new BusinessException("La cantidad a asignar debe ser mayor a 0.");
        }

        // Bloqueo pesimista para evitar asignaciones concurrentes que dejen stock
        // negativo
        Licencia licencia = licenciaRepository.findByIdForUpdate(licenciaId)
                .orElseThrow(() -> new NotFoundException("Licencia no encontrada"));
        Oficina oficina = oficinaRepository.findById(oficinaId)
                .orElseThrow(() -> new NotFoundException("Oficina no encontrada"));

        // Validar estado de la licencia
        if (licencia.getEstadoLicencia() == null
                || licencia.getEstadoLicencia() != pe.edu.unasam.activos.common.enums.EstadoLicencia.ACTIVO) {
            throw new BusinessException("La licencia no está activa y no puede asignarse.");
        }

        Integer disponible = licencia.getCantidadDisponible() != null ? licencia.getCantidadDisponible() : 0;
        if (disponible < cantidad) {
            throw new BusinessException("No hay stock suficiente. Disponible: " + disponible);
        }

        licencia.setCantidadDisponible(disponible - cantidad);
        licenciaRepository.save(licencia);

        AsignacionActivo asignacion = AsignacionActivo.builder()
                .activo(licencia.getActivo())
                .oficina(oficina)
                .cantidadAsignacion(cantidad)
                .estadoAsignacion(EstadoAsignacion.ASIGNADO)
                .fechaAsignacion(LocalDate.now())
                .build();

        return asignacionActivoRepository.save(asignacion);
    }
}
