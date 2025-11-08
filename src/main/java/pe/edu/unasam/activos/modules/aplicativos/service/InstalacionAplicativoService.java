package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativoId;
import pe.edu.unasam.activos.modules.aplicativos.dto.InstalacionAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.InstalacionAplicativoRepository;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class InstalacionAplicativoService {

    private final InstalacionAplicativoRepository instalacionRepository;
    private final EquipoRepository equipoRepository;
    private final AplicativoRepository aplicativoRepository;

    @Transactional(readOnly = true)
    public List<InstalacionAplicativoDTO.Response> listarPorEquipo(Integer idEquipo) {
        return instalacionRepository.findByEquipo_IdEquipo(idEquipo)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<InstalacionAplicativoDTO.Response> listarPorAplicativo(Integer idAplicativo) {
        return instalacionRepository.findByAplicativo_IdAplicativo(idAplicativo)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    public InstalacionAplicativoDTO.Response crear(InstalacionAplicativoDTO.Request request) {
        Equipo equipo = equipoRepository.findById(request.getIdEquipo())
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + request.getIdEquipo()));
        var aplicativo = aplicativoRepository.findById(request.getIdAplicativo())
                .orElseThrow(
                        () -> new NotFoundException("Aplicativo no encontrado con ID: " + request.getIdAplicativo()));

        InstalacionAplicativo entity = new InstalacionAplicativo();
        entity.setEquipo(equipo);
        entity.setAplicativo(aplicativo);
        entity.setVersionInstalacion(request.getVersionInstalacion());
        entity.setFechaInstalacion(request.getFechaInstalacion());
        entity.setEstadoInstalacion(request.getEstadoInstalacion());

        return toDto(instalacionRepository.save(entity));
    }

    public InstalacionAplicativoDTO.Response actualizar(InstalacionAplicativoDTO.Request request) {
        Equipo equipoRef = equipoRepository.findById(request.getIdEquipo())
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + request.getIdEquipo()));
        var aplicativoRef = aplicativoRepository.findById(request.getIdAplicativo())
                .orElseThrow(
                        () -> new NotFoundException("Aplicativo no encontrado con ID: " + request.getIdAplicativo()));

        InstalacionAplicativoId id = new InstalacionAplicativoId(equipoRef, aplicativoRef);
        InstalacionAplicativo entity = instalacionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Instalación no encontrada para equipo/aplicativo"));

        entity.setVersionInstalacion(request.getVersionInstalacion());
        entity.setFechaInstalacion(request.getFechaInstalacion());
        entity.setEstadoInstalacion(request.getEstadoInstalacion());

        return toDto(instalacionRepository.save(entity));
    }

    public void eliminar(Integer idEquipo, Integer idAplicativo) {
        Equipo equipoRef = equipoRepository.findById(idEquipo)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + idEquipo));
        var aplicativoRef = aplicativoRepository.findById(idAplicativo)
                .orElseThrow(() -> new NotFoundException("Aplicativo no encontrado con ID: " + idAplicativo));
        InstalacionAplicativoId id = new InstalacionAplicativoId(equipoRef, aplicativoRef);
        instalacionRepository.deleteById(id);
    }

    private InstalacionAplicativoDTO.Response toDto(InstalacionAplicativo ia) {
        String nombreEquipo = null;
        String nombreAplicativo = null;
        if (ia.getEquipo() != null) {
            nombreEquipo = ia.getEquipo().getCodigoEquipo();
        }
        if (ia.getAplicativo() != null) {
            nombreAplicativo = ia.getAplicativo().getNombreAplicativo();
        }
        return InstalacionAplicativoDTO.Response.builder()
                .idEquipo(ia.getEquipo() != null ? ia.getEquipo().getIdEquipo() : null)
                .nombreEquipo(nombreEquipo)
                .idAplicativo(ia.getAplicativo() != null ? ia.getAplicativo().getIdAplicativo() : null)
                .nombreAplicativo(nombreAplicativo)
                .versionInstalacion(ia.getVersionInstalacion())
                .fechaInstalacion(ia.getFechaInstalacion())
                .estadoInstalacion(ia.getEstadoInstalacion())
                .build();
    }
}
