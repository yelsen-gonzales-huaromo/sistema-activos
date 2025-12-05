package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.TrabajoRealizado;

import java.util.Optional;

@Repository
public interface TrabajoRealizadoRepository extends JpaRepository<TrabajoRealizado, Integer> {
    
    Optional<TrabajoRealizado> findByMantenimiento_IdMantenimiento(Integer idMantenimiento);
}
