package pe.edu.unasam.activos.modules.activos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.domain.AsignacionActivo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.activos.repository.AsignacionActivoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;

import java.time.LocalDate;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AsignacionActivoService {

    private final AsignacionActivoRepository asignacionActivoRepository;
    private final ActivoRepository activoRepository;
    private final OficinaRepository oficinaRepository;

    public String obtenerNombreOficinaActualPorActivo(Integer idActivo) {
        if (idActivo == null) return null;
        return asignacionActivoRepository
                .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                        idActivo, EstadoAsignacion.ASIGNADO)
                .map(aa -> aa.getOficina() != null ? aa.getOficina().getNombreOficina() : null)
                .orElse(null);
    }

    public Integer obtenerIdOficinaActualPorActivo(Integer idActivo) {
        if (idActivo == null) return null;
        return asignacionActivoRepository
                .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                        idActivo, EstadoAsignacion.ASIGNADO)
                .map(aa -> aa.getOficina() != null ? aa.getOficina().getIdOficina() : null)
                .orElse(null);
    }

    @Transactional
    public void gestionarAsignacion(Integer idActivo, Integer idOficina) {
        if (idActivo == null) return;

        Activo activo = activoRepository.findById(idActivo)
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + idActivo));

        // 1. Obtener la asignación activa actual (si existe)
        var asignacionActualOpt = asignacionActivoRepository
                .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                        idActivo, EstadoAsignacion.ASIGNADO);

        Integer idOficinaActual = asignacionActualOpt
                .map(a -> a.getOficina() != null ? a.getOficina().getIdOficina() : null)
                .orElse(null);

        // 2. Determinar la acción a tomar
        boolean sinCambio = (idOficina == null && idOficinaActual == null) || (idOficina != null && idOficina.equals(idOficinaActual));
        if (sinCambio) {
            return; // No hay nada que hacer
        }

        // 3. Si hay una asignación actual, cerrarla.
        asignacionActualOpt.ifPresent(asignacionActual -> {
            asignacionActual.setEstadoAsignacion(EstadoAsignacion.DEVUELTO);
            asignacionActual.setFechaDevolucion(LocalDate.now());
            asignacionActivoRepository.save(asignacionActual);
        });

        // 4. Si se proporciona una nueva oficina, crear la nueva asignación.
        if (idOficina != null) {
            Oficina nuevaOficina = oficinaRepository.findById(idOficina)
                    .orElseThrow(() -> new NotFoundException("Oficina no encontrada con ID: " + idOficina));

            AsignacionActivo nuevaAsignacion = AsignacionActivo.builder()
                    .activo(activo)
                    .oficina(nuevaOficina)
                    .cantidadAsignacion(1) // Cantidad 1 para equipos individuales
                    .fechaAsignacion(LocalDate.now())
                    .estadoAsignacion(EstadoAsignacion.ASIGNADO)
                    .build();
            asignacionActivoRepository.save(nuevaAsignacion);
        }
        // Si idOficina es null, solo se cierra la asignación anterior, cumpliendo con la "desasignación".
    }

    @Transactional
    public void darDeBajaPorActivo(Integer idActivo) {
        if (idActivo == null) return;
        // Busca cualquier asignación que aún esté activa para este activo
        asignacionActivoRepository
                .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                        idActivo, EstadoAsignacion.ASIGNADO)
                .ifPresent(prev -> {
                    prev.setEstadoAsignacion(EstadoAsignacion.DADO_DE_BAJA);
                    prev.setFechaDevolucion(LocalDate.now());
                    asignacionActivoRepository.save(prev);
                });
    }
}
