package pe.edu.unasam.activos.modules.servidores.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import pe.edu.unasam.activos.modules.servidores.domain.RolServidor;
import java.util.Optional;

@Repository
public interface RolServidorRepository extends JpaRepository<RolServidor, Integer> {

    Optional<RolServidor> findByRolServidor(String rolServidor);

    Page<RolServidor> findByRolServidorContainingIgnoreCase(String rolServidor, Pageable pageable);
}
