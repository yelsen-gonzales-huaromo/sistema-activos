package pe.edu.unasam.activos.modules.equipos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.equipos.domain.Componente;

import java.util.List;
import java.util.Optional;

@Repository
public interface ComponenteRepository extends JpaRepository<Componente, Integer> {

    Optional<Componente> findByNombreComponente(String nombreComponente);

    List<Componente> findByCategoriaComponente_IdCategoriaComponente(Integer idCategoriaComponente);

    boolean existsByNombreComponente(String nombreComponente);

    @Query("SELECT c FROM Componente c LEFT JOIN c.categoriaComponente cat " +
            "WHERE LOWER(c.nombreComponente) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "   OR LOWER(c.descripcionComponente) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "   OR LOWER(cat.categoriaComponente) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Componente> searchByQuery(@Param("query") String query, Pageable pageable);
}
