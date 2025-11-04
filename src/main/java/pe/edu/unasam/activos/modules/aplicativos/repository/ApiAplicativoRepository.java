package pe.edu.unasam.activos.modules.aplicativos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.aplicativos.domain.ApiAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.ApiAplicativoId;

import java.util.List;

@Repository
public interface ApiAplicativoRepository extends JpaRepository<ApiAplicativo, ApiAplicativoId> {
    
    List<ApiAplicativo> findByAplicativo_IdAplicativo(Integer idAplicativo);

    List<ApiAplicativo> findByApi_IdApi(Integer idApi);
}
