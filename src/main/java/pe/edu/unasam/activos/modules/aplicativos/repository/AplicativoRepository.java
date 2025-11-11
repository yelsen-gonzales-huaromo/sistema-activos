package pe.edu.unasam.activos.modules.aplicativos.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import java.util.Optional;

@Repository
public interface AplicativoRepository extends JpaRepository<Aplicativo, Integer> {

    boolean existsByNombreAplicativoIgnoreCase(String nombreAplicativo);

    Optional<Aplicativo> findByNombreAplicativo(String nombreAplicativo);

    @EntityGraph(attributePaths = { "tipoAplicativo", "activo", "activo.origen", "activo.proveedor" })
    @Query("SELECT a FROM Aplicativo a " +
            "WHERE (:idTipo IS NULL OR a.tipoAplicativo.idTipoAplicativo = :idTipo) " +
            "AND (:estado IS NULL OR a.estadoAplicativo = :estado) " +
            "AND (:query IS NULL OR (" +
            "LOWER(a.nombreAplicativo) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(a.descripcionAplicativo) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(a.urlAplicativo) LIKE CONCAT('%', LOWER(:query), '%') OR " +
            "LOWER(a.versionActual) LIKE CONCAT('%', LOWER(:query), '%') )) " +
            "ORDER BY a.updatedAt DESC, a.createdAt DESC")
    Page<Aplicativo> searchWithFilters(
            @org.springframework.data.repository.query.Param("idTipo") Integer idTipo,
            @org.springframework.data.repository.query.Param("estado") EstadoAplicativo estado,
            @org.springframework.data.repository.query.Param("query") String query, Pageable pageable);

    @EntityGraph(attributePaths = { "tipoAplicativo" })
    @Query("SELECT a FROM Aplicativo a")
    java.util.List<Aplicativo> findAllWithTipo();

    @EntityGraph(attributePaths = { "tipoAplicativo" })
    @Query("SELECT a FROM Aplicativo a WHERE a.tipoAplicativo.tipoAplicativo IN :tipos AND (:estado IS NULL OR a.estadoAplicativo = :estado)")
    java.util.List<Aplicativo> findByTipoNombreInAndEstado(
            @org.springframework.data.repository.query.Param("tipos") java.util.Collection<String> tipos,
            @org.springframework.data.repository.query.Param("estado") EstadoAplicativo estado);
}
