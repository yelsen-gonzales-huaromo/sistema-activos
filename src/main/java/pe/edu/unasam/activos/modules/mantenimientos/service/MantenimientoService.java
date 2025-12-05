package pe.edu.unasam.activos.modules.mantenimientos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoMantenimiento;
import pe.edu.unasam.activos.common.enums.FaseMantenimiento;
import pe.edu.unasam.activos.common.enums.TipoActivoMantenimiento;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.mantenimientos.domain.HistorialFase;
import pe.edu.unasam.activos.modules.mantenimientos.domain.Mantenimiento;
import pe.edu.unasam.activos.modules.mantenimientos.repository.HistorialFaseRepository;
import pe.edu.unasam.activos.modules.mantenimientos.repository.MantenimientoRepository;
import pe.edu.unasam.activos.modules.personas.domain.Usuario;
import pe.edu.unasam.activos.modules.personas.repository.UsuarioRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional
@RequiredArgsConstructor
public class MantenimientoService {

    private final MantenimientoRepository mantenimientoRepository;
    private final ActivoRepository activoRepository;
    private final UsuarioRepository usuarioRepository;
    private final HistorialFaseRepository historialFaseRepository;

    public Mantenimiento crearSolicitud(Integer idActivo, String motivo, Integer idUsuario) {
        Activo activo = activoRepository.findById(idActivo).orElseThrow();
        Usuario usuario = idUsuario != null ? usuarioRepository.findById(idUsuario).orElse(null) : null;

        Mantenimiento m = new Mantenimiento();
        m.setActivo(activo);
        m.setProblemaReportado(motivo);
        m.setFechaRecibido(LocalDate.now());
        m.setEstadoMantenimiento(EstadoMantenimiento.PENDIENTE);
        m.setFaseMantenimiento(FaseMantenimiento.EVALUACION);
        m.setTipoActivo(TipoActivoMantenimiento.EQUIPO);
        Mantenimiento saved = mantenimientoRepository.save(m);

        HistorialFase h = new HistorialFase();
        h.setMantenimiento(saved);
        h.setFaseNueva(FaseMantenimiento.EVALUACION);
        h.setComentario(motivo);
        h.setFechaCambio(LocalDateTime.now());
        h.setUsuario(usuario);
        historialFaseRepository.save(h);

        return saved;
    }
}
