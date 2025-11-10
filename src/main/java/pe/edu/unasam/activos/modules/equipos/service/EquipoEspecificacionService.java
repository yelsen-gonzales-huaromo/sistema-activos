package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoEspecificacion;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.Componente;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.domain.EquipoEspecificacion;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoEspecificacionDTO;
import pe.edu.unasam.activos.modules.equipos.repository.ComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoEspecificacionRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class EquipoEspecificacionService {

        private final EquipoEspecificacionRepository especificacionRepository;
        private final EquipoRepository equipoRepository;
        private final ComponenteRepository componenteRepository;

        @Transactional(readOnly = true)
        public List<EquipoEspecificacionDTO.Response> listarPorEquipo(Integer idEquipo) {
                return especificacionRepository.findByEquipo_IdEquipo(idEquipo).stream()
                                .filter(es -> es.getEstadoEspecificacion() == EstadoEspecificacion.ACTIVO)
                                .map(this::toDto)
                                .collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public List<EquipoEspecificacionDTO.Response> listarTodasPorEquipo(Integer idEquipo) {
                return especificacionRepository.findByEquipo_IdEquipo(idEquipo).stream()
                                .filter(es -> es.getEstadoEspecificacion() == EstadoEspecificacion.ACTIVO)
                                .map(this::toDto)
                                .collect(Collectors.toList());
        }

        public EquipoEspecificacionDTO.Response crear(EquipoEspecificacionDTO.Request request) {
                Equipo equipo = getEquipoOrThrow(request.getIdEquipo());
                Componente componente = getComponenteOrThrow(request.getIdComponente());

                // Buscar existente por IDs directos para evitar dependencias del IdClass
                var existente = especificacionRepository.findByEquipoAndComponente(
                                equipo.getIdEquipo(), componente.getIdComponente());

                if (existente.isPresent()) {
                        EquipoEspecificacion espec = existente.get();
                        if (espec.getEstadoEspecificacion() == EstadoEspecificacion.ACTIVO) {
                                return toDto(espec); // Ya está activo, no hacer nada, solo devolverlo.
                        }
                        // Si existe pero está RETIRADO, lo reactivamos
                        espec.setEstadoEspecificacion(EstadoEspecificacion.ACTIVO);
                        return toDto(especificacionRepository.save(espec));
                }

                EquipoEspecificacion entity = new EquipoEspecificacion();
                entity.setEquipo(equipo);
                entity.setComponente(componente);
                entity.setEstadoEspecificacion(EstadoEspecificacion.ACTIVO);

                return toDto(especificacionRepository.save(entity));
        }

        public EquipoEspecificacionDTO.Response actualizar(EquipoEspecificacionDTO.Request request) {
                Equipo equipo = getEquipoOrThrow(request.getIdEquipo());
                Componente componente = getComponenteOrThrow(request.getIdComponente());

                EquipoEspecificacion entity = especificacionRepository
                                .findByEquipoAndComponente(equipo.getIdEquipo(), componente.getIdComponente())
                                .orElseThrow(() -> new NotFoundException(
                                                "Especificación no encontrada para equipo/componente"));

                // La actualización principal es cambiar el estado
                entity.setEstadoEspecificacion(EstadoEspecificacion.ACTIVO);
                return toDto(especificacionRepository.save(entity));
        }

        public void eliminar(Integer idEquipo, Integer idComponente) {
                // Buscar directamente por IDs sin construir la clave con enteros
                EquipoEspecificacion entity = especificacionRepository
                                .findByEquipoAndComponente(idEquipo, idComponente)
                                .orElseThrow(() -> new NotFoundException(
                                                "Especificación no encontrada para equipo/componente"));
                entity.setEstadoEspecificacion(EstadoEspecificacion.RETIRADO);
                especificacionRepository.save(entity);
        }

        @Transactional
        public void eliminarPorEquipo(Integer idEquipo) {
                List<EquipoEspecificacion> especificaciones = especificacionRepository.findByEquipo_IdEquipo(idEquipo);
                especificaciones.forEach(es -> es.setEstadoEspecificacion(EstadoEspecificacion.RETIRADO));
                especificacionRepository.saveAll(especificaciones);
        }
        
        @Transactional
        public void sincronizar(Integer idEquipo, List<EquipoEspecificacionDTO.Request> specsRequest) {
                // 1. Obtener el estado actual de la base de datos
                List<EquipoEspecificacion> existentes = especificacionRepository.findByEquipo_IdEquipo(idEquipo);
                Set<Integer> componentesExistentesActivos = existentes.stream()
                                .filter(es -> es.getEstadoEspecificacion() == EstadoEspecificacion.ACTIVO)
                                .map(es -> es.getComponente().getIdComponente())
                                .collect(Collectors.toSet());

                // 2. Obtener el estado deseado desde el frontend
                Set<Integer> componentesDeseados = specsRequest.stream()
                                .map(EquipoEspecificacionDTO.Request::getIdComponente)
                                .collect(Collectors.toSet());

                // 3. Desactivar los que ya no se desean
                existentes.stream()
                                .filter(es -> es.getEstadoEspecificacion() == EstadoEspecificacion.ACTIVO && !componentesDeseados.contains(es.getComponente().getIdComponente()))
                                .forEach(this::desactivarEspecificacion);

                // 4. Crear o reactivar los nuevos/deseados
                specsRequest.stream()
                                .filter(req -> !componentesExistentesActivos.contains(req.getIdComponente()))
                                .forEach(req -> {
                                        req.setIdEquipo(idEquipo);
                                        crear(req); // El método crear ya maneja la reactivación
                                });
        }

        private Equipo getEquipoOrThrow(Integer idEquipo) {
                return equipoRepository.findById(idEquipo)
                                .orElseThrow(() -> new NotFoundException(
                                                "Equipo no encontrado con ID: " + idEquipo));
        }

        private Componente getComponenteOrThrow(Integer idComponente) {
                return componenteRepository.findById(idComponente)
                                .orElseThrow(() -> new NotFoundException(
                                                "Componente no encontrado con ID: " + idComponente));
        }

        private void desactivarEspecificacion(EquipoEspecificacion especificacion) {
                especificacion.setEstadoEspecificacion(EstadoEspecificacion.RETIRADO);
                especificacionRepository.save(especificacion);
        }

        private EquipoEspecificacionDTO.Response toDto(EquipoEspecificacion e) {
                return EquipoEspecificacionDTO.Response.builder()
                        .idEquipo(e.getEquipo() != null ? e.getEquipo().getIdEquipo() : null)
                        .idComponente(e.getComponente() != null ? e.getComponente().getIdComponente() : null)
                        .nombreComponente(e.getComponente() != null ? e.getComponente().getNombreComponente() : null)
                        .categoriaComponente(
                                e.getComponente() != null && e.getComponente().getCategoriaComponente() != null
                                        ? e.getComponente().getCategoriaComponente().getCategoriaComponente()
                                        : null)
                        .estadoEspecificacion(e.getEstadoEspecificacion())
                        .build();
        }
}
