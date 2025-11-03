package pe.edu.unasam.activos.modules.aplicativos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.aplicativos.domain.TipoAplicativo;
import java.util.Optional;

@Repository
public interface TipoAplicativoRepository extends JpaRepository<TipoAplicativo, Integer> {
    
    Optional<TipoAplicativo> findByTipoAplicativo(String tipoAplicativo);

    boolean existsByTipoAplicativo(String tipoAplicativo);

    Page<TipoAplicativo> findByTipoAplicativoContainingIgnoreCase(String tipoAplicativo, Pageable pageable);
}
