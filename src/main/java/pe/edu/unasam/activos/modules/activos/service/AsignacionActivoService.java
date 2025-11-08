package pe.edu.unasam.activos.modules.activos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import pe.edu.unasam.activos.modules.activos.repository.AsignacionActivoRepository;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AsignacionActivoService {

    private final AsignacionActivoRepository asignacionActivoRepository;
    
    public String obtenerNombreOficinaActualPorActivo(Integer idActivo) {
        if (idActivo == null) return null;
        return asignacionActivoRepository
                .findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
                        idActivo, EstadoAsignacion.ASIGNADO)
                .map(aa -> aa.getOficina() != null ? aa.getOficina().getNombreOficina() : null)
                .orElse(null);
    }
}
