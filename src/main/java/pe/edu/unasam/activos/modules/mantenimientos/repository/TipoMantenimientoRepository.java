package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.TipoMantenimiento;
import java.util.Optional;

@Repository
public interface TipoMantenimientoRepository extends JpaRepository<TipoMantenimiento, Integer> {
    
    Optional<TipoMantenimiento> findByTipoMantenimiento(String tipoMantenimiento);

    boolean existsByTipoMantenimiento(String tipoMantenimiento);

    Page<TipoMantenimiento> findByTipoMantenimientoContainingIgnoreCase(String tipoMantenimiento, Pageable pageable);
}
