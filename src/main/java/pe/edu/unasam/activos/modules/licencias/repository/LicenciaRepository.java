package pe.edu.unasam.activos.modules.licencias.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;

@Repository
public interface LicenciaRepository extends JpaRepository<Licencia, Integer> {

  @Query("""
          SELECT DISTINCT l FROM Licencia l
          LEFT JOIN l.tipoLicencia tl
          LEFT JOIN l.activo a
          LEFT JOIN a.origen org
          LEFT JOIN a.proveedor prv
          LEFT JOIN l.aplicativo ap
          LEFT JOIN ap.tipoAplicativo tap
          WHERE (:estado IS NULL OR l.estadoLicencia = :estado)
            AND (:tipoId IS NULL OR tl.idTipoLicencia = :tipoId)
            AND (
                  :q IS NULL OR :q = '' OR
                  LOWER(l.claveLicencia) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(tl.tipoLicencia) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(ap.nombreAplicativo) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(tap.tipoAplicativo) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(org.nombreOrigen) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  LOWER(prv.nombreProveedor) LIKE LOWER(CONCAT('%', :q, '%')) OR
                  prv.rucProveedor LIKE CONCAT('%', :q, '%') OR
                  LOWER(prv.razonSocial) LIKE LOWER(CONCAT('%', :q, '%'))
                )
          ORDER BY l.createdAt DESC
      """)
  Page<Licencia> findAllWithFilters(@Param("q") String query,
      @Param("estado") EstadoLicencia estado,
      @Param("tipoId") Integer tipoId,
      Pageable pageable);

  // Carga relaciones necesarias para vistas (aplicativo, tipoLicencia) con
  // open-in-view=false
  @org.springframework.data.jpa.repository.EntityGraph(attributePaths = { "aplicativo", "aplicativo.tipoAplicativo",
      "tipoLicencia" })
  @Query("SELECT l FROM Licencia l")
  java.util.List<Licencia> findAllWithRelations();

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("SELECT l FROM Licencia l WHERE l.idLicencia = :id")
  java.util.Optional<Licencia> findByIdForUpdate(@Param("id") Integer id);

  @Query("""
          SELECT l FROM Licencia l
          WHERE l.aplicativo.idAplicativo = :appId
            AND l.estadoLicencia = :estado
            AND (l.cantidadDisponible > 0 OR l.activo IS NULL)
          ORDER BY l.createdAt DESC
      """)
  java.util.List<Licencia> findDisponiblesByAplicativo(@Param("appId") Integer appId,
      @Param("estado") EstadoLicencia estado);

  @Query("""
          SELECT l FROM Licencia l
          WHERE l.aplicativo.idAplicativo = :appId
            AND LOWER(l.tipoLicencia.tipoLicencia) = LOWER(:tipoNombre)
      """)
  java.util.Optional<Licencia> findByAplicativoAndTipoNombre(@Param("appId") Integer appId,
      @Param("tipoNombre") String tipoNombre);

}
