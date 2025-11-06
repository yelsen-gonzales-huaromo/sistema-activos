package pe.edu.unasam.activos.modules.equipos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.equipos.domain.Marca;

import java.util.List;
import java.util.Optional;

@Repository
public interface MarcaRepository extends JpaRepository<Marca, Integer> {
    
    List<Marca> findByNombreMarcaContainingIgnoreCase(String nombreMarca);

    Page<Marca> findByNombreMarcaContainingIgnoreCase(String nombreMarca, Pageable pageable);

    Optional<Marca> findByNombreMarca(String nombreMarca);

    boolean existsByNombreMarca(String nombreMarca);
}
