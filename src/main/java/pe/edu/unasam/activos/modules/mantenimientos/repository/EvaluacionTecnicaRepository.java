package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.EvaluacionTecnica;

import java.util.Optional;

@Repository
public interface EvaluacionTecnicaRepository extends JpaRepository<EvaluacionTecnica, Integer> {
    
    Optional<EvaluacionTecnica> findByMantenimiento_IdMantenimiento(Integer idMantenimiento);
}
