package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.ServidorAplicativo;

import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.ServidorAplicativoRepository;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRepository;

import java.util.List;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ServidorAplicativoService {

        private final ServidorAplicativoRepository servidorAplicativoRepository;
        private final ServidorRepository servidorRepository;
        private final AplicativoRepository aplicativoRepository;

        @Transactional(readOnly = true)
        public List<ServidorAplicativo> listarPorAplicativo(Integer idAplicativo) {
                return servidorAplicativoRepository.findByAplicativo_IdAplicativo(idAplicativo).stream()
                                .collect(Collectors.toList());
        }

        @Transactional
        public void attach(ServidorAplicativo request) {
                Aplicativo app = aplicativoRepository.findById(request.getAplicativo().getIdAplicativo())
                                .orElseThrow(() -> new NotFoundException("Aplicativo no encontrado con ID: "
                                                + request.getAplicativo().getIdAplicativo()));
                Servidor servidor = servidorRepository.findById(request.getServidor().getIdServidor())
                                .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: "
                                                + request.getServidor().getIdServidor()));
                ServidorAplicativo rel = ServidorAplicativo.builder().aplicativo(app).servidor(servidor)
                                .estadoInstalacion(Optional.ofNullable(request.getEstadoInstalacion())
                                                .orElse(EstadoInstalacion.PRODUCCION))
                                .build();
                servidorAplicativoRepository.save(rel);
        }

        @Transactional
        public void sincronizarPorIds(Aplicativo app, List<Integer> servidorIds) {
                List<ServidorAplicativo> existentes = servidorAplicativoRepository
                                .findByAplicativo_IdAplicativo(app.getIdAplicativo());
                Set<Integer> actuales = existentes.stream()
                                .map(rel -> rel.getServidor() != null ? rel.getServidor().getIdServidor() : null)
                                .filter(java.util.Objects::nonNull)
                                .collect(Collectors.toSet());
                Set<Integer> nuevos = (servidorIds == null ? new java.util.HashSet<>()
                                : servidorIds.stream()
                                                .filter(java.util.Objects::nonNull)
                                                .collect(java.util.stream.Collectors.toCollection(java.util.HashSet::new)));

                // Eliminar relaciones no incluidas
                existentes.stream().filter(rel -> !nuevos.contains(rel.getServidor().getIdServidor()))
                                .forEach(servidorAplicativoRepository::delete);

                // Agregar nuevas relaciones
                nuevos.stream()
                                .filter(id -> !actuales.contains(id))
                                .map(id -> servidorRepository.findById(id)
                                                .orElseThrow(() -> new NotFoundException(
                                                                "Servidor no encontrado con ID: " + id)))
                                .map(servidor -> ServidorAplicativo.builder().aplicativo(app).servidor(servidor)
                                                .estadoInstalacion(EstadoInstalacion.PRODUCCION).build())
                                .forEach(servidorAplicativoRepository::save);
        }

}