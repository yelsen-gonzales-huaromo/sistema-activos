package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.Componente;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.domain.EquipoEspecificacion;
import pe.edu.unasam.activos.modules.equipos.domain.EquipoEspecificacionId;
import pe.edu.unasam.activos.modules.equipos.domain.Unidad;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoEspecificacionDTO;
import pe.edu.unasam.activos.modules.equipos.repository.ComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoEspecificacionRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.UnidadRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class EquipoEspecificacionService {

    private final EquipoEspecificacionRepository especificacionRepository;
    private final EquipoRepository equipoRepository;
    private final ComponenteRepository componenteRepository;
    private final UnidadRepository unidadRepository;

    @Transactional(readOnly = true)
    public List<EquipoEspecificacionDTO.Response> listarPorEquipo(Integer idEquipo) {
        return especificacionRepository.findByEquipo_IdEquipo(idEquipo)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public EquipoEspecificacionDTO.Response crear(EquipoEspecificacionDTO.Request request) {
        Equipo equipo = equipoRepository.findById(request.getIdEquipo())
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + request.getIdEquipo()));
        Componente componente = componenteRepository.findById(request.getIdComponente())
                .orElseThrow(() -> new NotFoundException("Componente no encontrado con ID: " + request.getIdComponente()));

        Unidad unidad = null;
        if (request.getIdUnidad() != null) {
            unidad = unidadRepository.findById(request.getIdUnidad())
                    .orElseThrow(() -> new NotFoundException("Unidad no encontrada con ID: " + request.getIdUnidad()));
        }

        EquipoEspecificacionId id = new EquipoEspecificacionId(equipo, componente);
        if (especificacionRepository.findById(id).isPresent()) {
            throw new BusinessException("Ya existe una especificación para ese componente en el equipo.");
        }

        EquipoEspecificacion entity = new EquipoEspecificacion();
        entity.setEquipo(equipo);
        entity.setComponente(componente);
        entity.setValorEspecificacion(request.getValorEspecificacion());
        entity.setUnidad(unidad);

        return toDto(especificacionRepository.save(entity));
    }

    public EquipoEspecificacionDTO.Response actualizar(EquipoEspecificacionDTO.Request request) {
        Equipo equipo = equipoRepository.findById(request.getIdEquipo())
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + request.getIdEquipo()));
        Componente componente = componenteRepository.findById(request.getIdComponente())
                .orElseThrow(() -> new NotFoundException("Componente no encontrado con ID: " + request.getIdComponente()));

        EquipoEspecificacionId id = new EquipoEspecificacionId(equipo, componente);
        EquipoEspecificacion entity = especificacionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Especificación no encontrada para equipo/componente"));

        Unidad unidad = null;
        if (request.getIdUnidad() != null) {
            unidad = unidadRepository.findById(request.getIdUnidad())
                    .orElseThrow(() -> new NotFoundException("Unidad no encontrada con ID: " + request.getIdUnidad()));
        }

        entity.setValorEspecificacion(request.getValorEspecificacion());
        entity.setUnidad(unidad);

        return toDto(especificacionRepository.save(entity));
    }

    public void eliminar(Integer idEquipo, Integer idComponente) {
        Equipo equipo = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + idEquipo));
        Componente componente = componenteRepository.findById(idComponente)
                .orElseThrow(() -> new NotFoundException("Componente no encontrado con ID: " + idComponente));
        EquipoEspecificacionId id = new EquipoEspecificacionId(equipo, componente);
        especificacionRepository.deleteById(id);
    }

    private EquipoEspecificacionDTO.Response toDto(EquipoEspecificacion e) {
        return EquipoEspecificacionDTO.Response.builder()
                .idEquipo(e.getEquipo() != null ? e.getEquipo().getIdEquipo() : null)
                .idComponente(e.getComponente() != null ? e.getComponente().getIdComponente() : null)
                .valorEspecificacion(e.getValorEspecificacion())
                .idUnidad(e.getUnidad() != null ? e.getUnidad().getIdUnidad() : null)
                .build();
    }
}
