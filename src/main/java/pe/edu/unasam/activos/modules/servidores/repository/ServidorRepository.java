package pe.edu.unasam.activos.modules.servidores.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.common.enums.TipoServidor;
import java.util.Optional;

@Repository
public interface ServidorRepository extends JpaRepository<Servidor, Integer> {

    Optional<Servidor> findByNombreServidor(String nombreServidor);

    Page<Servidor> findByNombreServidorContainingIgnoreCase(String nombreServidor, Pageable pageable);

    @Query("SELECT s FROM Servidor s \n" +
            "WHERE (:tipo IS NULL OR s.tipoServidor = :tipo) AND \n" +
            "      (:idRol IS NULL OR s.rolServidor.idRolServidor = :idRol) AND \n" +
            "      (:query IS NULL OR (\n" +
            "           LOWER(s.nombreServidor) LIKE LOWER(CONCAT('%', :query, '%')) OR \n" +
            "           LOWER(s.hosting) LIKE LOWER(CONCAT('%', :query, '%')) OR \n" +
            "           LOWER(s.direccionIp) LIKE LOWER(CONCAT('%', :query, '%')) OR \n" +
            "           LOWER(s.usuarioAdmin) LIKE LOWER(CONCAT('%', :query, '%')) OR \n" +
            "           CAST(s.puertoPrincipal as string) LIKE CONCAT('%', :query, '%')\n" +
            "      )) " +
            "ORDER BY s.updatedAt DESC, s.createdAt DESC")
    Page<Servidor> searchByQueryAndTipo(@Param("query") String query, @Param("tipo") TipoServidor tipo, @Param("idRol") Integer idRol,
            Pageable pageable);

}
