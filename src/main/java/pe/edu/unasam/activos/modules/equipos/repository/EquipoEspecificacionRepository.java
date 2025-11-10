package pe.edu.unasam.activos.modules.equipos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.equipos.domain.EquipoEspecificacion;
import pe.edu.unasam.activos.modules.equipos.domain.EquipoEspecificacionId;

import java.util.List;

@Repository
public interface EquipoEspecificacionRepository extends JpaRepository<EquipoEspecificacion, EquipoEspecificacionId> {

        List<EquipoEspecificacion> findByEquipo_IdEquipo(Integer idEquipo);

        List<EquipoEspecificacion> findByEquipo_IdEquipoAndComponente_CategoriaComponente_CategoriaComponente(
                        Integer idEquipo, String categoriaComponente);

        List<EquipoEspecificacion> findByEquipo_IdEquipoAndComponente_NombreComponente(Integer idEquipo,
                        String nombreComponente);

        @Query("SELECT es FROM EquipoEspecificacion es WHERE es.equipo.idEquipo = :idEquipo AND es.componente.idComponente = :idComponente")
        java.util.Optional<EquipoEspecificacion> findByEquipoAndComponente(@Param("idEquipo") Integer idEquipo, @Param("idComponente") Integer idComponente);
}
