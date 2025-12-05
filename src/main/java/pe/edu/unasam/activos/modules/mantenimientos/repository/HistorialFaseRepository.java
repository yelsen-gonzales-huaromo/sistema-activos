package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.HistorialFase;

@Repository
public interface HistorialFaseRepository extends JpaRepository<HistorialFase, Integer> {

}
