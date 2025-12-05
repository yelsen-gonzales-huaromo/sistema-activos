package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.RepuestoSolicitado;

import java.util.List;

@Repository
public interface RepuestoSolicitadoRepository extends JpaRepository<RepuestoSolicitado, Integer> {
    
    List<RepuestoSolicitado> findByMantenimiento_IdMantenimiento(Integer idMantenimiento);
}
