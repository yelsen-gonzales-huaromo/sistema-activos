package pe.edu.unasam.activos.modules.ubicaciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.common.enums.EstadoOficina;

import java.util.List;

@Repository
public interface OficinaRepository extends JpaRepository<Oficina, Integer> {

    List<Oficina> findByDepartamento_IdDepartamento(Integer idDepartamento);

    List<Oficina> findByEstadoOficina(EstadoOficina estadoOficina);

    Page<Oficina> findByEstadoOficina(EstadoOficina estadoOficina, Pageable pageable);

    List<Oficina> findByTipoOficina_IdTipoOficina(Integer idTipoOficina);

    @Query("SELECT o FROM Oficina o LEFT JOIN o.departamento d LEFT JOIN o.tipoOficina t " +
            "WHERE (:query IS NULL OR :query = '' OR " +
            "   LOWER(o.nombreOficina) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "   LOWER(o.direccionOficina) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "   LOWER(o.telefonoOficina) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "   LOWER(d.nombreDepartamento) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "   LOWER(t.tipoOficina) LIKE LOWER(CONCAT('%', :query, '%'))) " +
            "AND (:estado IS NULL OR o.estadoOficina = :estado)")
    Page<Oficina> searchByQueryAndEstado(@Param("query") String query, @Param("estado") EstadoOficina estado,
            Pageable pageable);

    boolean existsByNombreOficina(String nombreOficina);

    java.util.Optional<Oficina> findByNombreOficina(String nombreOficina);

    java.util.Optional<Oficina> findByNombreOficinaIgnoreCase(String nombreOficina);

    boolean existsByNombreOficinaIgnoreCase(String nombreOficina);
}
