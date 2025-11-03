package pe.edu.unasam.activos.modules.licencias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import java.util.Optional;

@Repository
public interface TipoLicenciaRepository extends JpaRepository<TipoLicencia, Integer> {

    Optional<TipoLicencia> findByTipoLicencia(String tipoLicencia);

    boolean existsByTipoLicencia(String tipoLicencia);

    Page<TipoLicencia> findByTipoLicenciaContainingIgnoreCase(String tipoLicencia, Pageable pageable);
}
