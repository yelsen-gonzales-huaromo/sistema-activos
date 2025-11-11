package pe.edu.unasam.activos.modules.servidores.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.servidores.domain.Recurso;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.modules.servidores.domain.ServidorRecurso;
import pe.edu.unasam.activos.modules.servidores.domain.ServidorRecursoId;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorRecursoDTO;
import pe.edu.unasam.activos.modules.servidores.repository.RecursoRepository;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRecursoRepository;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ServidorRecursoService {

        private final ServidorRecursoRepository servidorRecursoRepository;
        private final ServidorRepository servidorRepository;
        private final RecursoRepository recursoRepository;

        @Transactional(readOnly = true)
        public List<ServidorRecursoDTO.Response> getRecursosByServidor(Integer idServidor) {
                return servidorRecursoRepository.findByServidor_IdServidor(idServidor)
                                .stream()
                                .map(this::toDto)
                                .collect(Collectors.toList());
        }

        public void asignarRecursosAServidor(Integer idServidor, List<Integer> recursoIds) {
                Servidor servidor = servidorRepository.findById(idServidor)
                                .orElseThrow(() -> new NotFoundException(
                                                "Servidor no encontrado con ID: " + idServidor));

                List<ServidorRecurso> existentes = servidorRecursoRepository.findByServidor_IdServidor(idServidor);
                servidorRecursoRepository.deleteAll(existentes);

                if (recursoIds != null && !recursoIds.isEmpty()) {
                        List<Recurso> recursosAsignar = recursoRepository.findAllById(recursoIds);
                        if (recursosAsignar.size() != recursoIds.size()) {
                                throw new NotFoundException("Uno o más recursos no fueron encontrados.");
                        }

                        for (Recurso recurso : recursosAsignar) {
                                ServidorRecurso servidorRecurso = ServidorRecurso.builder()
                                                .servidor(servidor)
                                                .recurso(recurso)
                                                .build();
                                servidorRecursoRepository.save(servidorRecurso);
                        }
                }
        }

        public void eliminarRecursoDeServidor(Integer idServidor, Integer idRecurso) {
                ServidorRecursoId id = new ServidorRecursoId(idServidor, idRecurso);
                ServidorRecurso servidorRecurso = servidorRecursoRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException("Asignación de recurso no encontrada"));

                servidorRecursoRepository.delete(servidorRecurso);
        }

        private ServidorRecursoDTO.Response toDto(ServidorRecurso servidorRecurso) {
                return ServidorRecursoDTO.Response.builder()
                                .idServidor(servidorRecurso.getServidor().getIdServidor())
                                .nombreServidor(servidorRecurso.getServidor().getNombreServidor())
                                .idRecurso(servidorRecurso.getRecurso().getIdRecurso())
                                .nombreRecurso(servidorRecurso.getRecurso().getNombreRecurso())
                                .tipoRecurso(servidorRecurso.getRecurso().getTipoRecurso())
                                .build();
        }
}
