package pe.edu.unasam.activos.modules.activos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import pe.edu.unasam.activos.modules.activos.domain.AsignacionActivo;
import pe.edu.unasam.activos.modules.activos.domain.AsignacionActivoId;

import java.util.Optional;

@Repository
public interface AsignacionActivoRepository extends JpaRepository<AsignacionActivo, AsignacionActivoId> {

    Optional<AsignacionActivo> findTopByActivo_IdActivoAndEstadoAsignacionAndFechaDevolucionIsNullOrderByFechaAsignacionDesc(
            Integer idActivo, EstadoAsignacion estadoAsignacion);
}
