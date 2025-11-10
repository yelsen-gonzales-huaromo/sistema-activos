package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;

import pe.edu.unasam.activos.common.enums.EstadoInstalacion;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativoId;
import pe.edu.unasam.activos.modules.aplicativos.dto.InstalacionAplicativoDTO;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.service.LicenciaService;
import pe.edu.unasam.activos.modules.aplicativos.repository.InstalacionAplicativoRepository;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class InstalacionAplicativoService {

        private final InstalacionAplicativoRepository instalacionRepository;
        private final EquipoRepository equipoRepository;
        private final LicenciaRepository licenciaRepository;
        private final LicenciaService licenciaService;

        @Transactional(readOnly = true)
        public List<InstalacionAplicativoDTO.Response> listarPorEquipo(Integer idEquipo) {
                return instalacionRepository.findByEquipo_IdEquipo(idEquipo)
                                .stream()
                                .filter(ia -> ia.getEstadoInstalacion() == EstadoInstalacion.INSTALADO || ia.getEstadoInstalacion() == EstadoInstalacion.DESINSTALADO)
                                .map(this::toDto).collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public List<InstalacionAplicativoDTO.Response> listarPorAplicativo(Integer idAplicativo) {
                return instalacionRepository.findByLicencia_Aplicativo_IdAplicativo(idAplicativo)
                                .stream().map(this::toDto).collect(Collectors.toList());
        }

        public InstalacionAplicativoDTO.Response crear(InstalacionAplicativoDTO.Request request) {
                Equipo equipo = equipoRepository.findById(request.getIdEquipo())
                                .orElseThrow(() -> new NotFoundException(
                                                "Equipo no encontrado con ID: " + request.getIdEquipo()));

                Licencia licencia = (request.getIdLicencia() != null)
                                ? licenciaRepository.findById(request.getIdLicencia())
                                                .orElseThrow(() -> new NotFoundException(
                                                                "Licencia no encontrada con ID: "
                                                                                + request.getIdLicencia()))
                                : licenciaService.ensureLibrePorAplicativo(request.getIdAplicativo());

                if (licencia == null) {
                        throw new BusinessException("No se pudo encontrar o crear una licencia para el aplicativo ID: "
                                        + request.getIdAplicativo());
                }

                licenciaService.consumirUnidad(licencia.getIdLicencia()); // Este método ya maneja licencias gratuitas

                InstalacionAplicativo entity = new InstalacionAplicativo();
                entity.setEquipo(equipo);
                entity.setLicencia(licencia);

                // El servicio es responsable de establecer los valores por defecto
                String version = (licencia.getAplicativo() != null)
                                ? licencia.getAplicativo().getVersionActual()
                                : null;
                entity.setVersionInstalacion(version);
                entity.setFechaInstalacion(LocalDate.now());
                entity.setEstadoInstalacion(EstadoInstalacion.INSTALADO);

                return toDto(instalacionRepository.save(entity));
        }

        public InstalacionAplicativoDTO.Response actualizar(InstalacionAplicativoDTO.Request request) {
                Equipo equipoRef = equipoRepository.findById(request.getIdEquipo())
                                .orElseThrow(() -> new NotFoundException(
                                                "Equipo no encontrado con ID: " + request.getIdEquipo()));
                var licenciaRef = licenciaRepository.findById(request.getIdLicencia())
                                .orElseThrow(() -> new NotFoundException(
                                                "Licencia no encontrada con ID: " + request.getIdLicencia()));

                // Construir IdClass con los IDs (Integer) en lugar de las entidades
                InstalacionAplicativoId id = new InstalacionAplicativoId(
                                equipoRef.getIdEquipo(), licenciaRef.getIdLicencia());
                InstalacionAplicativo entity = instalacionRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException(
                                                "Instalación no encontrada para equipo/licencia"));

                // El backend es responsable de establecer los valores correctos.
                String version = (licenciaRef.getAplicativo() != null)
                                ? licenciaRef.getAplicativo().getVersionActual()
                                : null;
                entity.setVersionInstalacion(version);
                entity.setFechaInstalacion(LocalDate.now());
                entity.setEstadoInstalacion(EstadoInstalacion.INSTALADO);

                return toDto(instalacionRepository.save(entity));
        }

        public void eliminar(Integer idEquipo, Integer idLicencia) {
                // Usar directamente los IDs para construir la clave compuesta
                InstalacionAplicativoId id = new InstalacionAplicativoId(idEquipo, idLicencia);
                instalacionRepository.deleteById(id);
                // Liberar la unidad de licencia
                licenciaService.liberarUnidad(idLicencia);
        }

        /**
         * Desactiva una instalación específica en lugar de eliminarla, para preservar
         * el historial.
         * Cambia el estado a DESINSTALADO y libera la licencia.
         */
        @Transactional
        public void desactivarInstalacion(Integer idEquipo, Integer idLicencia) {
                InstalacionAplicativoId id = new InstalacionAplicativoId(idEquipo, idLicencia);
                InstalacionAplicativo instalacion = instalacionRepository.findById(id)
                                .orElseThrow(() -> new NotFoundException(
                                                "Instalación no encontrada para el equipo " + idEquipo + " y licencia "
                                                                + idLicencia));

                // Cambiar estado para preservar el registro
                instalacion.setEstadoInstalacion(EstadoInstalacion.DESINSTALADO);
                instalacionRepository.save(instalacion);

                // Liberar la unidad de la licencia asociada
                licenciaService.liberarUnidad(idLicencia);
        }

        @Transactional
        public void desactivarPorEquipo(Integer idEquipo) {
                List<InstalacionAplicativo> instalaciones = instalacionRepository.findByEquipo_IdEquipo(idEquipo);
                for (InstalacionAplicativo instalacion : instalaciones) {
                        // Cambiar estado para preservar el registro
                        instalacion.setEstadoInstalacion(EstadoInstalacion.DESINSTALADO);
                        instalacionRepository.save(instalacion);

                        // Liberar la unidad de la licencia asociada
                        if (instalacion.getLicencia() != null && instalacion.getLicencia().getIdLicencia() != null) {
                                try {
                                        licenciaService.liberarUnidad(instalacion.getLicencia().getIdLicencia());
                                } catch (Exception e) {
                                        // Loggear advertencia si la liberación falla, pero no detener el proceso
                                        System.err.println("Advertencia: No se pudo liberar la licencia "
                                                        + instalacion.getLicencia().getIdLicencia() + ": "
                                                        + e.getMessage());
                                }
                        }
                }
        }

        @Transactional
        public void sincronizar(Integer idEquipo, List<InstalacionAplicativoDTO.Request> instalacionesRequest) {
                // 1. Obtener estado actual de la BD
                List<InstalacionAplicativo> existentes = instalacionRepository.findByEquipo_IdEquipo(idEquipo);
                Set<Integer> licenciasExistentesActivas = existentes.stream()
                                .filter(ia -> ia.getEstadoInstalacion() == EstadoInstalacion.INSTALADO)
                                .map(ia -> ia.getLicencia().getIdLicencia())
                                .collect(Collectors.toSet());

                // 2. Obtener estado deseado del frontend
                Set<Integer> licenciasDeseadas = instalacionesRequest.stream()
                                .map(InstalacionAplicativoDTO.Request::getIdLicencia)
                                .collect(Collectors.toSet());

                // 3. Desactivar las que ya no se desean
                existentes.stream()
                                .filter(ia -> ia.getEstadoInstalacion() == EstadoInstalacion.INSTALADO && !licenciasDeseadas.contains(ia.getLicencia().getIdLicencia()))
                                .forEach(ia -> desactivarInstalacion(idEquipo, ia.getLicencia().getIdLicencia()));

                // 4. Crear las nuevas
                instalacionesRequest.stream()
                                .filter(req -> !licenciasExistentesActivas.contains(req.getIdLicencia()))
                                .forEach(req -> {
                                        req.setIdEquipo(idEquipo);
                                        crear(req);
                                });
        }

        private InstalacionAplicativoDTO.Response toDto(InstalacionAplicativo ia) {
                String nombreEquipo = null;
                String nombreAplicativo = null;
                Integer idAplicativo = null;
                Integer idLicencia = null;
                if (ia.getEquipo() != null) {
                        nombreEquipo = ia.getEquipo().getCodigoEquipo();
                }
                if (ia.getLicencia() != null) {
                        idLicencia = ia.getLicencia().getIdLicencia();
                        try {
                                var app = ia.getLicencia().getAplicativo();
                                if (app != null) {
                                        idAplicativo = app.getIdAplicativo();
                                        nombreAplicativo = app.getNombreAplicativo();
                                }
                        } catch (org.hibernate.LazyInitializationException ex) {
                                // Ignorar; campos derivados quedan nulos si no cargaron
                        }
                }
                return InstalacionAplicativoDTO.Response.builder()
                                .idEquipo(ia.getEquipo() != null ? ia.getEquipo().getIdEquipo() : null)
                                .nombreEquipo(nombreEquipo)
                                .idLicencia(idLicencia)
                                .idAplicativo(idAplicativo)
                                .nombreAplicativo(nombreAplicativo)
                                .versionInstalacion(ia.getVersionInstalacion())
                                .fechaInstalacion(ia.getFechaInstalacion())
                                .estadoInstalacion(ia.getEstadoInstalacion())
                                .build();
        }
}
