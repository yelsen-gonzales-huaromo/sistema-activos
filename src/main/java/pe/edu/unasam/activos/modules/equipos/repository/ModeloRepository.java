package pe.edu.unasam.activos.modules.equipos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.equipos.domain.Modelo;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModeloRepository extends JpaRepository<Modelo, Integer> {
    
    List<Modelo> findByNombreModeloContainingIgnoreCase(String nombreModelo);
    
    List<Modelo> findByAnoLanzamiento(Integer anoLanzamiento);

    Page<Modelo> findByNombreModeloContainingIgnoreCase(String nombreModelo, Pageable pageable);

    Optional<Modelo> findByNombreModelo(String nombreModelo);

    boolean existsByNombreModelo(String nombreModelo);

    List<Modelo> findByMarca_IdMarca(Integer idMarca);

    boolean existsByNombreModeloAndMarca_IdMarca(String nombreModelo, Integer idMarca);
}
