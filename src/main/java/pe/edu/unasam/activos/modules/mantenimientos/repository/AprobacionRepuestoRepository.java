package pe.edu.unasam.activos.modules.mantenimientos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.AprobacionRepuesto;

import java.util.List;

@Repository
public interface AprobacionRepuestoRepository extends JpaRepository<AprobacionRepuesto, Integer> {
    
    List<AprobacionRepuesto> findByRepuestoSolicitado_IdRepuestoSolicitado(Integer idRepuestoSolicitado);
}
