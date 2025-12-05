package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.ConfiguracionMantenimiento;

@Repository
public interface ConfiguracionMantenimientoRepository extends JpaRepository<ConfiguracionMantenimiento, Integer> {

}
