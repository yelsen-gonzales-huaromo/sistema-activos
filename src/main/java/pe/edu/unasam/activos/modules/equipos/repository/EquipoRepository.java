package pe.edu.unasam.activos.modules.equipos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;

import java.util.List;
import java.util.Optional;

@Repository
public interface EquipoRepository extends JpaRepository<Equipo, Integer> {

       Optional<Equipo> findByCodigoEquipo(String codigoEquipo);

       List<Equipo> findByEstadoEquipo(EstadoEquipo estadoEquipo);

       List<Equipo> findByCategoriaEquipo_IdCategoriaEquipos(Integer idCategoriaEquipos);

       List<Equipo> findByModelo_Marca_IdMarca(Integer idMarca);

       @Query("SELECT e FROM Equipo e, AsignacionActivo aa WHERE aa.activo = e.activo AND aa.oficina.idOficina = :idOficina")
       List<Equipo> findByOficina(@Param("idOficina") Integer idOficina);

       boolean existsByCodigoEquipo(String codigoEquipo);

       @Query("SELECT COUNT(e) FROM Equipo e WHERE e.categoriaEquipo.idCategoriaEquipos = :idCategoria")
       Long contarPorCategoria(@Param("idCategoria") Integer idCategoria);

       Page<Equipo> findByCodigoEquipoContainingIgnoreCase(String codigoEquipo, Pageable pageable);

       @Query("SELECT DISTINCT e FROM Equipo e " +
                     "JOIN e.activo a " +
                     "LEFT JOIN a.origen o " +
                     "LEFT JOIN a.proveedor p " +
                     "LEFT JOIN AsignacionActivo aa ON aa.activo = a AND aa.fechaDevolucion IS NULL AND aa.estadoAsignacion = 'ASIGNADO' "
                     +
                     "LEFT JOIN e.categoriaEquipo c " +
                     "LEFT JOIN e.modelo mo " +
                     "LEFT JOIN mo.marca m " +
                     "WHERE ( :idOficina IS NULL OR aa.oficina.idOficina = :idOficina ) " +
                     "AND ( :idOrigen IS NULL OR o.idOrigen = :idOrigen ) " +
                     "AND ( :idProveedor IS NULL OR p.idProveedor = :idProveedor ) " +
                     "AND ( :estado IS NULL OR e.estadoEquipo = :estado ) " +
                     "AND ( :query IS NULL OR :query = '' OR " +
                     "LOWER(e.codigoEquipo) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(e.numSerie) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(c.categoriaEquipo) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(m.nombreMarca) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(mo.nombreModelo) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(o.nombreOrigen) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(p.nombreProveedor) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
                     "LOWER(p.razonSocial) LIKE LOWER(CONCAT('%', :query, '%')) ) " +
                     "ORDER BY a.updatedAt DESC, a.createdAt DESC")
       Page<Equipo> searchWithFilters(@Param("query") String query,
                     @Param("idOficina") Integer idOficina,
                     @Param("idOrigen") Integer idOrigen,
                     @Param("idProveedor") Integer idProveedor,
                     @Param("estado") EstadoEquipo estado,
                     Pageable pageable);
}
